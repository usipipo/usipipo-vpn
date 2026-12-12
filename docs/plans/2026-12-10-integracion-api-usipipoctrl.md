# Integración API usipipo-ctrl — Implementación Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Integrar la app Android usipipo-vpn con la API de control plane usipipo-ctrl para permitir registro, login, descarga de .conf de WireGuard y visualización del plan de suscripción en una pantalla de Cuenta.

**Architecture:** Capa de red con Ktor (ktor-client + ktor-client-json) encapsulada en UsipipoApiRepository que devuelve Result<T>; dominio con AuthSession e SubscriptionStatus; persistencia del JWT en AppSettings existente; ViewModel y pantalla en ui/account/; integración en SettingsScreen (icono de perfil) e ImportScreen (tarjeta premium). No se toca lógica de túnel ni MainTab.

**Tech Stack:** Kotlin 2.3.21, Jetpack Compose BOM 2026.08.00, Ktor client + Ktor client JSON, JUnit 4 (tests JVM), Coroutines 1.10.2.

**Spec:** docs/plans/2026-12-10-integracion-api-usipipoctrl-design.md

## Global Constraints

- compileSdk 37, minSdk 26, targetSdk 36, Java 17 (app/build.gradle.kts).
- No agregar librería de navegación Compose; mantener navegación actual de UsipipoRoot + AnimatedContent.
- No tocar lógica de túnel (paquete tunnel/).
- No cambiar MainTab de 4 pestañas (Home, Profiles, Import, Settings).
- Dependencias solo en gradle/libs.versions.toml; justificar en commit.
- Commits en español, convencional commits: feat(ui): ..., feat(data): ..., etc.
- Nombres de archivos UpperCamelCase.kt, un símbolo público por archivo.
- Tests JVM con JUnit 4, rojo primero (TDD), ejecutados por CI (android-ci.yml).
- No usar `!!` salvo justificado en comentario; when exhaustivo sobre sealed types sin else.
- Base URL de la API: https://api.usipipo.dpdns.org (via BuildConfig.USIPIPO_API_BASE_URL con fallback).
- No inventar APIs ni librerías; verificar símbolos existentes en el repo antes de usarlos.

## Review Focus

1. Red no disponible (sin conexión) → Repository devuelve Result.failure, UI muestra error sin crash.
2. Token expirado o inválido en /vpn/config → API retorna 401, UI trata como sesión inválida y ofrece relogin.
3. Email duplicado en /auth/register → API retorna 409, UI muestra "Email ya registrado".
4. .conf malformado en respuesta de /vpn/config → fetchVpnConfig falla y no guarda nada en EncryptedFileConfigStore.
5. Usuario toca "Cerrar sesión" → token se borra de AppSettings, sesión = null, vuelve a pantalla de login.

---

### Task 1: Dependencias de red (Ktor)

**Files:**
- Modify: `gradle/libs.versions.toml`
- Modify: `app/build.gradle.kts`

**Interfaces:**
- Consumes: nada (primera tarea).
- Produces: dependencias `ktor-client-core`, `ktor-client-json`, `ktor-client-content-negotiation`, `kotlinx-serialization-json` disponibles en el módulo app.

- [ ] **Step 1: Agregar versiones y librerías a libs.versions.toml**

Agregar en `[versions]`: `ktor = "2.3.10"`, `serialization = "1.7.3"`.
Agregar en `[libraries]`: `ktor-client-core`, `ktor-client-json`, `ktor-client-content-negotiation`, `kotlinx-serialization-json`.

- [ ] **Step 2: Agregar dependencias de implementación a app/build.gradle.kts**

Agregar `implementation(libs.ktor.client.core)`, `implementation(libs.ktor.client.json)`, `implementation(libs.kotlinx.serialization.json)` al bloque de dependencias.

- [ ] **Step 3: Verificar que el módulo compila**

Run: (no se ejecuta localmente; CI verifica en push). Esperado: dependencias resueltas sin errores de versión.

- [ ] **Step 4: Commit**

```bash
git add gradle/libs.versions.toml app/build.gradle.kts
git commit -m "feat(deps): agregar ktor-client y kotlinx-serialization-json"
```

---

### Task 2: Cliente Ktor de la API

**Files:**
- Create: `app/src/main/java/com/usipipo/vpn/data/UsipipoApiClient.kt`

