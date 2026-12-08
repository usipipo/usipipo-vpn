# Diseño — Apariencia moderna: paletas, formato y animaciones

- **Fecha:** 2026-12-06
- **Rama:** `feat/apariencias-modernas` (desde `origin/main` @ `c718239`)
- **Estado:** aprobado por el humano (4 secciones), pendiente de plan de implementación
- **Referencia de formato:** `docs/design/apariencia.jpg` (filas con 5 swatches + nombre + descripción)

## Contexto y objetivo

La sección Apariencia de uSipipo VPN gestiona hoy 4 paletas (`AzulNoche`, `VerdeBosque`,
`Ambar`, `Aqua`) definidas como tablas explícitas de tokens en `PaletteVariant`. El objetivo
es: (1) añadir 4 paletas nuevas tomadas de las imágenes de referencia subidas a
`docs/design/`, (2) actualizar la lista de paletas al formato de `apariencia.jpg`
(5 swatches + nombre + descripción), (3) añadir animaciones de iconos nativas, y
(4) un pulido visual acotado (tarjetas y degradado de atmósfera).

Enfoque elegido: **A — extender el motor existente** (una entrada de enum + dos tablas de
tokens por paleta, patrón ya usado en el repo). Descartados: paletas como datos en runtime
(nueva abstracción que nadie pidió) y tokens derivados de color semilla (contraste no
garantizable; precedente real: Aqua tuvo que bajar `#3483E0`→`#0A6B90` a mano).

## Alcance

**Dentro:** 4 paletas nuevas; formato nuevo de la lista de paletas; descripciones para las
8 paletas; `MotionTokens` + 4 animaciones de icono pausables; esquinas de tarjeta 24dp;
degradado de atmósfera de 3 paradas; tests (rojo primero) y verificación en CI.

**Fuera:** `values-en` (no existe en el repo); migrar a tokens los valores de animación
ya inline (200/300/600/1200 ms existentes) — YAGNI, solo código nuevo usa `MotionTokens`;
arreglar el contraste preexistente del icono claro sobre relleno `statusIdle` en
`VerdeBosque`/`Ambar` claros (fallo anterior a este diseño, se documenta, no se toca);
rediseño de layouts, navegación, tipografía o cabecera.

Nota de plataforma: `/animejs` es una librería web (JavaScript) y no corre en Android
nativo. Las animaciones se implementan con `AnimatedVectorDrawable`/API de animación de
Compose (`animate*AsState`, `Crossfade`, `AnimatedContent`), respetando `reduce-motion`
(`LocalReduceMotion`, `rememberReduceMotion`) que ya existe en `ui/theme/Motion.kt`.

## §1 — Paletas: motor y tokens

### Tablas compartidas (no cambian)

- **Claro:** `secondary = 4A6283`, `error = F4A3A3`, ping `1B7F4B / 8A5A00 / B3261E / 4A6283`,
  atmósfera `alert = FDF6F7 → F7DCE2`.
- **Oscuro:** `secondary = 2DD4BF`, `error = F4A3A3`, ping `5BD98A / F5C451 / F87171 / B7C9E2`,
  atmósfera `alert = 231620 → 32202B`.
- Tinta base (del esquema, no de la paleta): claro `0B2545`, oscuro `E6F0FF`.

### Paletas nuevas (29 tokens por modo)

**Verde Salvia** (`verde_salvia`) — "Verde Salvia" — *Verdes apagados, de la hoja de salvia al musgo.*

| Token | Claro | Oscuro |
|---|---|---|
| primary | `88976C` | `CFE1B9` |
| onPrimary | `0F1A0A` | `04122B` |
| primaryContainer | `CFE1B9` | `2A3A24` |
| background | `F4F7EC` | `0A1A12` |
| surface | `FFFFFF` | `122019` |
| surfaceVariant | `E7F5DC` | `1C2E22` |
| outline | `CFE1B9` | `2E4635` |
| statusIdle / statusConnected | `CFE1B9` / `98A77C` | `D9E4C4` / `B6C99B` |
| bottomBarContainer | `EEF3E3` | `07120C` |
| bottomBarActive / ActiveLabel | `5C6A42` / `34402A` | `CFE1B9` / `E6F0FF` |
| bottomBarInactive / InactiveLabel | `5B6E8C` / `5B6E8C` | `6B87A0` / `6B87A0` |
| calm | `F4F7EC → E7F5DC` | `0A1A12 → 122019` |
| drifting | `F1F6E6 → D2E5B8` | `0B1E14 → 173B2F` |
| flowing | `EAF6E4 → B6C99B` | `0C2318 → 1B4A32` |

