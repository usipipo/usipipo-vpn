# Diseño — Integración de usipipo-vpn (Android) con la API de usipipo-ctrl

- **Fecha:** 2026-12-10
- **Rama:** `feat/integracion-api-usipipoctrl` (desde `main`)
- **Estado:** aprobado por el humano (diseño en chat), pendiente de plan de implementación
- **API objetivo:** `https://api.usipipo.dpdns.org` (endpoints: `/auth/register`, `/auth/login`, `/vpn/config`, `/vpn/cancel`, `/admin/activate-subscription`)

## Contexto y objetivo

La app Android `usipipo-vpn` gestiona túneles WireGuard de forma local (importar `.conf` por QR o archivo, guardar cifrado, conectar). Hoy no tiene cuenta, ni autenticación, ni suscripción. El objetivo es integrarla con el control plane `usipipo-ctrl` ya desplegado, para que el usuario:

1. Se registre e inicie sesión desde la app.
2. Obtenga el `.conf` de su peer directamente desde la API (sin importar archivo ni QR).
3. Vea su plan (free/paid) y estado de sesión en una pantalla de Cuenta.
4. Tenga una entrada "¿Quieres usipipo VPN premium?" en la pantalla Importar que lleve al flujo de cuenta.
5. Tenga un icono de perfil al inicio de Ajustes para iniciar sesión / gestionar cuenta.

Phase 0 del control plane: sin proveedor de pago, `/admin/activate-subscription` es gratuito y asigna plan `free`. El distintivo "Premium" será real cuando Phase 1 (proveedor de pago) pase el plan a `paid`.

## Alcance

**Dentro:**
- Cliente Ktor (`ktor-client` + `ktor-client-json`) con base URL `https://api.usipipo.dpdns.org`.
- Repositorio de API: registro, login, descarga de `.conf`, cancelación, activación de suscripción.
- Modelo de sesión (`AuthSession`) y persistencia del JWT en `AppSettings` (SharedPreferences existente).
- Pantalla de Cuenta (`ui/account/`): login, registro, ver plan, descargar `.conf`, cerrar sesión.
- Icono de perfil en el hub de Ajustes (primera fila), navegando a Cuenta.
- Entrada "¿Quieres usipipo VPN premium?" en Importar, navegando a Cuenta.
- Guardado del `.conf` descargado en `EncryptedFileConfigStore` (existente) y marcado como premium/activo.
- Tests JVM para repositorio y ViewModel (rojo primero, CI verifica).

**Fuera:**
- Proveedor de pago real (Phase 1).
- Cambio de las 4 pestañas de `MainTab` (Home, Profiles, Import, Settings).
- Lógica de conexión del túnel (`tunnel/`) — no se toca.
- Librerías de navegación (Compose Navigation) — se mantiene la navegación actual sin librería.

## Enfoque elegido

**A — Reutilizar componentes existentes al máximo.** El repositorio ya tiene `AppContainer` (DI manual), `AppSettings` (SharedPreferences), `EncryptedFileConfigStore` (almacén cifrado con Keystore), `TunnelManager`/`WireGuardTunnelManager` (motor de conexión) y patrones de ViewModel + StateFlow. Se añade solo la capa de red (Ktor), el repositorio de API, el ViewModel de cuenta y las pantallas. No se inventan abstracciones ni dependencias innecesarias.

**Descartado:** Retrofit (no está en el proyecto y requiere Gson adicional); OkHttp + parseo manual con `org.json` (más verboso, menos tipado); crear nuevo almacén de preferencias (AppSettings ya existe).

## §1 — Capa de red y repositorio

### `UsipipoApiClient` (`data/UsipipoApiClient.kt`)

Cliente Ktor único para toda la app:

```kotlin
val client = HttpClient(CIO) {
    install(JsonFeature) { serializer = KotlinxSerializationSerializer(Json) }
    defaultRequest {
        url("https://api.usipipo.dpdns.org")
        contentType(ContentType.Application.Json)
        accept(ContentType.Application.Json)
        timeout = HttpTimeout(readTimeoutMs = 10_000, connectTimeoutMs = 10_000)
    }
}
```

Base URL fija desde `BuildConfig.USIPIPO_API_BASE_URL` (fallback a la URL de producción). Logging básico solo en debug.

### `UsipipoApiRepository` (`data/UsipipoApiRepository.kt`)

Expone métodos de dominio sin filtrar Ktor al resto de la app:

- `suspend register(email: String, password: String): Result<Unit>` → POST `/auth/register`
- `suspend login(email: String, password: String): Result<String>` → POST `/auth/login`, devuelve JWT
- `suspend getVpnConfig(token: String): Result<String>` → GET `/vpn/config` con `Authorization: Bearer`, devuelve texto `.conf`
- `suspend cancel(token: String): Result<Unit>` → POST `/vpn/cancel` con Bearer
- `suspend activateSubscription(email: String): Result<Unit>` → POST `/admin/activate-subscription` (sin auth en Phase 0)

