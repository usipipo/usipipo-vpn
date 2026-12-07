# La sección de Ajustes es una tabla de datos, no un `when`

Cada sección de Ajustes tiene exactamente tres piezas y una entrada: un `Route` (envuelve la `Screen` y le pasa el `ViewModel`), una `Screen` (pinta) y un `ViewModel` (expone el estado). El hub `SettingsScreen` declara las secciones como datos (`GROUPS: List<Group>`, `Group.sections: List<Section>`), con su icono, su título y su resumen.

## Considered Options

- **Un `when` por sección en el hub** — descartado: obliga a tocar el hub cada vez que se añade una sección, y el orden de las tarjetas quedaría codificado en una cadena de `if`.
- **Una pantalla genérica parametrizada por la sección** — descartado: las once pantallas comparten estructura pero no contenido; una abstracción con once parámetros no es más simple que once pantallas.

## Consequences

- Añadir una sección toca tres sitios: el `Route`/`Screen`/`ViewModel` nuevos, la entrada en `GROUPS`, y la navegación. La navegación es hoy un `if/else if` dentro de `UsipipoRoot.kt`; el candidato natural es un mapa declarativo `SettingsRoute -> composable` en un archivo propio, sin cambiar el modelo de estado.
- `AboutScreen` es la excepción: no tiene `Route` ni `ViewModel` porque no tiene estado propio.
- `SettingsViewModel.summary(route)` es un `when` exhaustivo sobre el enum: si falta una variante, no compila. Esa es la garantía que el resto del flujo no tiene.
