# uSipipo VPN

App Android (Kotlin + Jetpack Compose) que gestiona túneles WireGuard. Pantallas: Inicio (conectar/desconectar, perfil activo), Configuraciones (mis perfiles / favoritos), Importar (QR y archivo `.conf`), Diagnóstico (registro, acerca de, actualizaciones). Tema claro y oscuro con paleta azul noche / azules pastel. Navegación por barra inferior de 4 pestañas sin librería de navegación.

## Language

**SavedConfig**:
La configuración guardada de un túnel WireGuard (nombre, endpoints, claves, reglas de split tunnel). `app/src/main/java/com/usipipo/vpn/domain/Models.kt`.

**TunnelState**:
Estado del túnel WireGuard: `Desconectado | Conectado | Fallo | SinRespuesta`. Afecta la UI (color del botón, animaciones). `app/src/main/java/com/usipipo/vpn/domain/Models.kt`.

**PingResult**:
Resultado de un ping con latencia, color y pérdida de paquetes. Se ve en la pantalla Detalles. `app/src/main/java/com/usipipo/vpn/domain/PingResult.kt`.

**CountryInfo**:
Información de un país (código ISO, nombre, código de bandera). `app/src/main/java/com/usipipo/vpn/domain/CountryInfo.kt`.

**HomeMessage**:
Mensaje mostrado en la pantalla de inicio (ej. «Ningún túnel activo», perfil del túnel activo). `app/src/main/java/com/usipipo/vpn/domain/Models.kt`.

**ThemeMode**:
Modo visual: `Sistema | Claro | Oscuro`. Persistido en `AppSettings` con la clave `theme_mode`. `app/src/main/java/com/usipipo/vpn/settings/AppSettings.kt`.

**PaletteVariant**:
Paleta de colores activa. Cada variante define 29 tokens por modo (claro y oscuro). El enum está en `app/src/main/java/com/usipipo/vpn/settings/PaletteVariant.kt`; los tokens en `PaletteTokens`.

**AtmospherePhase**:
Fase atmosférica de las animaciones del botón de conexión: `Calm | Drifting | Flowing`. Define la respiración y el ritmo del halo. `app/src/main/java/com/usipipo/vpn/ui/theme/Atmosphere.kt`.

**SettingsRoute**:
Sección dentro de la pantalla Ajustes: `Appearance | Security | HomeScreen | TrafficBubble | Notifications | Updates | Routes | AdBlock | Backup | Storage | About`. `app/src/main/java/com/usipipo/vpn/ui/settings/SettingsRoute.kt`.

**MainTab**:
Pestaña inferior principal: `Home | Settings | Profiles | Import`. `app/src/main/java/com/usipipo/vpn/ui/nav/MainTab.kt`.

**AppSettings**:
Fachada sobre `SharedPreferences` con los ajustes globales (tema, animaciones, paleta, notificaciones, burbuja, rutas). Persiste por clave string en el archivo `usipipo_settings`. `app/src/main/java/com/usipipo/vpn/settings/AppSettings.kt`.

**Avoid**:
- `Config` — puede ser la configuración guardada o la pantalla de Configuraciones. Usar `SavedConfig` para el dominio y «Configuraciones» para la UI.
- `Tema` — en código significa a veces el modo claro/oscuro y a veces la paleta de colores. Usar `ThemeMode` y `PaletteVariant` sin ambiguüedad.
- `Ruta` — `SettingsRoute` es una sección de Ajustes; una ruta de tráfico es una entrada de `routesEntries` (dominio, IPv4 o CIDR).

## Relationships

- Un `SavedConfig` produce un `TunnelState` al conectarse, y sus reglas de split tunnel alimentan `routesEntries`/`routesMode` en `AppSettings`.
- `PaletteVariant` y `ThemeMode` son decisiones independientes: el modo oscuro usa los tokens oscuros de la paleta activa, pero no cambia qué paleta está activa.
- `ThemeMode`, `PaletteVariant` y `animationsEnabled` viven en `AppSettings` y se observan con `AppSettings.observe()`; `Theme.kt` los combina en el tema de Compose.
- `MainTab.Settings` muestra la lista de `SettingsRoute`; cada `SettingsRoute` tiene su propia pantalla (Route + Screen + ViewModel) bajo `ui/settings/<sección>/`.
- Cada `Route` recibe el `AppContainer` y construye su propio `ViewModel`; `UsipipoRoot.kt` solo navega y la navegación de Ajustes vive en `ui/settings/SettingsNavigation.kt`.
- `PaletteVariant` y `ThemeMode` son datos de dominio (paquete `settings`), no de presentación: se persisten por clave y se reconstruyen con `fromKey`.

## Example dialogue

> **Dev:** "El usuario cambia la paleta en Apariencia. ¿Por qué Inicio no cambia al instante?"
> **Domain expert:** "Porque el cambio pasa por `AppSettings.palette`, que emite por `observe()`. Inicio no está suscrito a esa preferencia: lee su propio `HomeViewModel.uiState`. Son dos pantallas que comparten el dato, no una que empuja a la otra."
>
> **Dev:** "¿Y si además activa el modo oscuro?"
> **Domain expert:** "Son ejes separados. El modo oscuro decide qué mitad de los tokens de la paleta se usa; la paleta decide cuáles son esos tokens."
>
> **Dev:** "En `SettingsViewModel` el resumen de una sección dice «Tema: … · Animaciones: … · Paleta: …». ¿Son tres ajustes de Apariencia?"
> **Domain expert:** "Sí. Apariencia agrupa las tres cosas, pero cada una se guarda por su propia clave en `AppSettings`."

## Flagged ambiguities

- "config" aparecía con dos significados: la configuración guardada de un túnel y la pantalla de Configuraciones. Resuelto: `SavedConfig` para el dato, «Configuraciones» para la pantalla.
- "tema" aparecía con dos significados: modo claro/oscuro y paleta de colores. Resuelto: `ThemeMode` y `PaletteVariant` son términos distintos y no se usan entre sí.
- "ruta" aparecía con dos significados: sección de Ajustes y regla de tráfico dividido. Resuelto: `SettingsRoute` para navegación; `routesEntries`/`routesMode` para el túnel.
- "burbuja" podía confundirse con cualquier overlay: es la burbuja de tráfico sobre otras apps, activada por `bubbleEnabled` y dibujada por un overlay del sistema.