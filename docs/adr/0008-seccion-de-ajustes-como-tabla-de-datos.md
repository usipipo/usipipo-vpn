# La sección de Ajustes es una tabla de datos, no un `when`

Cada sección de Ajustes tiene exactamente tres piezas y una entrada: un `Route` (envuelve la `Screen` y le pasa el `ViewModel`), una `Screen` (pinta) y un `ViewModel` (expone el estado). Las secciones se declaran como datos en `SettingsCatalog.kt` (`SETTINGS_ENTRIES` y `SETTINGS_GROUPS`), con su icono y su título; el hub `SettingsScreen` solo las pinta.

## Considered Options

- **Un `when` por sección en el hub** — descartado: obliga a tocar el hub cada vez que se añade una sección, y el orden de las tarjetas quedaría codificado en una cadena de `if`.
- **Una pantalla genérica parametrizada por la sección** — descartado: las once pantallas comparten estructura pero no contenido; una abstracción con once parámetros no es más simple que once pantallas.

## Consequences

- Añadir una sección toca tres sitios: el `Route`/`Screen`/`ViewModel` nuevos, la entrada en `SettingsCatalog.kt`, y la navegación. La navegación es un `when` exhaustivo sobre `SettingsRoute` dentro de `SettingsNavigation.kt` (ver [0010](0010-rutas-construyen-su-viewmodel.md)): si falta una variante, no compila.
- `AboutScreen` es la excepción: no tiene `Route` ni `ViewModel` porque no tiene estado propio.
- `SettingsViewModel.summary(route)` es un `when` exhaustivo sobre el enum: si falta una variante, no compila. Esa es la garantía que el resto del flujo no tiene.
- El catálogo es la fuente única: `SettingsCatalogTest` falla si una ruta del enum no tiene entrada, si una entrada se repite, si un grupo queda vacío o si una entrada no está en ningún grupo. Una fila que no abre nada ya no puede colarse en silencio.
