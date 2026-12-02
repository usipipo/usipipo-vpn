package com.usipipo.vpn.data

import com.usipipo.vpn.settings.AppSettings

/**
 * Lee un `.conf` guardado y lo deja listo para el túnel.
 *
 * Es el único punto donde se inyectan las configuraciones antes de pasar al túnel:
 * 1. DNS de bloqueo de anuncios (AdBlockConfig)
 * 2. Rutas de túnel dividido (RoutesConfig)
 * 3. Apps excluidas (ExcludedAppsConfig)
 *
 * El `.conf` guardado en disco nunca se modifica: se prepara una copia en memoria.
 */
class ConfigTextReader(
    private val store: ConfigStore,
    private val appSettings: AppSettings,
    /**
     * Paquetes instalados en el dispositivo. `null` significa que no se pueden
     * consultar: en ese caso no se poda nada de la lista guardada.
     */
    private val installedPackages: (() -> Set<String>?)? = null,
) {

    private val adBlockConfig = AdBlockConfig(appSettings)
    private val routesConfig = RoutesConfig(appSettings)

    /**
     * Texto del `.conf` con todas las configuraciones inyectadas.
     *
     * Devuelve `null` si el `.conf` no existe.
     * Orden de aplicación: DNS → Rutas → Apps excluidas.
     */
    suspend fun readForTunnel(configId: String): String? {
        var text = store.readText(configId) ?: return null

        // 1. Aplicar DNS de bloqueo de anuncios (si está activo)
        text = adBlockConfig.inject(text)

        // 2. Aplicar rutas de túnel dividido (puede leer el DNS ya definitivo)
        text = routesConfig.inject(text, adBlockConfig.dnsToInject)

        // 3. Aplicar apps excluidas
        var excluidas = ExcludedAppsConfig.decode(appSettings.excludedApps)
        installedPackages?.invoke()?.let { instalados ->
            val vivas = ExcludedAppsConfig.keepInstalled(excluidas, instalados)
            if (vivas != excluidas) {
                appSettings.excludedApps = ExcludedAppsConfig.encode(vivas)
                excluidas = vivas
            }
        }
        text = ExcludedAppsConfig.inject(text, excluidas)

        return text
    }
}