**Elegancia** (`elegancia`) — "Elegancia" — *Blanco y negro con oro: sobria y brillante.*

| Token | Claro | Oscuro |
|---|---|---|
| primary | `FCA311` | `FCA311` |
| onPrimary | `14213D` | `000000` |
| primaryContainer | `F5E1B5` | `6B4A00` |
| background | `FFFFFF` | `000000` |
| surface | `FFFFFF` | `0D1526` |
| surfaceVariant | `F5F5F5` | `14213D` |
| outline | `E5E5E5` | `22304F` |
| statusIdle / statusConnected | `E5E5E5` / `FCA311` | `E5E5E5` / `FCA311` |
| bottomBarContainer | `F5F5F5` | `000000` |
| bottomBarActive / ActiveLabel | `14213D` / `14213D` | `FCA311` / `E6F0FF` |
| bottomBarInactive / InactiveLabel | `5B6E8C` / `5B6E8C` | `6B87A0` / `6B87A0` |
| calm | `FFFFFF → F7F7F7` | `000000 → 0D1526` |
| drifting | `FFFFFF → F0F0F0` | `060A12 → 132036` |
| flowing | `FFFDF3 → FBE7BC` | `080A10 → 1F2A45` |

**Neón Nocturno** (`neon_nocturno`) — "Neón Nocturno" — *Lima y naranja vibrantes sobre azul noche.*

| Token | Claro | Oscuro |
|---|---|---|
| primary | `A9F00C` | `95FE0C` |
| onPrimary | `0A2105` | `04122B` |
| primaryContainer | `E4FDD0` | `2A3D0A` |
| background | `FDFEFE` | `050F1B` |
| surface | `FFFFFF` | `141E2A` |
| surfaceVariant | `EFFCE8` | `1B2A3C` |
| outline | `D8F0C8` | `24344C` |
| statusIdle / statusConnected | `D9FBC0` / `7FCE0A` | `C8F5A8` / `95FE0C` |
| bottomBarContainer | `EFFCE8` | `050F1B` |
| bottomBarActive / ActiveLabel | `3F8006` / `12200A` | `95FE0C` / `E6F0FF` |
| bottomBarInactive / InactiveLabel | `4A6283` / `4A6283` | `6B87A0` / `6B87A0` |
| calm | `FDFEFE → EFFCE8` | `050F1B → 0D1A2C` |
| drifting | `F7FEF4 → E4FAD8` | `06141F → 0F2E2A` |
| flowing | `F4FEEF → C8F5A8` | `071A1A → 0F3D2E` |

**Lava Fundida** (`lava_fundida`) — "Lava Fundida" — *Rojo de lava y naranja quemado sobre crema.*

| Token | Claro | Oscuro |
|---|---|---|
| primary | `FFBB7C` | `FFBB7C` |
| onPrimary | `2A0E08` | `1C130E` |
| primaryContainer | `FFE3CF` | `6B3A1A` |
| background | `F0EAD6` | `1C130E` |
| surface | `FFFDF8` | `2A1D15` |
| surfaceVariant | `F3E8D8` | `3A2A20` |
| outline | `E3D3BC` | `4E3A2E` |
| statusIdle / statusConnected | `FFDFC0` / `FF9E6B` | `FFCFA0` / `FF9E6B` |
| bottomBarContainer | `F3E8D8` | `140D09` |
| bottomBarActive / ActiveLabel | `B5332E` / `5A1E16` | `FFBB7C` / `E6F0FF` |
| bottomBarInactive / InactiveLabel | `4A6283` / `4A6283` | `6B87A0` / `6B87A0` |
| calm | `FAF6EA → F0EAD6` | `1C130E → 2A1D15` |
| drifting | `F6F0E0 → F5DCC0` | `221610 → 3A2418` |
| flowing | `FBF3E4 → F5CFA8` | `26180F → 4A2E1A` |

