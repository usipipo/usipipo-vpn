# Los colores salen de tokens, no de literales

Un componente nunca escribe un color: toma su color de `MaterialTheme.colorScheme`, de un `CompositionLocal` (`LocalStatusColors`, `LocalPingColors`, `LocalAtmosphere`, `LocalBottomBarColors`) o de `PaletteVariant.tokens(isDark)`. Los únicos literales hex del código de la app están en las tablas de paleta (104 en `PaletteVariant.kt`) y el azul de marca del logo (`AppLogo.kt`).

## Consequences

- Cambiar una paleta no requiere tocar las pantallas: los tokens fluyen por el tema y los `CompositionLocal`.
- Los tokens que no pertenecen a Material 3 (estado del túnel, colores de ping, degradado de atmósfera, barra inferior) viajan como `CompositionLocal` propio, con su valor por tema claro y oscuro.
- `PaletteTokens` tiene 29 tokens; `Theme.colorScheme(tokens, darkTheme)` sobrescribe sobre un esquema base de Material, así que los tokens que la paleta no define (por ejemplo `onSurfaceVariant`) se heredan de ese esquema base.
- Un componente nuevo que necesite un color fuera del sistema debe pedir un token, no escribir un hex. La excepción aceptada a conciencia es el azul de marca del logo, que no cambia con la paleta.
