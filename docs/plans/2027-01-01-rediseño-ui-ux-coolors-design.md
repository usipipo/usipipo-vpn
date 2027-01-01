# Rediseño UI/UX global — Paleta Coolors (023047 · ffb703 · 219ebc · 8ecae6 · fb8500)

**Fecha:** 2027-01-01 · **Estado:** diseño en revisión · **Alcance:** todas las pantallas + sistema de tokens

## Qué es

El rediseño de UI/UX de uSipipo VPN tras la eliminación de las paletas seleccionables (ver `docs/adr/0001` — hoy supersedido) y la aprobación del diseño en sesión. Sustituye el look «Azul Noche» fijo por una nueva identidad basada en la paleta Coolors aprobada por el usuario:

| Color | Hex | Rol |
|---|---|---|
| Azul noche | `023047` | Marca / fondos oscuros / texto de marca en claro |
| Ámbar | `ffb703` | **Único acento** (botón primario, activo, énfasis) |
| Azul azure | `219ebc` | Soporte (bordes, superficies sutiles, degradados) |
| Azul claro | `8ecae6` | Soporte (tintes de superficie, bordes suave) |
| Naranja | `fb8500` | Estado advertencia (nunca como marca ni acento) |

**Reglas de UI/UX (acordadas):**
1. Todos los espacios en múltiplos de 8.
2. Esquinas anidadas: radio interior = radio exterior − espacio entre los dos.
3. Íconos de una sola familia y un mismo grosor. Sin emojis (banderas, globo).
4. Un solo protagonista por pantalla: la acción/dato más importante.
5. Un solo color de acento; el resto neutro; otros colores solo para estados (error/éxito/advertencia).

## Modo claro/oscuro

- **Claro:** fondo off-white, texto navy, acento ámbar, superficies blancas con bordes azul azure suave.
- **Oscuro:** fondo navy `023047`, superficies azul noche más claras (`0E3A56`/`0B2E42`), acento ámbar, texto azul claro/blástico.
- Se mantiene el toggle sistema/claro/oscuro (`AppearanceState`).
- Estados conocidos se mantienen semánticamente: éxito verde, advertencia naranja/ámbar, error rojo Material base, ping good/warn/bad.

## Tokens

`FixedTokens` (en `ui/theme/Theme.kt`) se rellena con los nuevos valores, mismas 29 posiciones:
- Material: `primary=acento ámbar`, `onPrimary=navy`, `primaryContainer=tinte ámbar`, `background`, `surface`, `surfaceVariant`, `outline` (borde azul azure suave), `secondary` (neutro), `error` (rojo semántico).
- Estados: `statusIdle`, `statusConnected`, `statusError` (éxito verde/ámbar/error rojo — semántica, no marca).
- Ping: `pingGood` (verde), `pingWarn` (ámbar/naranja), `pingBad` (error rojo), `pingUnknown` (neutro).
- Barra inferior: contenedor (neutro/navy claro), activo (acento ámbar), inactivo (neutro), etiquetas.
- Degradados de atmósfera: `calm`/`drifting`/`flowing`/`alert` con nuevos tintas navy/azure (claro/oscuro).

La ley de anidamiento: radio exterior 24 (cards/containers), radio interior = 24 − 16 = 8 con espacio de 16 (padding de 16 dentro de la card). Botones y containeres 24. Chips/pills 999 o 12. Íconos y tiles 16. Espacios 8/16/24/32 (múltiplos de 8).

## Íconos

- Mantener la familia `ic_*` drawable (ya un solo grosor) — no re-dibujar toda la galería.
- **Eliminar** `UiSymbols.kt` (`GLOBE_EMOJI`, `flagEmoji`) y su test.
- `CountryPingRow.kt` y `HomeScreen.kt`: reemplazar globo y bandera por vectores (`ic_server`/`ic_globe`) o texto ISO de 2 letras (`US`, `DE`…) sin emoji.
- `WidgetStateMapper.kt`: mismas 2 banderas → texto ISO.

## Pantallas y protagonista

| Pantalla | Protagonista |
|---|---|
| Inicio (`HomeScreen`) | Botón de conexión + estado (mapa como apoyo) |
| Configuraciones raíz (`SettingsScreen`) | La lista/back; fila activa con acento |
| Detalles (`DetailsScreen`) | Throughput / tráfico total |
| Importar (`ImportScreen`) | La acción de importar (QR/archivo) |
| Diagnóstico (`DiagnosticsScreen`) | El informe/diagnóstico |
| Apariencia (`AppearanceScreen`) | El selector de tema (y animaciones/color dinámico como secundarios) |
| Splash (`SplashScreen`) | Identidad (`AppLogo`) |
| Ajustes de perfil (adblock/backup/bubble/widget/homescreen/notifications/routes/security/storage/updates/about/diagnostics) | Su toggle/dato principal |

Barra inferior: 4 destinos máx., acento ámbar en el activo (`UsipipoBottomBar`).

## Componentes compartidos

- `UsipipoCard`: radio 24, padding 16, borde azul azure suave (oscuro) / azul claro (claro).
- `StatTile`, `IconTile`, `ConnectButton`, `UsipipoSwitch`, `AppHeader`, `AppLogo`, `IconGallery`: íconos y márgenes por la ley de múltiplos de 8.
- `SettingsRow`: radio 16, padding 16, divisores 1dp neutro.

## Fases de implementación

1. **Tokens/paleta** — `Theme.kt` + tokens fijos + `PaletteContrastTest` para nuevos valores.
2. **Íconos** — emoji → vectores (`UiSymbols.kt` borrado; `CountryPingRow`, `HomeScreen`, `WidgetStateMapper` + tests).
3. **Componentes compartidos** — múltiplos de 8, ley de esquinas, acento ámbar.
4. **Pantallas** — barrido pantalla a pantalla (protagonista + spacing/corners).
5. **Verificación** — CI (`./gradlew testDebugUnitTest` + `assembleDebug`).

## Verificación

- Tests existentes de tokens/`FixedTokens` seguirán verdes; añadir tests para los nuevos valores (donde ya existía cobertura n/a → nuevo test de contraste si procede).
- Verificación visual: previews (`@Preview`) sobre pantallas clave + `IconGallery`. Esta máquina no compila — **CI** decide.
- Reglas de accesibilidad: contraste 4.5:1 texto/fondo; targets táctiles ≥ 44dp; `contentDescription` para iconos; `reduced motion` respetado (`Motion.kt`).

## Decisiones y riesgos

- **ADR 0001** (motor de paletas) queda **supersedido** por este rediseño. En fase de implementación: añadir ADR nuevo que registre "identidad fija + tokens" y marcar 0001 como supersedido.
- Los **README/docs históricos** (`docs/plans/2026-12-06-apariencia-moderna*.md`) mencionan paletas y no se tocan (son historial).
- **Riesgo:** el barrido pantalla a pantalla es el trabajo más grande; se hace por fases y con CI como único verificador. Si una pantalla falla en CI, se compensa en su fase (no se deja en verde a medias).
