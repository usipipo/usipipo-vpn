package com.usipipo.vpn.ui.account

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.heightIn
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.UiMode
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import com.usipipo.vpn.R
import com.usipipo.vpn.domain.AuthSession
import com.usipipo.vpn.ui.components.AppHeader
import com.usipipo.vpn.ui.components.UsipipoCard
import androidx.lifecycle.compose.collectAsStateWithLifecycle

/**
 * Contrato mínimo que necesita la pantalla de Cuenta: estado de UI y las acciones de
 * sesión. Tanto [AccountViewModel] como el fake de vista previa lo implementan.
 */
interface AccountUiController {
    val ui: StateFlow<AccountViewModel.AccountUiState>
    fun login(email: String, password: String)
    fun register(email: String, password: String)
    fun fetchVpnConfig()
    fun cancelSubscription()
    fun logout()
}

/**
 * Pantalla de Cuenta de usipipo-ctrl.
 *
 * Sin sesion muestra login y registro. Con sesion muestra el email, el plan, el boton para
 * descargar el .conf de usipipo y el boton de cerrar sesion.
 *
 * @param controller logica de la cuenta (login, registro, descarga del .conf, logout).
 * @param onDone se invoca al cerrar sesion para que el llamante vuelva a la pantalla anterior.
 */
@Composable
fun AccountScreen(controller: AccountUiController, onDone: () -> Unit) {
    val ui by controller.ui.collectAsStateWithLifecycle()
    var isRegister by remember { mutableStateOf(false) }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 8.dp),
    ) {
        AppHeader()

        Text(
            text = stringResource(R.string.title_account),
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onBackground,
        )

        ui.error?.let { error ->
            Text(
                text = error,
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(top = 8.dp, bottom = 16.dp),
            )
        }

        if (ui.session == null) {
            UsipipoCard(modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text(stringResource(R.string.label_email)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    label = { Text(stringResource(R.string.label_password)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            if (isRegister) {
                Button(
                    onClick = { controller.register(email, password) },
                    modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp),
                ) { Text(stringResource(R.string.btn_registrarse)) }
                TextButton(
                    onClick = { isRegister = false },
                    modifier = Modifier.fillMaxWidth(),
                ) { Text(stringResource(R.string.btn_login)) }
            } else {
                Button(
                    onClick = { controller.login(email, password) },
                    modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp),
                ) { Text(stringResource(R.string.btn_login)) }
                TextButton(
                    onClick = { isRegister = true },
                    modifier = Modifier.fillMaxWidth(),
                ) { Text(stringResource(R.string.btn_registrarse)) }
            }
        } else {
            // ui.session no es nulo en esta rama; el smart-cast no aplica a la propiedad del flujo de estado.
            val session = ui.session!!
            Text(
                text = session.email,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = if (session.isPremium) stringResource(R.string.label_plan_premium) else stringResource(R.string.label_plan_free),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(top = 4.dp),
            )

            Button(
                onClick = { controller.fetchVpnConfig() },
                modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp),
            ) { Text(stringResource(R.string.btn_download_conf)) }

            TextButton(
                onClick = { controller.cancelSubscription(); onDone() },
                modifier = Modifier.fillMaxWidth(),
            ) { Text(stringResource(R.string.btn_cancelar)) }

            Button(
                onClick = { controller.logout(); onDone() },
                modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp),
            ) { Text(stringResource(R.string.btn_logout)) }
        }
    }
}

@Preview(name = "Cuenta - sin sesión")
@Preview(name = "Cuenta - sin sesión oscuro", uiMode = UiMode.NIGHT_YES)
@Composable
private fun PreviewCuentaSinSesion() {
    com.usipipo.vpn.ui.theme.UsipipoTheme {
        androidx.compose.material3.Surface {
            AccountScreen(controller = FakeAccountViewModel(), onDone = {})
        }
    }
}

@Preview(name = "Cuenta - con sesión")
@Preview(name = "Cuenta - con sesión oscuro", uiMode = UiMode.NIGHT_YES)
@Composable
private fun PreviewCuentaConSesion() {
    com.usipipo.vpn.ui.theme.UsipipoTheme {
        androidx.compose.material3.Surface {
            AccountScreen(
                controller = FakeAccountViewModel(
                    session = AuthSession(
                        email = "user@usipipo.com",
                        token = "tok",
                        plan = "paid",
                        isPremium = true,
                    ),
                ),
                onDone = {},
            )
        }
    }
}

/** ViewModel de repuesto solo para previsualizar la pantalla. */
private class FakeAccountViewModel(
    private val session: AuthSession? = null,
) : AccountUiController {
    override val ui: StateFlow<AccountViewModel.AccountUiState> =
        MutableStateFlow(AccountViewModel.AccountUiState(session = session)).asStateFlow()
    override fun login(email: String, password: String) {}
    override fun register(email: String, password: String) {}
    override fun fetchVpnConfig() {}
    override fun logout() {}
    override fun cancelSubscription() {}
}