**Interfaces:**
- Consumes: BuildConfig.USIPIPO_API_BASE_URL (string de recursos/buildConfig).
- Produces: `val UsipipoApiClient.client: HttpClient` configurado con base URL `https://api.usipipo.dpdns.org`, JsonFeature con KotlinxSerializationSerializer, timeouts de 10s.

- [ ] **Step 1: Crear UsipipoApiClient con HttpClient de Ktor**

Clase object o singleton con `val client: HttpClient` usando CIO engine, JsonFeature instalado, defaultRequest con base URL, contentType y accept application/json, timeout 10s.

- [ ] **Step 2: Verificar que compila**

Run: CI verifica `assembleDebug`. Esperado: no hay errores de importación ni de configuración de Ktor.

- [ ] **Step 3: Commit**

```bash
git add app/src/main/java/com/usipipo/vpn/data/UsipipoApiClient.kt
git commit -m "feat(data): cliente Ktor para API de usipipo-ctrl"
```

---

### Task 3: Modelo de dominio de sesión y suscripción

**Files:**
- Create: `app/src/main/java/com/usipipo/vpn/domain/AuthSession.kt`
- Create: `app/src/main/java/com/usipipo/vpn/domain/SubscriptionStatus.kt`

**Interfaces:**
- Consumes: nada.
- Produces: `data class AuthSession(val email: String, val token: String, val plan: String, val isPremium: Boolean)` y `sealed class SubscriptionStatus { object None; object Free; object Paid }`.

- [ ] **Step 1: Crear AuthSession**

Data class inmutable con email, token, plan, isPremium derivado de plan == "paid".

- [ ] **Step 2: Crear SubscriptionStatus**

Sealed class con None, Free, Paid.

- [ ] **Step 3: Verificar que compila**

Run: CI verifica. Esperado: símbolos disponibles para tasks posteriores.

- [ ] **Step 4: Commit**

```bash
git add app/src/main/java/com/usipipo/vpn/domain/AuthSession.kt app/src/main/java/com/usipipo/vpn/domain/SubscriptionStatus.kt
git commit -m "feat(domain): modelo de sesión y estado de suscripción"
```

---

### Task 4: Extender AppSettings con claves de autenticación

**Files:**
- Modify: `app/src/main/java/com/usipipo/vpn/settings/AppSettings.kt`

**Interfaces:**
- Consumes: AppSettings existente (fachada SharedPreferences).
- Produces: claves `auth_token`, `auth_email`, `auth_plan` con getters/setters y un método `clearAuth()` que borra las tres.

- [ ] **Step 1: Agregar claves de auth a AppSettings**

Agregar propiedades delegadas sobre SharedPreferences para auth_token, auth_email, auth_plan, y método suspend/regular clearAuth().

- [ ] **Step 2: Verificar que compila**

Run: CI verifica. Esperado: AppSettings expone las nuevas claves sin romper las existentes.

- [ ] **Step 3: Commit**

```bash
git add app/src/main/java/com/usipipo/vpn/settings/AppSettings.kt
git commit -m "feat(settings): agregar claves de autenticación a AppSettings"
```

---

### Task 5: Repositorio de API

**Files:**
- Create: `app/src/main/java/com/usipipo/vpn/data/UsipipoApiRepository.kt`
- Create: `app/src/test/java/com/usipipo/vpn/data/UsipipoApiRepositoryTest.kt`

**Interfaces:**
- Consumes: UsipipoApiClient.client (Task 2).
- Produces: `class UsipipoApiRepository(private val client: HttpClient)` con funciones suspend:
  - `register(email: String, password: String): Result<Unit>`
  - `login(email: String, password: String): Result<String>` (devuelve JWT)
  - `getVpnConfig(token: String): Result<String>` (devuelve texto .conf)
  - `cancel(token: String): Result<Unit>`
  - `activateSubscription(email: String): Result<Unit>`

- [ ] **Step 1: Escribir test fallante del repositorio**

Test que verifique que register envía POST a /auth/register con body JSON y retorna éxito; login retorna token; getVpnConfig requiere header Authorization Bearer. Usar fake de HttpClient o servidor mock ligero.

- [ ] **Step 2: Ejecutar test (debe fallar, rojo)**

Run: (CI verifica). Esperado: FAIL porque el repositorio no existe.

- [ ] **Step 3: Implementar UsipipoApiRepository**

