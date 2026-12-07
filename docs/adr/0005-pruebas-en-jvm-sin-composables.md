# Pruebas en JVM, sin tests de instrumentación

Toda la lógica de la app se prueba en JVM con JUnit 4 (`app/src/test/`). No existe `app/src/androidTest/`: ningún composable se renderiza en un test. Las dependencias de test son solo `junit`, `kotlinx-coroutines-test` y `json`.

## Consequences

- La lógica que se quiere cubrir tiene que salir del composable: los helpers puros (`waveFraction`, `MotionTokens.duration`, la fórmula de luminancia de `PaletteContrastTest`) se extraen a funciones testables, y los ViewModel se prueban con fakes (`FakeSharedPreferences`, `Fakes.kt`).
- La apariencia de la UI se verifica por `@Preview` (revisadas a ojo y por compilación) y por tests que leen el código fuente como texto (`IconSetStyleTest`, `SwitchStyleTest`, `LauncherIconSafeZoneTest`).
- `testDebugUnitTest` en la CI cubre lógica, no píxeles. Un cambio visual necesita previews revisadas; un cambio de comportamiento necesita un test JVM que lo fije.
