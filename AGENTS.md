# uSipipo VPN — AGENTS.md

Guía de operación para agentes que trabajan en este repositorio. Lee este archivo antes de tocar código. Todo lo que no cabe aquí vive detrás de context pointers nombrados; ábrelos solo cuando la tarea lo requiera.

## Qué es este proyecto

**uSipipo VPN** es una app Android (Kotlin + Jetpack Compose) que gestiona túneles WireGuard. Pantallas: Inicio (conectar/desconectar, tarjeta del perfil activo), Configuraciones (mis perfiles / favoritos), Importar (QR y archivo `.conf`), Diagnóstico (registro, acerca de, actualizaciones). Tema claro y oscuro con paleta azul noche / azules pastel. Navegación por barra inferior de 4 pestañas sin librería de navegación.

## Stack y versiones (fuente de verdad: entorno)

No restates lo que el entorno ya confiesa. Consulta directamente:

- `gradle/libs.versions.toml` — AGP 9.3.3, Kotlin 2.3.21, Compose BOM 2026.08.00, dependencias
- `app/build.gradle.kts` — compileSdk 37, minSdk 26, targetSdk 36, Java 17, Compose habilitado
- `.github/workflows/android-ci.yml` — CI: `./gradlew testDebugUnitTest` + `assembleDebug` + `assembleRelease`

## Entorno: máquina de escritura, verificación en CI

Esta máquina es **solo de escritura de código**: el toolchain (JDK 17, Android SDK, Gradle) vive en GitHub Actions, no aquí.

- **No se instala nada**: ni JDK, ni Android SDK, ni Gradle, ni dependencias del sistema, ni con `apt`, ni con `sdkmanager`, ni por descarga directa. El repo ya trae `gradlew` y su wrapper: son de CI, aquí no se ejecutan.
- **El agente escribe código; la CI verifica**: `android-ci.yml` corre en cada push y PR a `main` (`testDebugUnitTest`, `assembleDebug`, `assembleRelease`). El veredicto de la CI es el que manda.
- **Un test que no se puede ejecutar aquí no bloquea el trabajo**: escribe el test primero, deja documentado qué falla y por qué (el rojo), y deja que la CI lo confirme.
- Si una tarea parece pedir un build local, la respuesta es el código y la CI, no preparar la máquina.

## Estructura del código (paquete `com.usipipo.vpn`)

```
domain/          Modelos de dominio (SavedConfig, TunnelState, HomeMessage…)
data/            Almacén cifrado (ConfigStore, EncryptedFileConfigStore, Crypto, ConfigImporter)
tunnel/          Motor del túnel (TunnelManager, WireGuardTunnelManager)
diagnostics/     Registro y diagnóstico (AppLog, LogRedactor, ReportBuilder…)
update/          Comprobación de actualizaciones (UpdateChecker, ReleaseInfo…)
UsipipoApp.kt    Punto de entrada de la app (raiz del paquete)
ui/
  home/          Pantalla Inicio (HomeScreen, HomeViewModel)
  configs/       Pantalla Configuraciones (ConfigsScreen, ConfigCard, ConfigsFilter)
  importer/      Pantalla Importar (ImportScreen, ImportViewModel, QR + archivo)
  diagnostics/   Pantalla Diagnóstico (DiagnosticsScreen, AboutSection)
  details/       Detalles y estadísticas (pantalla Detalles, esta fase)
  components/    Componentes compartidos (UsipipoCard, AppHeader, AppLogo, IconTile, UsipipoBottomBar, ConnectButton)
  nav/           Navegación (MainTab, UsipipoRoot)
  theme/         Tema (Theme.kt, Atmosphere.kt, Motion.kt, colores claro/oscuro)
```

Regla de co-locación: cada pantalla vive en su propio paquete bajo `ui/` con su ViewModel, su Screen y sus componentes privados. Los componentes compartidos viven en `ui/components/`.

## Cómo trabajar (steps)

1. **Lee el plan antes de implementar.** Las fases están en `docs/plans/`. Cada fase compila y se prueba por separado.
2. **Crea una rama por fase.** `feat/mockup-fase<N>` desde `main`. No hagas push a `main` directamente.
3. **Escribe tests antes del código** (TDD) cuando la tarea lo requiera: el test se escribe primero; el rojo→verde lo confirma la CI. Los tests corren en JVM con JUnit 4.
4. **Verifica en la CI, no en local:** push a la rama + PR → `android-ci.yml` ejecuta `testDebugUnitTest`, `assembleDebug` y `assembleRelease`. Antes de pedir revisión, comprueba que el workflow está en verde.
5. **Commitea en español con convencional commits:** `feat(ui): …`, `fix(ui): …`, `docs: …`
6. **No toques la lógica de conexión del túnel** salvo que la fase lo autorice explícitamente.
7. **No inventes APIs ni librerías.** Antes de escribir un símbolo que no exista en este repo, compruébalo en una fuente real: documentación oficial o Context7 para librerías, y el propio código del repo para lo que ya tenemos. Igual con los datos: si un caché, un campo o un permiso no existe, no lo des por hecho. Los tres fallos que más CI han quemado en este proyecto salieron de aquí: `CoroutineContext` importado de `kotlinx.coroutines` en vez de `kotlin.coroutines`, una anotación `@StringResXP` que no existe (la real es `@StringRes`), y una caché de ping que nunca existió. La regla es simple: **si no lo has visto en una fuente, no lo escribas.**

## Context pointers (abre solo cuando la tarea lo requiera)

| Pointer | Qué contiene | Cuando usarlo |
|---------|-------------|---------------|
| `CONTEXT.md` | Vocabulario del dominio (SavedConfig, TunnelState, PaletteVariant, SettingsRoute…) y relaciones entre conceptos | Antes de nombrar algo nuevo, para usar el término que ya existe y no inventar sinónimos |
| `docs/adr/` | Decisiones de arquitectura ya tomadas, con sus alternativas descartadas | Antes de proponer un refactor o una dependencia: puede que ya esté decidido |
| `CODING_STANDARDS.md` | Estándares de código Kotlin + Compose, reglas de nombrado, imports, Compose | Cada vez que escribas o modifies código Kotlin |
| `CONTRIBUTING.md` | Flujo de ramas, commits, CI, revisión de pull requests | Antes de abrir una PR o crear una rama |
| `docs/plans/` | Planes de implementación por fase (mockup design, fase 1, fase 2…) | Al iniciar una nueva fase o tarea |
| `docs/design/` | Mockups, assets, paletas de color, logo | Cuando necesites referencias visuales exactas |
| Context7 | Documentación de librerías y plataforma | Antes de usar una API que no esté ya en el repo (paso 7) |

## Leading words (usar en prompts y commits)

- **tight**: bucle o cambio pequeño, determinista, sin sobreconstrucción
- **red**: estado de fallo observable y binario (un test que falla antes de implementar)
- **green**: tests pasando, build verde

---

## Completion criteria (para este documento)

- [ ] Cada agente nuevo puede entender qué hace la app y dónde vive cada cosa en 5 minutos
- [ ] Cada cambio de código puede verificarse contra `CODING_STANDARDS.md`
- [ ] Cada contribución puede seguirse contra `CONTRIBUTING.md`
- [ ] Cada término nuevo de dominio se nombra con el vocabulario de `CONTEXT.md`, y cada decisión de arquitectura nueva se registra como ADR