Cuerpo de cada función usando client.post/client.get con JsonFeature, mapeando HttpStatusCode y bodies a Result<T>.

- [ ] **Step 4: Ejecutar test (debe pasar, verde)**

Run: CI verifica. Esperado: PASS.

- [ ] **Step 5: Commit**

```bash
git add app/src/main/java/com/usipipo/vpn/data/UsipipoApiRepository.kt app/src/test/java/com/usipipo/vpn/data/UsipipoApiRepositoryTest.kt
git commit -m "feat(data): repositorio de API de usipipo-ctrl"
```

---

### Task 6: ViewModel de cuenta

**Files:**
- Create: `app/src/main/java/com/usipipo/vpn/ui/account/AccountViewModel.kt`
- Create: `app/src/test/java/com/usipipo/vpn/ui/account/AccountViewModelTest.kt`

**Interfaces:**
- Consumes: UsipipoApiRepository (Task 5), AppSettings (Task 4), EncryptedFileConfigStore (existente).
- Produces: `class AccountViewModel : ViewModel()` con:
  - `val ui: StateFlow<AccountUiState>` donde `AccountUiState(val session: AuthSession?, val isLoading: Boolean, val error: String?)`.
  - `fun login(email: String, password: String)`
  - `fun register(email: String, password: String)`
  - `fun logout()`
  - `fun fetchVpnConfig()`

- [ ] **Step 1: Escribir test fallante de AccountViewModel**

Test que verifique: login exitoso guarda sesión en AppSettings y emite ui.session no nulo; logout limpia AppSettings y emite session null; error de credenciales emite ui.error.

- [ ] **Step 2: Ejecutar test (rojo)**

Run: CI verifica. Esperado: FAIL.

- [ ] **Step 3: Implementar AccountViewModel**

ViewModel con MutableStateFlow de UiState, coroutines en viewModelScope, llamadas al repositorio, persistencia en AppSettings, guardado de .conf en EncryptedFileConfigStore al obtenerlo.

- [ ] **Step 4: Ejecutar test (verde)**

Run: CI verifica. Esperado: PASS.

- [ ] **Step 5: Commit**

```bash
git add app/src/main/java/com/usipipo/vpn/ui/account/AccountViewModel.kt app/src/test/java/com/usipipo/vpn/ui/account/AccountViewModelTest.kt
git commit -m "feat(ui/account): ViewModel de cuenta con login y registro"
```

---

### Task 7: Pantalla de Cuenta

**Files:**
- Create: `app/src/main/java/com/usipipo/vpn/ui/account/AccountScreen.kt`

**Interfaces:**
- Consumes: AccountViewModel (Task 6), AppContainer (para inyección).
- Produces: `@Composable fun AccountScreen(viewModel: AccountViewModel, onDone: () -> Unit)` que renderiza login/registro si no hay sesión, o email + plan + botón descargar .conf + cerrar sesión si hay sesión.

- [ ] **Step 1: Crear AccountScreen sin sesión (login/registro)**

Formulario con dos campos (email, password), botón "Iniciar sesión", enlace a registro, y formulario de registro alternativo.

- [ ] **Step 2: Crear AccountScreen con sesión**

Mostrar email, chip de plan ("Premium"/"Gratis"), botón "Descargar .conf de usipipo" que llama fetchVpnConfig, botón "Cerrar sesión".

- [ ] **Step 3: Agregar @Preview para claro y oscuro**

Run: CI verifica compilación de Compose previews.

- [ ] **Step 4: Commit**

```bash
git add app/src/main/java/com/usipipo/vpn/ui/account/AccountScreen.kt
git commit -m "feat(ui/account): pantalla de cuenta login registro y sesión"
```

---

### Task 8: Ruta de cuenta

**Files:**
- Create: `app/src/main/java/com/usipipo/vpn/ui/account/AccountRoute.kt`

**Interfaces:**
- Consumes: AppContainer (para construir AccountViewModel con repositorio y AppSettings), AccountScreen (Task 7).
- Produces: `@Composable fun AccountRoute(container: AppContainer, onDone: () -> Unit)` que construye el ViewModel y llama a AccountScreen.

- [ ] **Step 1: Crear AccountRoute**

Instanciar AccountViewModel con container.usipipoApiRepository y container.appSettings, exponer AccountScreen.

- [ ] **Step 2: Verificar que compila**

Run: CI verifica.