Todos devuelven `Result<T>` para manejar errores de red y de API sin excepciones en la UI.

## §2 — Dominio: sesión y estado de suscripción

### `AuthSession` (`domain/AuthSession.kt`)

```kotlin
data class AuthSession(
    val email: String,
    val token: String,
    val plan: String,
    val isPremium: Boolean,
)
```

Inmutable. `isPremium = plan == "paid"`.

### `SubscriptionStatus` (`domain/SubscriptionStatus.kt`)

```kotlin
sealed class SubscriptionStatus {
    object None : SubscriptionStatus()
    object Free : SubscriptionStatus()
    object Paid : SubscriptionStatus()
}
```

### Persistencia del token

Reutilizar `AppSettings` (`settings/AppSettings.kt`) agregando claves:
- `auth_token` (String, vacía si no hay sesión)
- `auth_email` (String)
- `auth_plan` (String, default "free")

No se crea nuevo archivo de preferencias.

## §3 — ViewModel de cuenta

### `AccountViewModel` (`ui/account/AccountViewModel.kt`)

Estado (`UiState`):
- `session: AuthSession?` (nulo si no hay sesión)
- `isLoading: Boolean`
- `error: String?`

Acciones:
- `login(email, password)` → llama al repositorio, guarda token en `AppSettings`, actualiza `session`
- `register(email, password)` → registra, luego intenta activar suscripción (endpoint admin gratuito), luego login implícito
- `logout()` → limpia `AppSettings`, `session = null`
- `fetchVpnConfig()` → GET `/vpn/config`, guarda el `.conf` en `EncryptedFileConfigStore`, marca como activo

ViewModel recibe `UsipipoApiRepository` y `AppSettings` vía `AppContainer`.

## §4 — Pantallas UI

### `AccountScreen` (`ui/account/AccountScreen.kt`)

**Sin sesión:** formulario de login (email, password, botón "Iniciar sesión") + enlace "Crear cuenta" que muestra formulario de registro (email, password, botón "Registrarse").

**Con sesión:** tarjeta con email, chip de plan ("Premium" o "Gratis"), botón "Descargar .conf de usipipo" (llama a `fetchVpnConfig()`), botón "Cerrar sesión".

### `AccountRoute` (`ui/account/AccountRoute.kt`)

Recibe `AppContainer`, construye `AccountViewModel`, expone `AccountScreen(container, viewModel, onDone)` donde `onDone` vuelve a la pantalla de origen.

### Modificación: `SettingsScreen` / `SettingsCatalog`

Primera fila del hub de Ajustes (antes que los grupos): icono de perfil (`ic_account`), título "Cuenta", resumen del email si hay sesión o "Iniciar sesión" si no. Al tocar navega a `AccountRoute`.

Se agrega `SettingsRoute.Account` al enum y una entrada en `SettingsCatalog`.

### Modificación: `ImportScreen`

Debajo de las dos opciones existentes (QR y archivo), una tarjeta adicional: "¿Quieres usipipo VPN premium?" con subtítulo "Crea una cuenta y obtén tu configuración directamente desde la API". Al tocar navega a `AccountRoute`.

## §5 — Flujo premium (Phase 0 → Phase 1)

1. Usuario toca "¿Quieres usipipo VPN premium?" en Importar.
2. Se abre Cuenta → se registra (`/auth/register`).
3. Se activa suscripción (`/admin/activate-subscription`, plan `free` en Phase 0).
4. Se descarga `.conf` (`/vpn/config`), se guarda cifrado en `EncryptedFileConfigStore`, aparece en Configuraciones/Perfil.
5. La pantalla de Cuenta muestra "Gratis" (plan `free`) hasta Phase 1, donde el plan pasará a `paid` y mostrará "Premium".

## §6 — Qué NO se toca (ponytail)

- Lógica de conexión del túnel (`tunnel/`, `WireGuardTunnelManager`, `TunnelForegroundService`) — solo se le pasa el `.conf` ya guardado.
- `MainTab` de 4 pestañas — se mantiene sin cambios.
- Navegación sin librería de Compose Navigation — se usa el patrón actual de `UsipipoRoot` + `AnimatedContent`.
- `UsipipoBottomBar` — sin cambios.

## §7 — Tests

- `UsipipoApiRepositoryTest`: fake del cliente Ktor (o `mockk` si se agrega), verifica URLs, headers, bodies y manejo de errores.
- `AccountViewModelTest`: repositorio falso, verifica estados de login/registro/logout y guardado de `.conf`.
- Todos en `app/src/test/` con JUnit 4, ejecutados por CI (`testDebugUnitTest`).

---

**Spec self-review:** revisado sin placeholders, sin contradicciones, scope acotado a Phase 0 del control plane. La única ambigüedad resuelta: el plan en Phase 0 es `free` (no `paid`), por eso la UI muestra "Gratis" hasta que exista proveedor de pago.

**Siguiente paso:** invocar `writing-plans` para crear el plan de implementación detallado.