Cambio de patrón respecto a las paletas actuales: **en oscuro cada paleta define su propio
fondo/superficie/atmósfera** (las oscuras actuales comparten tabla). Los comentarios de
`PaletteVariant.kt` que afirman "igual en todas las paletas oscuras" se actualizan para
describir la situación real (compartido solo en ping/secondary/error/alert). El comentario
que cita `docs/design/design_palets_aqua.jpg` se corrige: la imagen se borró en el commit
de limpieza de referencias.

## §2 — Pantalla Apariencia (formato de `apariencia.jpg`)

- `OpcionPaleta` → `FilaPaleta`: fila `selectable` (`Role.RadioButton`, sin cambios de
  accesibilidad) con 5 círculos de 20dp + columna de texto (nombre semibold si seleccionada,
  descripción de una línea) + borde de 2dp `primary` cuando está seleccionada (patrón
  "Opaline" de la captura). Se retira el icono de check **solo** de esta fila.
- Swatches derivados de tokens, sin datos nuevos:
  `[primary, surfaceVariant, background, secondary, outline]` — combinación verificada sin
  colores duplicados en las 8 paletas × 2 modos.
  - Corrección sobre la primera redacción (`[primary, primaryContainer, surfaceVariant,
    background, secondary]`): en Aqua **claro**, `primaryContainer` y `surfaceVariant` son el
    mismo cian (`CCF2FD`) por diseño, así que esa fila habría mostrado dos círculos iguales.
    Se cambia `primaryContainer` por `outline`, que aporta el tono de borde y no repite
    color en ninguna de las 16 combinaciones de paleta y modo. Los tokens de Aqua no cambian.
- Descripciones: 8 claves nuevas `appearance_palette_desc_*` en `values/strings.xml`
  (4 nuevos + las 4 existentes, para uniformar el formato). Sin `values-en` en el repo.
- Los swatches son decorativos (sin `contentDescription`); la etiqueta de la fila basta.

## §3 — Animaciones de iconos (nativo Compose)

- **`MotionTokens`** en `ui/theme/Motion.kt`: `fast = 150`, `normal = 300`, `slow = 500` ms
  y springs de pop; helper `duration(reduce)` → 0 cuando hay reduce-motion. Los valores
  inline existentes no se migran (fuera de alcance).
- **Power/connect:** pop de escala con spring al pasar a Conectado (hoy solo hay
  crossfade), gateado por `reduceMotion`.
- **Nav:** morph contorno→relleno (`Crossfade` + `scaleIn/Out` 150 ms) en
  `UsipipoBottomBar`; los pares `ic_nav_*` / `ic_nav_*_filled` ya existen.
- **Shield-check:** entrada con spring sutil en el `AnimatedContent` actual (sustituye el
  tween de 200 ms).
- **Ping badge:** `animateColorAsState` por latencia (hoy cambia de golpe).
- **Pausa en background:** `LifecycleEventObserver` (ON_PAUSE/ON_RESUME) para las tres
  animaciones infinitas (halo, aro, ondas) de `ConnectButton`; ~10 líneas.
- Todos los caminos respetan `LocalReduceMotion` / `rememberReduceMotion`; con
  reduce-motion no se crea ninguna transición infinita (patrón ya usado en `Halo`).

## §4 — Pulido visual global (acotado)

- `UsipipoCard`: esquinas 20 → 24 dp (lenguaje de los mockups); borde tonal se mantiene.
- Degradado de atmósfera en `GradientLayer`: 3 paradas (top, mid = `lerp(top, bottom, 0.55f)`,
  bottom) para más profundidad; sin tokens de dato nuevos.
- Nada más: sin cambios de layout, navegación, tipografía ni cabecera.

## Accesibilidad y contraste

Verificado por script con la fórmula de luminancia de `PaletteContrastTest` (mismos
umbrales: texto 4.5:1, iconos 3:1) para las 4 paletas nuevas × 2 modos:

- `onPrimary` vs `primary` ≥ 4.5 ✓; `onPrimary` vs `statusIdle/statusConnected/statusError` ≥ 3.0 ✓
  (el relleno del botón de conexión es el token de estado y su icono lleva `onPrimary`).