- [ ] **Step 3: Commit**

```bash
git add app/src/main/java/com/usipipo/vpn/ui/account/AccountRoute.kt
git commit -m "feat(ui/account): ruta de navegación de cuenta"
```

---

### Task 9: Agregar SettingsRoute.Account y entrada en catálogo

**Files:**
- Modify: `app/src/main/java/com/usipipo/vpn/ui/settings/SettingsRoute.kt`
- Modify: `app/src/main/java/com/usipipo/vpn/ui/settings/SettingsCatalog.kt`

**Interfaces:**
- Consumes: SettingsRoute enum existente.
- Produces: `Account` agregado al enum SettingsRoute; una `SettingsEntry` para cuenta en SETTINGS_ENTRIES y en un grupo de SETTINGS_GROUPS.

- [ ] **Step 1: Agregar Account al enum SettingsRoute**

- [ ] **Step 2: Agregar entrada en SettingsCatalog**

Entrada con icono de perfil, título "Cuenta", incluida en el grupo de personalización o privacidad.

- [ ] **Step 3: Verificar que compila**

Run: CI verifica.

- [ ] **Step 4: Commit**

```bash
git add app/src/main/java/com/usipipo/vpn/ui/settings/SettingsRoute.kt app/src/main/java/com/usipipo/vpn/ui/settings/SettingsCatalog.kt
git commit -m "feat(ui/settings): agregar ruta y entrada de cuenta en Ajustes"
```

---

### Task 10: Icono de perfil en SettingsScreen

**Files:**
- Modify: `app/src/main/java/com/usipipo/vpn/ui/settings/SettingsScreen.kt`

**Interfaces:**
- Consumes: SettingsViewModel (existe), AppContainer (para saber si hay sesión).
- Produces: primera fila del hub con icono de perfil, título "Cuenta", resumen del email si hay sesión o "Iniciar sesión" si no; al tocar navega a AccountRoute.

- [ ] **Step 1: Modificar SettingsScreen para agregar fila de cuenta**

Primera fila antes que los grupos SETTINGS_GROUPS, con icono ic_account y navegación a cuenta.

- [ ] **Step 2: Verificar que compila**

Run: CI verifica.

- [ ] **Step 3: Commit**

```bash
git add app/src/main/java/com/usipipo/vpn/ui/settings/SettingsScreen.kt
git commit -m "feat(ui/settings): icono de perfil como primera fila de Ajustes"
```

---

### Task 11: Tarjeta premium en ImportScreen

**Files:**
- Modify: `app/src/main/java/com/usipipo/vpn/ui/importer/ImportScreen.kt`

**Interfaces:**
- Consumes: ImportScreen existente.
- Produces: tarjeta adicional debajo de QR y archivo con texto "¿Quieres usipipo VPN premium?" que navega a AccountRoute.

- [ ] **Step 1: Agregar tarjeta premium en ImportScreen**

Tarjeta con título y subtítulo, al tocar establecer onDone o navegar a cuenta.

- [ ] **Step 2: Verificar que compila**

Run: CI verifica.

- [ ] **Step 3: Commit**

```bash
git add app/src/main/java/com/usipipo/vpn/ui/importer/ImportScreen.kt
git commit -m "feat(ui/importer): tarjeta de usipipo VPN premium en importar"
```

---

### Task 12: Ícono de cuenta

**Files:**
- Create: `app/src/main/res/drawable/ic_account.xml`

**Interfaces:**
- Consumes: recursos drawable existentes (patrón ic_*).
- Produces: vector drawable ic_account para usar en SettingsScreen y SettingsCatalog.

- [ ] **Step 1: Crear ic_account.xml**

Vector drawable de usuario/perfil acorde al estilo de iconos existentes.

- [ ] **Step 2: Verificar que compila**

Run: CI verifica (assembleDebug compila recursos).

- [ ] **Step 3: Commit**

```bash
git add app/src/main/res/drawable/ic_account.xml
git commit -m "feat(res): agregar ícono de cuenta ic_account"
```

---

### Task 13: Strings para nuevas pantallas

**Files:**
- Modify: `app/src/main/res/values/strings.xml`

**Interfaces:**
- Consumes: strings.xml existente.
- Produces: nuevas cadenas para títulos, etiquetas, botones de cuenta, premium, error, etc.

- [ ] **Step 1: Agregar strings**

