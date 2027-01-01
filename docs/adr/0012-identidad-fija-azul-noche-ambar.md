# Identidad fija de color: «Azul Noche + Ámbar», sin paletas seleccionables

La identidad de la app es una paleta fija: marca azul noche `023047`, único acento ámbar `ffb703`, azul azure `219ebc` y azul claro `8ecae6` como soporte, y naranja `fb8500` solo para estados de advertencia. No hay `PaletteVariant` ni selección de paleta en la app: los tokens viven en `FixedTokens`/`fixedTokens(isDark)` y en `AtmospherePalette` (constantes ARGB), con contraste garantizado a mano y verificado por `PaletteContrastTest` y `AtmosphereTest`.

**Supersede** a [0001](0001-motor-de-paletas-por-tokens-explicitos.md) (motor de paletas por tokens explícitos). 0001 queda como historial: su motor (29 tokens ARGB por modo, contraste a mano, tests que lo verifican) sigue vigente; lo que cambia es que ahora hay una sola paleta, no ocho.

## Considered Options

- **Mantener las ocho paletas seleccionables** — descartado: el usuario pidió eliminar todas las paletas y fijar la nueva identidad.
- **Derivar la paleta de un color semilla** — descartado: el contraste no es garantizable a mano (el precedente: Aqua tuvo que bajar su primario a mano).

## Consequences

- La pantalla de Apariencia pierde la sección de paletas; conserva tema, animaciones y color dinámico.
- Los tests de contraste corren sobre `FixedTokens` y `AtmospherePalette` (`PaletteContrastTest`, `AtmosphereTest`): son los encargados de que los nuevos valores sigan siendo legales.
- Los componentes usan tokens (`MaterialTheme.colorScheme`), nunca literales: 0009 sigue vigente.
- Los logos y superficies de marca usan `023047` directamente (`AppLogo`) porque es la marca, no un token.