- `bottomBarActive` y `bottomBarActiveLabel` vs `bottomBarContainer` ≥ 4.5 ✓;
  `bottomBarInactive` ≥ 3.0 ✓; `bottomBarInactiveLabel` ≥ 4.5 ✓.
- Oscuro: `primary` vs `background` ≥ 4.5 ✓; tinta `E6F0FF` vs `surface` ≥ 4.5 ✓.
- Claro: tinta `0B2545` vs `background` ≥ 4.5 ✓.
- **Limitación conocida (app-wide, no introducida aquí):** usado como texto sobre fondo
  claro, `primary` de las paletas claras nuevas queda en 1.4–2.9:1 — el mismo patrón que
  ya tiene `AzulNoche` claro hoy (`A8CCFF` sobre `F3F8FF` ≈ 1.75:1). Se documenta; su
  corrección global es otro trabajo.
- Barra inferior: el icono/etiqueta activos usan `onPrimaryContainer` sobre
  `primaryContainer` (decisión previa documentada en `UsipipoBottomBar`); los tokens
  `bottomBarActive/ActiveLabel` se mantienen definidos por uniformidad de tabla. El
  comentario que dice "las seis paletas" se actualiza al conteo real.

## Tests (rojo primero; la CI es el verificador)

1. `PaletteVariantTest`: añadir claves y asserts de las 4 paletas
   (`cada variante tiene su clave estable`, `cada paleta usa el color primario del diseno`,
   `el modo oscuro no usa los tokens del modo claro`, y asserts de tokens oscuros nuevos).
   Los tests que iteran `entries` siguen en verde sin cambios.
2. **Nuevo** `PaletteTokensContrastTest` (JVM, reutiliza la fórmula de luminancia):
   pares de §Accesibilidad para las 4 paletas nuevas × 2 modos. Las paletas antiguas
   quedan fuera a propósito: su contraste claro de estado es un fallo preexistente
   documentado, no una regresión de este cambio.
3. `MotionTokensTest` (JVM): constantes documentadas y `duration(reduce) == 0`
   con reduce-motion. Se añade al `MotionTest.kt` que ya existe (misma unidad,
   `ui/theme/Motion.kt`): un archivo de test nuevo no aporta nada.
4. Previews claro/oscuro de `AppearanceScreen` y de la barra con la paleta nueva.

## Archivos a modificar

- `app/src/main/java/com/usipipo/vpn/settings/PaletteVariant.kt` (4 entradas + 8 tablas + comentarios)
- `app/src/main/res/values/strings.xml` (4 nombres + 8 descripciones)
- `app/src/main/java/com/usipipo/vpn/ui/settings/appearance/AppearanceScreen.kt` (`FilaPaleta`)
- `app/src/main/java/com/usipipo/vpn/ui/theme/Motion.kt` (`MotionTokens`)
- `app/src/main/java/com/usipipo/vpn/ui/components/ConnectButton.kt` (pop + pausa)
- `app/src/main/java/com/usipipo/vpn/ui/components/UsipipoBottomBar.kt` (morph nav + comentario)
- `app/src/main/java/com/usipipo/vpn/ui/components/UsipipoCard.kt` (esquinas 24dp)
- `app/src/main/java/com/usipipo/vpn/ui/home/HomeScreen.kt` (degradado de 3 paradas)
- Tests: `app/src/test/java/com/usipipo/vpn/settings/PaletteVariantTest.kt`,
  nuevos `PaletteTokensContrastTest.kt` y `MotionTokensTest.kt`
- Badge de ping: se localiza en implementación (usa `PingColors`); cambio de 1–2 líneas.

## Riesgos

- Regresión visual en pantallas con paleta oscura propia (Lava/Elegancia/Neón/Salvia
  oscuras): se mitiga con previews claro/oscuro y revisión en CI.
- Jank si las animaciones infinitas corren en background: mitigado con la pausa de ciclo
  de vida de §3.
- La lista de paletas pasa de 4 a 8 filas: scroll largo en la pantalla; aceptable (patrón
  de la captura de referencia).

## Verificación

- CI (`android-ci.yml`): `testDebugUnitTest` + `assembleDebug` + `assembleRelease` en verde
  antes de pedir revisión; PR a `main` según `CONTRIBUTING.md`.
- No se ejecuta Gradle en la máquina de escritura (regla de AGENTS.md).