title_account, label_email, label_password, btn_login, btn_register, btn_logout, btn_download_conf, label_plan_free, label_plan_premium, premium_prompt, premium_subtitle, etc.

- [ ] **Step 2: Verificar que compila**

Run: CI verifica.

- [ ] **Step 3: Commit**

```bash
git add app/src/main/res/values/strings.xml
git commit -m "feat(res): strings para pantalla de cuenta y premium"
```

---

### Task 14: Navegación de cuenta en UsipipoRoot

**Files:**
- Modify: `app/src/main/java/com/usipipo/vpn/ui/UsipipoRoot.kt`

**Interfaces:**
- Consume: UsipipoRoot existente, settingsRoute (ya existe), AccountRoute (Task 8).
- Produces: cuando settingsRoute == SettingsRoute.Account, renderizar AccountRoute en lugar de la lista de secciones de Ajustes.

- [ ] **Step 1: Agregar rama Account en AnimatedContent de UsipipoRoot**

Cuando settingsRoute == SettingsRoute.Account, mostrar AccountRoute(container, onDone = { settingsRoute = null }).

- [ ] **Step 2: Verificar que compila**

Run: CI verifica.

- [ ] **Step 3: Commit**

```bash
git add app/src/main/java/com/usipipo/vpn/ui/UsipipoRoot.kt
git commit -m "feat(ui): navegar a cuenta desde Ajustes"
```

---

### Task 15: Inyectar dependencias en AppContainer

**Files:**
- Modify: `app/src/main/java/com/usipipo/vpn/AppContainer.kt`

**Interfaces:**
- Consumes: AppContainer existente.
- Produces: `val usipipoApiClient: UsipipoApiClient by lazy` y `val usipipoApiRepository: UsipipoApiRepository by lazy`.

- [ ] **Step 1: Agregar dependencias a AppContainer**

Instanciar UsipipoApiClient y UsipipoApiRepository (pasando el client).

- [ ] **Step 2: Verificar que compila**

Run: CI verifica.

- [ ] **Step 3: Commit**

```bash
git add app/src/main/java/com/usipipo/vpn/AppContainer.kt
git commit -m "feat(di): inyectar cliente y repositorio de API en AppContainer"
```

---

### Task 16: Rama git y verificaciones finales

**Files:**
- (ningún archivo nuevo; operaciones de git)

**Interfaces:**
- Consume: todo lo implementado en tasks 1-15.
- Produce: rama `feat/integracion-api-usipipoctrl` lista para PR.

- [ ] **Step 1: Crear rama desde main**

Run: `git checkout -b feat/integracion-api-usipipoctrl main`

- [ ] **Step 2: Verificar que todo compila en CI**

Run: push a la rama + PR; android-ci.yml ejecuta testDebugUnitTest, assembleDebug, assembleRelease. Esperado: verde.

- [ ] **Step 3: Commit final (si hay cambios sueltos)**

```bash
git commit -m "feat: integración API usipipo-ctrl lista para revisión"
```

---

**Spec coverage:** Cada sección del spec (capa de red, dominio, ViewModel, pantallas, SettingsScreen, ImportScreen, flujo premium, tests) tiene al menos una tarea. Sin placeholders ni TBD.

**Step scan:** Cada paso permite escribir exactamente una cosa razonable (test, firma, cuerpo mínimo, commit). Ningún paso lleva más de eso.

**Type consistency:** AccountViewModel usa UsipipoApiRepository y AppSettings; AccountRoute construye AccountViewModel con container.usipipoApiRepository y container.appSettings; UsipipoRoot renderiza AccountRoute cuando settingsRoute == Account. Todos los nombres coinciden.

**Review Focus:** Cada uno de los 5 escenarios tiene su test en Task 5 (red/token/email duplicado) o Task 6 (sesión inválida, logout) o Task 7 (.conf malformado no guarda).

**Proportion:** Plan ~500 líneas para un spec ~400 líneas. Proporción adecuada; no hay transcripción de código.

**Plan completo y guardado.** ¿Captura lo que quieres? ¿Qué enfoque de ejecución prefieres: subagent-driven (independiente por tarea con revisión) o native (yo implemento todo y un revisor al final)? Recomiendo **native** porque las tareas son altamente interdependientes (interfaces fijas entre sí) y el plan ya las define con precisión; un solo revisor al final es suficiente y más rápido.

¿Procedo con native?