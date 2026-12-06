package com.usipipo.vpn.update

import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageInstaller
import android.os.Build
import com.usipipo.vpn.diagnostics.AppLog
import java.io.File

/** Mensaje cuando la verificación del sistema (Play Protect, Auto Blocker de Samsung...) rechaza la instalación. */
private const val VERIFICATION_TEXT =
    "Android rechazó la verificación de la instalación. En Samsung suele deberse a Play Protect o al Auto Blocker " +
        "(Ajustes › Seguridad y privacidad). Revísalos e inténtalo de nuevo, o usa «Descargar con el navegador»."

private const val TAG = "Actualizar"

/** Instala el APK con una sesión de [PackageInstaller]; el resultado llega a [InstallResultReceiver]. */
object ApkInstaller {
    const val ACTION_RESULT = "com.usipipo.vpn.INSTALL_RESULT"
    const val EXTRA_APK_PATH = "com.usipipo.vpn.extra.APK_PATH"
    const val EXTRA_ATTEMPT = "com.usipipo.vpn.extra.ATTEMPT"

    private fun isXiaomiFamily(): Boolean {
        val maker = Build.MANUFACTURER.lowercase()
        val brand = Build.BRAND.lowercase()
        return listOf("xiaomi", "redmi", "poco").any { maker.contains(it) || brand.contains(it) }
    }

    /**
     * En Android 12+ pide no mostrar confirmación (el sistema la respeta si la app se actualiza a sí
     * misma); en versiones anteriores Android enseña su confirmación. [userAction] fuerza la confirmación
     * en el reintento cuando el sistema rechazó la instalación silenciosa.
     */
    fun install(context: Context, apk: File, userAction: Boolean = false, attempt: Int = 0) {
        val installer = context.packageManager.packageInstaller
        val params = PackageInstaller.SessionParams(PackageInstaller.SessionParams.MODE_FULL_INSTALL).apply {
            setAppPackageName(context.packageName)
            setSize(apk.length())
            // En Xiaomi/Redmi/POCO la instalación sin confirmación se aborta con «Permission denied»:
            // ahí se deja que Android muestre su confirmación.
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                if (userAction) {
                    setRequireUserAction(PackageInstaller.SessionParams.USER_ACTION_REQUIRED)
                } else if (!isXiaomiFamily()) {
                    setRequireUserAction(PackageInstaller.SessionParams.USER_ACTION_NOT_REQUIRED)
                }
            }
        }
        val sessionId = installer.createSession(params)
        installer.openSession(sessionId).use { session ->
            apk.inputStream().use { input ->
                session.openWrite("usipipo-vpn.apk", 0, apk.length()).use { output ->
                    input.copyTo(output)
                    session.fsync(output)
                }
            }
            // Intent explícito: obligatorio para PendingIntent mutables en Android 14+.
            val intent = Intent(context, InstallResultReceiver::class.java)
                .setAction(ACTION_RESULT)
                .putExtra(EXTRA_APK_PATH, apk.path)
                .putExtra(EXTRA_ATTEMPT, attempt)
            val pending = PendingIntent.getBroadcast(
                context,
                sessionId,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_MUTABLE,
            )
            session.commit(pending.intentSender)
        }
        AppLog.i(TAG, "sesión de instalación $sessionId enviada (API ${Build.VERSION.SDK_INT}, intento ${attempt + 1})")
    }
}

/** Recibe el resultado del instalador del sistema y lo publica en [UpdateFlow]. */
class InstallResultReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val status = intent.getIntExtra(PackageInstaller.EXTRA_STATUS, PackageInstaller.STATUS_FAILURE)
        val message = intent.getStringExtra(PackageInstaller.EXTRA_STATUS_MESSAGE)
        when (status) {
            PackageInstaller.STATUS_PENDING_USER_ACTION -> askUser(context, intent, status, message)
            PackageInstaller.STATUS_SUCCESS -> {
                AppLog.i(TAG, "instalación completada")
                UpdateFlow.phase.value = UpdatePhase.Idle
            }
            else -> handleFailure(context, intent, status, message)
        }
    }

    private fun askUser(context: Context, intent: Intent, status: Int, message: String?) {
        val confirm: Intent? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            intent.getParcelableExtra(Intent.EXTRA_INTENT, Intent::class.java)
        } else {
            @Suppress("DEPRECATION")
            intent.getParcelableExtra(Intent.EXTRA_INTENT)
        }
        if (confirm == null) {
            fail("Android no mostró la confirmación de instalación.", status, message)
            return
        }
        try {
            context.startActivity(confirm.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        } catch (e: Exception) {
            AppLog.e(TAG, "no se pudo abrir la confirmación del sistema", e)
            fail("No se pudo abrir la confirmación de instalación.", status, message)
        }
    }

    private fun handleFailure(context: Context, intent: Intent, status: Int, message: String?) {
        val apk = intent.getStringExtra(ApkInstaller.EXTRA_APK_PATH)?.let(::File)
        val attempt = intent.getIntExtra(ApkInstaller.EXTRA_ATTEMPT, 0)
        val verification = status == PackageInstaller.STATUS_FAILURE_ABORTED &&
            message.orEmpty().contains("VERIFICATION_FAILURE")
        when {
            verification && attempt == 0 && apk?.exists() == true -> retryWithConfirmation(context, apk, message)
            verification -> fail(VERIFICATION_TEXT, status, message)
            else -> fail(friendly(status), status, message)
        }
    }

    /** La verificación del sistema rechazó la instalación silenciosa: se reintenta una vez con confirmación. */
    private fun retryWithConfirmation(context: Context, apk: File, message: String?) {
        AppLog.w(TAG, "verificación del sistema rechazó la instalación; se reintenta con confirmación: ${message.orEmpty()}")
        val pending = goAsync()
        Thread {
            try {
                ApkInstaller.install(context.applicationContext, apk, userAction = true, attempt = 1)
            } catch (e: Exception) {
                AppLog.e(TAG, "el reintento de instalación falló", e)
                UpdateFlow.phase.value = UpdatePhase.Failed(VERIFICATION_TEXT)
            } finally {
                pending.finish()
            }
        }.start()
    }

    private fun fail(reason: String, status: Int, message: String?) {
        AppLog.w(TAG, "instalación falló (estado $status): ${message.orEmpty()}")
        UpdateFlow.phase.value = UpdatePhase.Failed(reason)
    }

    private fun friendly(status: Int): String = when (status) {
        PackageInstaller.STATUS_FAILURE_ABORTED ->
            "Android canceló la instalación. Inténtalo de nuevo y pulsa Instalar, o usa «Descargar con el navegador»."
        PackageInstaller.STATUS_FAILURE_BLOCKED -> "El sistema bloqueó la instalación (puede ser una restricción del fabricante)."
        PackageInstaller.STATUS_FAILURE_CONFLICT -> "La APK entra en conflicto con la app instalada (firma o versión)."
        PackageInstaller.STATUS_FAILURE_INCOMPATIBLE -> "La APK no es compatible con este dispositivo."
        PackageInstaller.STATUS_FAILURE_INVALID -> "La APK no es válida."
        PackageInstaller.STATUS_FAILURE_STORAGE -> "No hay espacio suficiente para instalar."
        else -> "No se pudo instalar la actualización."
    }
}
