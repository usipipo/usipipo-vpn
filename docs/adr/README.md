# ADRs — decisiones de arquitectura de uSipipo VPN

Cada ADR registra una decisión ya tomada: qué se decidió, por qué, y qué se descartó. El vocabulario del dominio vive en [`CONTEXT.md`](../../CONTEXT.md).

| # | Decisión | Por qué importa |
|---|---|---|
| [0001](0001-motor-de-paletas-por-tokens-explicitos.md) | Motor de paletas por tokens explícitos | Cada paleta son 29 tokens por modo, escritos a mano para garantizar contraste. No hay color semilla ni paletas en runtime. |
| [0002](0002-navegacion-sin-libreria.md) | Navegación propia sin librería | `MainTab` y `SettingsRoute` resuelven destinos con `when`/`if`. Cero dependencias de navegación; `UsipipoRoot.kt` es el punto de fricción resultante. |
| [0003](0003-verificacion-por-ci.md) | Verificación por CI, no por build local | La máquina no tiene JDK ni Gradle. El rojo se ve en la CI, y por eso cada tarea lleva dos commits. |
| [0004](0004-app-settings-sobre-shared-preferences.md) | Ajustes sobre `SharedPreferences`, sin DataStore | 17 ajustes con clave string y valor por defecto explícito. `fromKey` protege la preferencia guardada de los renombrados. |
| [0005](0005-pruebas-en-jvm-sin-composables.md) | Pruebas en JVM, sin instrumentación | 100 ficheros de test JUnit 4; ningún composable se renderiza en un test. La lógica sale del composable para poder fijarse. |
| [0006](0006-respetar-reduce-motion.md) | Toda animación respeta la reducción de movimiento | `MotionTokens.duration(...)` devuelve 0 y no se crea ninguna transición infinita con reducción activa. |
| [0007](0007-motor-de-estado-por-viewmodel.md) | El motor de estado vive en los ViewModel | Las pantallas reciben datos; el ViewModel observa la fuente de verdad y proyecta a un `UiState` inmutable. |
| [0008](0008-seccion-de-ajustes-como-tabla-de-datos.md) | La sección de Ajustes es una tabla de datos | Cada sección es `Route` + `Screen` + `ViewModel`; el catálogo declara el orden como datos (`SETTINGS_GROUPS`) y la navegación es un `when` exhaustivo. |
| [0009](0009-colores-por-token-en-composables.md) | Los colores salen de tokens, no de literales | 104 de los 106 hex del código son las tablas de paleta. El resto son tokens y `CompositionLocal`. |
| [0010](0010-rutas-construyen-su-viewmodel.md) | Cada ruta construye su propio ViewModel | `UsipipoRoot.kt` es solo navegación; cada `Route` recibe el `AppContainer` y arma su `ViewModel`. La navegación de Ajustes vive en `SettingsNavigation.kt`. |
| [0011](0011-invariantes-en-el-almacen-de-perfiles.md) | Los invariantes del perfil se garantizan en el almacén | Nombre no vacío, nombre único e índice igual a los archivos en disco. La validación vive en la frontera de persistencia, no en la pantalla. |

| [0012](0012-identidad-fija-azul-noche-ambar.md) | Identidad fija de color «Azul Noche + Ámbar», sin paletas seleccionables | Paleta única y fija (`fixedTokens`); 0001 queda supersedido como historia. |

## Cómo escribir uno nuevo

1. Numeración secuencial `NNNN-slug.md` en este directorio.
2. Plantilla: una frase de contexto + la decisión + el porqué. Secciones opcionales solo si aportan: `Considered Options` (alternativas descartadas que valen la pena recordar) y `Consequences` (efectos no obvios aguas abajo).
3. No se escribe un ADR para lo que es fácil de revertir ni para lo que nadie cuestionaría. Criterio: difícil de revertir + sorprendente sin contexto + resultado de un trade-off real.
