# Plan de implementación — Apariencia moderna (paletas, formato y animaciones)

> **Para agentes ejecutores:** SUB-SKILL OBLIGATORIA: usa `subagent-driven-development` (recomendado) o `executing-plans` para implementar este plan tarea por tarea. Los pasos usan casillas (`- [ ]`) para el seguimiento.

**Objetivo:** Añadir 4 paletas de color (Verde Salvia, Elegancia, Neón Nocturno, Lava Fundida), reformatear la lista de paletas como filas con muestras, y añadir movimiento a los iconos (botón de conectar, barra inferior, badge de ping) con pulido visual de tarjetas y degradado.

**Arquitectura:** Se extiende el motor de paletas existente (`PaletteVariant` + `PaletteTokens`, tablas explícitas por paleta y modo) con 4 entradas más; no hay abstracción nueva. El movimiento se apoya en un objeto `MotionTokens` (duraciones y resortes) y en un helper `rememberInfiniteProgress` que congela las animaciones infinitas en segundo plano. La lista de paletas pasa a un componente `FilaPaleta` que lee los tokens de la paleta actual para pintar sus 5 muestras.

**Stack:** Kotlin 2.3.21, Jetpack Compose (BOM 2026.08.00), Material 3, JUnit 4 (tests JVM), AGP 9.3.3, minSdk 26, Java 17. Sin dependencias nuevas.

**Spec:** `docs/plans/2026-12-06-apariencia-moderna-design.md` — el plan implementa esa spec; ambos se leen antes de empezar.

## Restricciones globales

- **El verificador es la CI, no la máquina.** Aquí no hay JDK ni Android SDK: `./gradlew` no se ejecuta. Cada tarea termina con push a la rama y el resultado de `android-ci.yml` (`testDebugUnitTest`, `assembleDebug`, `assembleRelease`). Un test que no se puede ejecutar aquí no bloquea: se escribe, se deja documentado el rojo y la CI lo confirma.
- **TDD:** el test se escribe antes del código. El rojo se documenta en el mensaje de commit; el verde lo confirma la CI.
- **No se toca `tunnel/`** ni la lógica de conexión del VPN.
- **Sin dependencias nuevas** ni versiones nuevas: todo con Compose y Lifecycle ya presentes en `gradle/libs.versions.toml`.
- **Commits en español**, conventional commits, un cambio lógico por commit. Cada mensaje termina con `Co-Authored-By: Claude Code <noreply@anthropic.com>`.
- **Sin `values-en`:** no existe en el repo y no se crea (fuera de alcance de la spec).
- **Reduce-motion:** todo el movimiento nuevo pasa por `LocalReduceMotion` / `rememberReduceMotion()`; con movimiento reducido no hay transición infinita ni pop.
- **Imports:** alfabéticos, agrupados por origen (`androidx.*`, `com.usipipo.vpn.*`, terceros), sin imports sin uso.
- **Tipos explícitos** en las firmas públicas.
- **Rama:** `feat/apariencias-modernas`. No se hace push a `main` directamente.

## Review Focus

Cinco entradas que la spec implica y que los tests de cada tarea fijan:

1. **Las 5 muestras de una paleta deben ser distinguibles entre sí** — si dos coinciden, la fila muestra dos círculos del mismo color y la paleta deja de reconocerse. Fijado en Task 2 (`los swatches de cada paleta son distintos`).
2. **Una app ya instalada debe conservar su paleta** al añadir entradas al enum: la clave persistida (`"aqua"`, `"ambar"`, …) no cambia y debe seguir resolviendo la misma variante. Fijado en Task 2 (`las claves guardadas siguen resolviendo la misma paleta`).
3. **Con movimiento reducido ninguna transición debe tener duración** — el usuario que apagó "Animaciones" no debe ver movimiento. Fijado en Task 1 (`con movimiento reducido las duraciones valen cero`).
4. **El icono del botón de conectar se pinta sobre el relleno de estado, no sobre `primary`** — el relleno real es `statusIdle`/`statusConnected`/`statusError`, y el icono lleva `onPrimary`. Fijado en Task 3 (`el icono del boton contrasta con el relleno de estado`).
5. **El texto de la app debe leerse sobre el fondo y la tarjeta de cada paleta nueva en oscuro** — las paletas nuevas traen su propio fondo oscuro; si la tinta se quedara en la de Azul Noche, el texto desaparecería. Fijado en Task 3 (`la tinta se lee sobre el fondo de cada paleta`).

---

### Task 1: Tokens de movimiento

**Archivos:**
- Modificar: `app/src/main/java/com/usipipo/vpn/ui/theme/Motion.kt`
- Test: `app/src/test/java/com/usipipo/vpn/ui/theme/MotionTest.kt` (ya existe; **no** se crea un archivo de test nuevo)

**Interfaces:**
- Produce: `object MotionTokens` en `com.usipipo.vpn.ui.theme` con `const val FAST = 150`, `const val NORMAL = 300`, `const val SLOW = 500`, `const val POP_DAMPING_RATIO = 0.5f`, `const val POP_STIFFNESS = 400f`, y `fun duration(baseMillis: Int, reduceMotion: Boolean): Int`.
- Consume: nada.

> Nota de la spec: la spec nombraba un `MotionTokensTest.kt` nuevo. Se implementa en el `MotionTest.kt` existente: es la misma unidad (`ui/theme/Motion.kt`) y un archivo de test más no aporta nada.

- [ ] **Step 1: Escribir el test que falla**

Añadir a `MotionTest.kt`:

```kotlin
    @Test
    fun `con movimiento reducido las duraciones valen cero`() {
        assertEquals(0, MotionTokens.duration(MotionTokens.NORMAL, reduceMotion = true))
        assertEquals(0, MotionTokens.duration(MotionTokens.FAST, reduceMotion = true))
        assertEquals(MotionTokens.NORMAL, MotionTokens.duration(MotionTokens.NORMAL, reduceMotion = false))
    }

    @Test
    fun `los tiempos del movimiento van de rapido a lento`() {
        assertTrue(MotionTokens.FAST < MotionTokens.NORMAL)
        assertTrue(MotionTokens.NORMAL < MotionTokens.SLOW)
    }
```

Añadir el import `org.junit.Assert.assertEquals` (los de `assertTrue`/`assertFalse` ya están).

- [ ] **Step 2: Verificar que el test falla**

Push de la rama y lectura del job `android-ci.yml`.
Esperado: **rojo** en `testDebugUnitTest` con `Unresolved reference: MotionTokens`. Anota el error exacto en el mensaje de commit.

- [ ] **Step 3: Implementar `MotionTokens` en `ui/theme/Motion.kt`**

Añadir al final del archivo (después de `rememberEffectiveReduceMotion`):

```kotlin
/**
 * Tiempos y resortes del movimiento de la app.
 *
 * Un solo sitio decide cuánto dura cada transición: las duraciones en línea se
 * toleran en el código viejo, pero el código nuevo usa estas constantes.
 */
object MotionTokens {
    /** Transiciones cortas: iconos que cambian de estado. */
    const val FAST = 150

    /** Transiciones normales: colores y Crossfade. */
    const val NORMAL = 300

    /** Transiciones largas: entrances de pantalla. */
    const val SLOW = 500

    /** Rebote del pop: damping bajo = rebote visible, sin ser un muelle. */
    const val POP_DAMPING_RATIO = 0.5f

    /** Rigidez del pop: más alta, más rápido. */
    const val POP_STIFFNESS = 400f

    /** Duración efectiva: cero si el movimiento está reducido. */
    fun duration(baseMillis: Int, reduceMotion: Boolean): Int =
        if (reduceMotion) 0 else baseMillis
}
```

- [ ] **Step 4: Verificar que el test pasa**

Push y CI.
Esperado: `testDebugUnitTest` en **verde**; `assembleDebug` y `assembleRelease` en verde.

- [ ] **Step 5: Commitear**

```bash
git add app/src/main/java/com/usipipo/vpn/ui/theme/Motion.kt app/src/test/java/com/usipipo/vpn/ui/theme/MotionTest.kt
git commit -m "$(cat <<'EOF'
feat(ui): tokens de duracion y resorte del movimiento

Centraliza los tiempos de transicion (rapido, normal, lento) y los
parametros del pop, con una duracion que colapsa a cero cuando el
movimiento esta reducido.

Co-Authored-By: Claude Code <noreply@anthropic.com>
EOF
)"
```

---

### Task 2: Cuatro paletas nuevas

**Archivos:**
- Modificar: `app/src/main/java/com/usipipo/vpn/settings/PaletteVariant.kt`
- Modificar: `app/src/main/java/com/usipipo/vpn/ui/settings/SettingsViewModel.kt` (etiqueta de la paleta: el `when` es exhaustivo y sin esto no compila)
- Test: `app/src/test/java/com/usipipo/vpn/settings/PaletteVariantTest.kt`

**Interfaces:**
- Produce: `PaletteVariant.VerdeSalvia("verde_salvia")`, `PaletteVariant.Elegancia("elegancia")`, `PaletteVariant.NeonNocturno("neon_nocturno")`, `PaletteVariant.LavaFundida("lava_fundida")`; `PaletteVariant.tokens(isDark: Boolean): PaletteTokens` devuelve las 8 tablas.
- Consume: nada (no toca `AppSettings`: la paleta se persiste por `key`, que no cambia).

- [ ] **Step 1: Escribir los tests que fallan**

En `PaletteVariantTest.kt`:

1. `cada variante tiene su clave estable` — añadir 4 asserts:

```kotlin
        assertEquals("verde_salvia", PaletteVariant.VerdeSalvia.key)
        assertEquals("elegancia", PaletteVariant.Elegancia.key)
        assertEquals("neon_nocturno", PaletteVariant.NeonNocturno.key)
        assertEquals("lava_fundida", PaletteVariant.LavaFundida.key)
```

2. `cada paleta usa el color primario del diseno` — añadir 8 asserts:

```kotlin
        assertEquals(0xFF88976C.toInt(), PaletteVariant.VerdeSalvia.tokens(isDark = false).primary)
        assertEquals(0xFFCFE1B9.toInt(), PaletteVariant.VerdeSalvia.tokens(isDark = true).primary)
        assertEquals(0xFFFCA311.toInt(), PaletteVariant.Elegancia.tokens(isDark = false).primary)
        assertEquals(0xFFFCA311.toInt(), PaletteVariant.Elegancia.tokens(isDark = true).primary)
        assertEquals(0xFFA9F00C.toInt(), PaletteVariant.NeonNocturno.tokens(isDark = false).primary)
        assertEquals(0xFF95FE0C.toInt(), PaletteVariant.NeonNocturno.tokens(isDark = true).primary)
        assertEquals(0xFFFFBB7C.toInt(), PaletteVariant.LavaFundida.tokens(isDark = false).primary)
        assertEquals(0xFFFFBB7C.toInt(), PaletteVariant.LavaFundida.tokens(isDark = true).primary)
```

3. `el modo oscuro no usa los tokens del modo claro` — reemplazar la lista fija por iteración, para que las paletas futuras queden cubiertas solas:

```kotlin
    @Test
    fun `el modo oscuro no usa los tokens del modo claro`() {
        PaletteVariant.entries.forEach { paleta ->
            assertNotEquals(paleta.tokens(isDark = false), paleta.tokens(isDark = true))
        }
    }
```

4. `los tokens oscuros de cada paleta son los del diseno` — añadir al final del test:

```kotlin
        val salvia = PaletteVariant.VerdeSalvia.tokens(isDark = true)
        assertEquals(0xFFCFE1B9.toInt(), salvia.primary)
        assertEquals(0xFF2A3A24.toInt(), salvia.primaryContainer)
        assertEquals(0xFFB6C99B.toInt(), salvia.statusConnected)
        assertEquals(0xFF07120C.toInt(), salvia.bottomBarContainer)

        val elegancia = PaletteVariant.Elegancia.tokens(isDark = true)
        assertEquals(0xFFFCA311.toInt(), elegancia.primary)
        assertEquals(0xFF6B4A00.toInt(), elegancia.primaryContainer)
        assertEquals(0xFF000000.toInt(), elegancia.background)
        assertEquals(0xFF000000.toInt(), elegancia.bottomBarContainer)

        val neon = PaletteVariant.NeonNocturno.tokens(isDark = true)
        assertEquals(0xFF95FE0C.toInt(), neon.primary)
        assertEquals(0xFF2A3D0A.toInt(), neon.primaryContainer)
        assertEquals(0xFF050F1B.toInt(), neon.background)
        assertEquals(0xFF050F1B.toInt(), neon.bottomBarContainer)

        val lava = PaletteVariant.LavaFundida.tokens(isDark = true)
        assertEquals(0xFFFFBB7C.toInt(), lava.primary)
        assertEquals(0xFF6B3A1A.toInt(), lava.primaryContainer)
        assertEquals(0xFF1C130E.toInt(), lava.background)
        assertEquals(0xFF140D09.toInt(), lava.bottomBarContainer)
```

5. **Tests nuevos** (Review Focus 1 y 2) — añadir al final de la clase:

```kotlin
    @Test
    fun `los swatches de cada paleta son distintos`() {
        // Las cinco muestras de la fila de paleta tienen que distinguirse: si dos
        // coinciden, la fila muestra dos circulos del mismo color.
        // (En Aqua claro, primaryContainer y surfaceVariant son el mismo cian por
        // diseño: por eso la fila usa outline en lugar de primaryContainer.)
        PaletteVariant.entries.forEach { paleta ->
            listOf(false, true).forEach { oscuro ->
                val tokens = paleta.tokens(isDark = oscuro)
                val swatches = listOf(
                    tokens.primary,
                    tokens.surfaceVariant,
                    tokens.background,
                    tokens.secondary,
                    tokens.outline,
                )
                assertEquals(
                    "$paleta en oscuro=$oscuro tiene swatches repetidos",
                    swatches.size,
                    swatches.toSet().size,
                )
            }
        }
    }

    @Test
    fun `las claves guardadas siguen resolviendo la misma paleta`() {
        // Una app ya instalada tiene su paleta guardada por clave: al anadir
        // variantes al enum, las claves viejas no pueden cambiar de significado.
        assertEquals(PaletteVariant.AzulNoche, PaletteVariant.fromKey("azul_noche"))
        assertEquals(PaletteVariant.VerdeBosque, PaletteVariant.fromKey("verde_bosque"))
        assertEquals(PaletteVariant.Ambar, PaletteVariant.fromKey("ambar"))
        assertEquals(PaletteVariant.Aqua, PaletteVariant.fromKey("aqua"))
    }
```

- [ ] **Step 2: Verificar que los tests fallan**

Push y CI.
Esperado: **rojo** — `Unresolved reference: VerdeSalvia` (y las 3 variantes nuevas). Anota el error en el commit.

- [ ] **Step 3: Añadir las entradas al enum**

En `PaletteVariant.kt`, el enum queda:

```kotlin
enum class PaletteVariant(val key: String) {
    AzulNoche("azul_noche"),
    VerdeBosque("verde_bosque"),
    Ambar("ambar"),
    Aqua("aqua"),
    VerdeSalvia("verde_salvia"),
    Elegancia("elegancia"),
    NeonNocturno("neon_nocturno"),
    LavaFundida("lava_fundida"),
    ;
```

Añade también las 4 ramas nuevas en `PaletteVariant.label()`
(`app/src/main/java/com/usipipo/vpn/ui/settings/SettingsViewModel.kt:72`): ese `when`
es exhaustivo sobre el enum, así que sin esta pieza el proyecto no compila.

```kotlin
    /** Etiqueta en español de cada paleta. */
    private fun PaletteVariant.label(): String = when (this) {
        PaletteVariant.AzulNoche -> "Azul Noche"
        PaletteVariant.VerdeBosque -> "Verde Bosque"
        PaletteVariant.Ambar -> "Ámbar"
        PaletteVariant.Aqua -> "Aqua"
        PaletteVariant.VerdeSalvia -> "Verde Salvia"
        PaletteVariant.Elegancia -> "Elegancia"
        PaletteVariant.NeonNocturno -> "Neón Nocturno"
        PaletteVariant.LavaFundida -> "Lava Fundida"
    }
```

Las 4 etiquetas viejas suben de capitalización para coincidir con los `strings.xml`
de la pantalla de Apariencia (Task 4): el mismo nombre de la paleta en los dos sitios.


- [ ] **Step 4: Añadir las 8 tablas de tokens**

En `PaletteVariant.kt`, después de `AquaDark`, añade 8 `private val` (`VerdeSalviaLight`, `VerdeSalviaDark`, `EleganciaLight`, `EleganciaDark`, `NeonNocturnoLight`, `NeonNocturnoDark`, `LavaFundidaLight`, `LavaFundidaDark`) con los valores exactos de las tablas de la spec (§1). Copia el formato compacto de las tablas existentes (varios tokens por línea).

Valores (spec §1), todos como `0xFFxxxxxx.toInt()`:

`VerdeSalviaLight`: primary `88976C`, onPrimary `0F1A0A`, primaryContainer `CFE1B9`, background `F4F7EC`, surface `FFFFFF`, surfaceVariant `E7F5DC`, outline `CFE1B9`, secondary `4A6283`, error `F4A3A3`, statusIdle `CFE1B9`, statusConnected `98A77C`, statusError `F4A3A3`, pingGood `1B7F4B`, pingWarn `8A5A00`, pingBad `B3261E`, pingUnknown `4A6283`, bottomBarContainer `EEF3E3`, bottomBarActive `5C6A42`, bottomBarInactive `5B6E8C`, bottomBarActiveLabel `34402A`, bottomBarInactiveLabel `5B6E8C`, calmTop `F4F7EC`, calmBottom `E7F5DC`, driftingTop `F1F6E6`, driftingBottom `D2E5B8`, flowingTop `EAF6E4`, flowingBottom `B6C99B`, alertTop `FDF6F7`, alertBottom `F7DCE2`.

`VerdeSalviaDark`: primary `CFE1B9`, onPrimary `04122B`, primaryContainer `2A3A24`, background `0A1A12`, surface `122019`, surfaceVariant `1C2E22`, outline `2E4635`, secondary `2DD4BF`, error `F4A3A3`, statusIdle `D9E4C4`, statusConnected `B6C99B`, statusError `F4A3A3`, pingGood `5BD98A`, pingWarn `F5C451`, pingBad `F87171`, pingUnknown `B7C9E2`, bottomBarContainer `07120C`, bottomBarActive `CFE1B9`, bottomBarInactive `6B87A0`, bottomBarActiveLabel `E6F0FF`, bottomBarInactiveLabel `6B87A0`, calmTop `0A1A12`, calmBottom `122019`, driftingTop `0B1E14`, driftingBottom `173B2F`, flowingTop `0C2318`, flowingBottom `1B4A32`, alertTop `231620`, alertBottom `32202B`.

`EleganciaLight`: primary `FCA311`, onPrimary `14213D`, primaryContainer `F5E1B5`, background `FFFFFF`, surface `FFFFFF`, surfaceVariant `F5F5F5`, outline `E5E5E5`, secondary `4A6283`, error `F4A3A3`, statusIdle `E5E5E5`, statusConnected `FCA311`, statusError `F4A3A3`, pingGood `1B7F4B`, pingWarn `8A5A00`, pingBad `B3261E`, pingUnknown `4A6283`, bottomBarContainer `F5F5F5`, bottomBarActive `14213D`, bottomBarInactive `5B6E8C`, bottomBarActiveLabel `14213D`, bottomBarInactiveLabel `5B6E8C`, calmTop `FFFFFF`, calmBottom `F7F7F7`, driftingTop `FFFFFF`, driftingBottom `F0F0F0`, flowingTop `FFFDF3`, flowingBottom `FBE7BC`, alertTop `FDF6F7`, alertBottom `F7DCE2`.

`EleganciaDark`: primary `FCA311`, onPrimary `000000`, primaryContainer `6B4A00`, background `000000`, surface `0D1526`, surfaceVariant `14213D`, outline `22304F`, secondary `2DD4BF`, error `F4A3A3`, statusIdle `E5E5E5`, statusConnected `FCA311`, statusError `F4A3A3`, pingGood `5BD98A`, pingWarn `F5C451`, pingBad `F87171`, pingUnknown `B7C9E2`, bottomBarContainer `000000`, bottomBarActive `FCA311`, bottomBarInactive `6B87A0`, bottomBarActiveLabel `E6F0FF`, bottomBarInactiveLabel `6B87A0`, calmTop `000000`, calmBottom `0D1526`, driftingTop `060A12`, driftingBottom `132036`, flowingTop `080A10`, flowingBottom `1F2A45`, alertTop `231620`, alertBottom `32202B`.

`NeonNocturnoLight`: primary `A9F00C`, onPrimary `0A2105`, primaryContainer `E4FDD0`, background `FDFEFE`, surface `FFFFFF`, surfaceVariant `EFFCE8`, outline `D8F0C8`, secondary `4A6283`, error `F4A3A3`, statusIdle `D9FBC0`, statusConnected `7FCE0A`, statusError `F4A3A3`, pingGood `1B7F4B`, pingWarn `8A5A00`, pingBad `B3261E`, pingUnknown `4A6283`, bottomBarContainer `EFFCE8`, bottomBarActive `3F8006`, bottomBarInactive `4A6283`, bottomBarActiveLabel `12200A`, bottomBarInactiveLabel `4A6283`, calmTop `FDFEFE`, calmBottom `EFFCE8`, driftingTop `F7FEF4`, driftingBottom `E4FAD8`, flowingTop `F4FEEF`, flowingBottom `C8F5A8`, alertTop `FDF6F7`, alertBottom `F7DCE2`.

`NeonNocturnoDark`: primary `95FE0C`, onPrimary `04122B`, primaryContainer `2A3D0A`, background `050F1B`, surface `141E2A`, surfaceVariant `1B2A3C`, outline `24344C`, secondary `2DD4BF`, error `F4A3A3`, statusIdle `C8F5A8`, statusConnected `95FE0C`, statusError `F4A3A3`, pingGood `5BD98A`, pingWarn `F5C451`, pingBad `F87171`, pingUnknown `B7C9E2`, bottomBarContainer `050F1B`, bottomBarActive `95FE0C`, bottomBarInactive `6B87A0`, bottomBarActiveLabel `E6F0FF`, bottomBarInactiveLabel `6B87A0`, calmTop `050F1B`, calmBottom `0D1A2C`, driftingTop `06141F`, driftingBottom `0F2E2A`, flowingTop `071A1A`, flowingBottom `0F3D2E`, alertTop `231620`, alertBottom `32202B`.

`LavaFundidaLight`: primary `FFBB7C`, onPrimary `2A0E08`, primaryContainer `FFE3CF`, background `F0EAD6`, surface `FFFDF8`, surfaceVariant `F3E8D8`, outline `E3D3BC`, secondary `4A6283`, error `F4A3A3`, statusIdle `FFDFC0`, statusConnected `FF9E6B`, statusError `F4A3A3`, pingGood `1B7F4B`, pingWarn `8A5A00`, pingBad `B3261E`, pingUnknown `4A6283`, bottomBarContainer `F3E8D8`, bottomBarActive `B5332E`, bottomBarInactive `4A6283`, bottomBarActiveLabel `5A1E16`, bottomBarInactiveLabel `4A6283`, calmTop `FAF6EA`, calmBottom `F0EAD6`, driftingTop `F6F0E0`, driftingBottom `F5DCC0`, flowingTop `FBF3E4`, flowingBottom `F5CFA8`, alertTop `FDF6F7`, alertBottom `F7DCE2`.

`LavaFundidaDark`: primary `FFBB7C`, onPrimary `1C130E`, primaryContainer `6B3A1A`, background `1C130E`, surface `2A1D15`, surfaceVariant `3A2A20`, outline `4E3A2E`, secondary `2DD4BF`, error `F4A3A3`, statusIdle `FFCFA0`, statusConnected `FF9E6B`, statusError `F4A3A3`, pingGood `5BD98A`, pingWarn `F5C451`, pingBad `F87171`, pingUnknown `B7C9E2`, bottomBarContainer `140D09`, bottomBarActive `FFBB7C`, bottomBarInactive `6B87A0`, bottomBarActiveLabel `E6F0FF`, bottomBarInactiveLabel `6B87A0`, calmTop `1C130E`, calmBottom `2A1D15`, driftingTop `221610`, driftingBottom `3A2418`, flowingTop `26180F`, flowingBottom `4A2E1A`, alertTop `231620`, alertBottom `32202B`.

Añade en cada tabla el comentario del ping compartido, igual que las existentes (`// El ping es el mismo en todas las paletas claras (tabla del diseño).` y su variante oscura).

- [ ] **Step 5: Enlazar las tablas en `tokens()`**

```kotlin
fun PaletteVariant.tokens(isDark: Boolean): PaletteTokens = when (this) {
    PaletteVariant.AzulNoche -> if (isDark) AzulNocheDark else AzulNocheLight
    PaletteVariant.VerdeBosque -> if (isDark) VerdeBosqueDark else VerdeBosqueLight
    PaletteVariant.Ambar -> if (isDark) AmbarDark else AmbarLight
    PaletteVariant.Aqua -> if (isDark) AquaDark else AquaLight
    PaletteVariant.VerdeSalvia -> if (isDark) VerdeSalviaDark else VerdeSalviaLight
    PaletteVariant.Elegancia -> if (isDark) EleganciaDark else EleganciaLight
    PaletteVariant.NeonNocturno -> if (isDark) NeonNocturnoDark else NeonNocturnoLight
    PaletteVariant.LavaFundida -> if (isDark) LavaFundidaDark else LavaFundidaLight
}
```

- [ ] **Step 6: Corregir los comentarios que ya no son ciertos**

- El comentario de `Aqua` que cita `docs/design/design_palets_aqua.jpg` → se reemplaza por uno que describa la paleta sin referenciar una imagen borrada:
  `// Aqua: azules agua del mockup. El acento claro (#3483E0 del mockup) baja a #0A6B90 para mantener contraste sobre el fondo cian.`
- `// La atmósfera oscura es la misma en las tres paletas (tabla del diseño).` (en `VerdeBosqueDark` y `AmbarDark`) → `// La atmósfera oscura es la compartida de las paletas existentes (tabla del diseño).`
- `// El fondo oscuro es el mismo en las paletas oscuras (tabla del diseño)` (en `AquaDark`) → `// El fondo oscuro es el compartido de las paletas existentes (tabla del diseño).`
- Añade en las 4 paletas nuevas un comentario que explique el cambio de patrón:
  `// Las paletas nuevas traen su propio fondo, superficie y atmósfera en oscuro.`

- [ ] **Step 7: Verificar que los tests pasan**

Push y CI.
Esperado: `testDebugUnitTest` en **verde** (los tests que iteran `entries` cubren las 8 paletas automáticamente).

- [ ] **Step 8: Commitear**

```bash
git add app/src/main/java/com/usipipo/vpn/settings/PaletteVariant.kt app/src/main/java/com/usipipo/vpn/ui/settings/SettingsViewModel.kt app/src/test/java/com/usipipo/vpn/settings/PaletteVariantTest.kt
git commit -m "$(cat <<'EOF'
feat(ui): cuatro paletas de color nuevas (salvia, elegancia, neon y lava)

Cada paleta nueva define sus 29 tokens en modo claro y oscuro, con fondo,
superficie y atmosfera propios en oscuro. Las paletas existentes no cambian;
solo se corrigen los comentarios que describian el modelo antiguo.

Co-Authored-By: Claude Code <noreply@anthropic.com>
EOF
)"
```

---

### Task 3: Contraste de las paletas nuevas

**Archivos:**
- Crear: `app/src/test/java/com/usipipo/vpn/ui/theme/PaletteTokensContrastTest.kt`
- Consume: `PaletteVariant.tokens(isDark: Boolean)` de Task 2.

**Interfaces:**
- Produce: nada (solo tests). El archivo no exporta símbolos públicos.
- Nota: la fórmula de luminancia se copia de `PaletteContrastTest.kt` (misma fórmula, helpers privados). No se toca ese archivo: ya pasa y sus valores vienen de XML (`Long`), no de tokens (`Int`).

- [ ] **Step 1: Escribir el test que falla**

Crear `app/src/test/java/com/usipipo/vpn/ui/theme/PaletteTokensContrastTest.kt`:

```kotlin
package com.usipipo.vpn.ui.theme

import com.usipipo.vpn.settings.PaletteVariant
import com.usipipo.vpn.settings.tokens
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Contraste de las cuatro paletas nuevas: texto 4.5:1, iconos 3:1.
 *
 * Las paletas antiguas quedan fuera: su icono claro sobre el relleno de estado
 * es un fallo preexistente documentado, no una regresion de este cambio.
 */
class PaletteTokensContrastTest {

    /** Las paletas que este cambio introduce. */
    private val paletasNuevas = listOf(
        PaletteVariant.VerdeSalvia,
        PaletteVariant.Elegancia,
        PaletteVariant.NeonNocturno,
        PaletteVariant.LavaFundida,
    )

    /** Tinta de la app: no la define la paleta, la hereda el esquema de color. */
    private val tintaClara = 0xFF0B2545.toInt()
    private val tintaOscura = 0xFFE6F0FF.toInt()

    @Test
    fun `el icono del boton contrasta con el relleno de estado`() {
        // El relleno del boton de conectar es el token de estado y su icono lleva
        // onPrimary: el par que de verdad se ve en pantalla.
        paletasNuevas.forEach { paleta ->
            listOf(false, true).forEach { oscuro ->
                val tokens = paleta.tokens(isDark = oscuro)
                listOf(tokens.statusIdle, tokens.statusConnected, tokens.statusError).forEach { relleno ->
                    assertTrue(
                        "$paleta en oscuro=$oscuro: icono sobre $relleno",
                        contrast(tokens.onPrimary, relleno) >= 3.0,
                    )
                }
            }
        }
    }

    @Test
    fun `on primary contrasta con el color primario`() {
        paletasNuevas.forEach { paleta ->
            listOf(false, true).forEach { oscuro ->
                val tokens = paleta.tokens(isDark = oscuro)
                assertTrue(
                    "$paleta en oscuro=$oscuro",
                    contrast(tokens.onPrimary, tokens.primary) >= 4.5,
                )
            }
        }
    }

    @Test
    fun `la barra inferior mantiene la pestaña activa por encima de 4 punto 5`() {
        paletasNuevas.forEach { paleta ->
            listOf(false, true).forEach { oscuro ->
                val tokens = paleta.tokens(isDark = oscuro)
                assertTrue(
                    "$paleta en oscuro=$oscuro: icono activo",
                    contrast(tokens.bottomBarActive, tokens.bottomBarContainer) >= 4.5,
                )
                assertTrue(
                    "$paleta en oscuro=$oscuro: etiqueta activa",
                    contrast(tokens.bottomBarActiveLabel, tokens.bottomBarContainer) >= 4.5,
                )
            }
        }
    }

    @Test
    fun `la barra inferior mantiene la etiqueta inactiva por encima de 4 punto 5`() {
        paletasNuevas.forEach { paleta ->
            listOf(false, true).forEach { oscuro ->
                val tokens = paleta.tokens(isDark = oscuro)
                assertTrue(
                    "$paleta en oscuro=$oscuro: icono inactivo",
                    contrast(tokens.bottomBarInactive, tokens.bottomBarContainer) >= 3.0,
                )
                assertTrue(
                    "$paleta en oscuro=$oscuro: etiqueta inactiva",
                    contrast(tokens.bottomBarInactiveLabel, tokens.bottomBarContainer) >= 4.5,
                )
            }
        }
    }

    @Test
    fun `la tinta se lee sobre el fondo de cada paleta`() {
        paletasNuevas.forEach { paleta ->
            listOf(false, true).forEach { oscuro ->
                val tokens = paleta.tokens(isDark = oscuro)
                val tinta = if (oscuro) tintaOscura else tintaClara
                assertTrue(
                    "$paleta en oscuro=$oscuro: tinta sobre fondo",
                    contrast(tinta, tokens.background) >= 4.5,
                )
                assertTrue(
                    "$paleta en oscuro=$oscuro: tinta sobre superficie",
                    contrast(tinta, tokens.surface) >= 4.5,
                )
            }
        }
    }

    @Test
    fun `el primario se lee sobre el fondo oscuro de cada paleta`() {
        paletasNuevas.forEach { paleta ->
            val tokens = paleta.tokens(isDark = true)
            assertTrue(
                "$paleta: primario sobre fondo oscuro",
                contrast(tokens.primary, tokens.background) >= 4.5,
            )
        }
    }

    private fun contrast(a: Int, b: Int): Double {
        val la = luminance(a)
        val lb = luminance(b)
        val (hi, lo) = if (la >= lb) la to lb else lb to la
        return (hi + 0.05) / (lo + 0.05)
    }

    private fun luminance(argb: Int): Double {
        fun channel(v: Int): Double {
            val c = v / 255.0
            return if (c <= 0.03928) c / 12.92 else Math.pow((c + 0.055) / 1.055, 2.4)
        }
        val r = channel((argb shr 16) and 0xFF)
        val g = channel((argb shr 8) and 0xFF)
        val b = channel(argb and 0xFF)
        return 0.2126 * r + 0.7152 * g + 0.0722 * b
    }
}
```

- [ ] **Step 2: Verificar que el test falla**

Push y CI.
Esperado: **rojo** en `testDebugUnitTest` con `Unresolved reference: VerdeSalvia` (si Task 2 aún no está en la rama) o con el par de contraste que no llega al umbral.

**Orden:** esta tarea **depende** de Task 2. No la ejecutes antes.

- [ ] **Step 3: Ajustar los tokens si algún par falla**

Si la CI señala un par por debajo del umbral, corrige **solo ese token** en la tabla de la paleta correspondiente de `PaletteVariant.kt` (el valor se documenta en el mensaje de commit con el par y las dos razones de contraste: `<par> = X:1, necesita Y:1`). No cambies umbrales ni relajes las aserciones.

- [ ] **Step 4: Verificar que el test pasa**

Push y CI.
Esperado: `testDebugUnitTest` en **verde**.

- [ ] **Step 5: Commitear**

```bash
git add app/src/test/java/com/usipipo/vpn/ui/theme/PaletteTokensContrastTest.kt app/src/main/java/com/usipipo/vpn/settings/PaletteVariant.kt
git commit -m "$(cat <<'EOF'
test(ui): contraste de las paletas nuevas

Fija con la formula de luminancia ya usada en PaletteContrastTest los
umbrales de texto (4.5) e icono (3) del boton de conectar y de la barra
inferior en las cuatro paletas anadidas.

Co-Authored-By: Claude Code <noreply@anthropic.com>
EOF
)"
```

---

### Task 4: Fila de paleta con muestras y descripciones

**Archivos:**
- Modificar: `app/src/main/res/values/strings.xml`
- Modificar: `app/src/main/java/com/usipipo/vpn/ui/settings/appearance/AppearanceScreen.kt`

**Interfaces:**
- Consume: `PaletteVariant.tokens(isDark: Boolean)` (Task 2), `LocalIsDarkTheme.current` (ya existe en `ui/theme/Theme.kt`).
- Produce: 8 claves `appearance_palette_desc_*` y 4 nombres nuevos en `strings.xml`; componente privado `FilaPaleta` en `AppearanceScreen.kt`.

- [ ] **Step 1: Añadir los strings**

En `app/src/main/res/values/strings.xml`, junto a los strings de apariencia que ya existen (líneas ~99-104):

```xml
    <string name="appearance_palette_azul_noche">Azul Noche</string>
    <string name="appearance_palette_verde_bosque">Verde Bosque</string>
    <string name="appearance_palette_ambar">Ámbar</string>
    <string name="appearance_palette_aqua">Aqua</string>
    <string name="appearance_palette_verde_salvia">Verde Salvia</string>
    <string name="appearance_palette_elegancia">Elegancia</string>
    <string name="appearance_palette_neon_nocturno">Neón Nocturno</string>
    <string name="appearance_palette_lava_fundida">Lava Fundida</string>
    <string name="appearance_palette_desc_azul_noche">Azules profundos de noche con destellos pastel.</string>
    <string name="appearance_palette_desc_verde_bosque">Verdes frescos de bosque con hojas claras.</string>
    <string name="appearance_palette_desc_ambar">Ámbar cálido de tarde con luz dorada.</string>
    <string name="appearance_palette_desc_aqua">Azules de agua clara, frescos y translúcidos.</string>
    <string name="appearance_palette_desc_verde_salvia">Verdes apagados, de la hoja de salvia al musgo.</string>
    <string name="appearance_palette_desc_elegancia">Blanco y negro con oro: sobria y brillante.</string>
    <string name="appearance_palette_desc_neon_nocturno">Lima y naranja vibrantes sobre azul noche.</string>
    <string name="appearance_palette_desc_lava_fundida">Rojo de lava y naranja quemado sobre crema.</string>
```

Los 4 nombres existentes cambian de caja (`Azul noche` → `Azul Noche`) para que las 8 filas usen el mismo criterio; es el único cambio sobre los strings previos.

- [ ] **Step 2: Reemplazar `OpcionPaleta` por `FilaPaleta`**

En `AppearanceScreen.kt`:

1. Sustituye `TarjetaPaleta` por una versión que recorra la lista de paletas:

```kotlin
@Composable
private fun TarjetaPaleta(palette: PaletteVariant, onChange: (PaletteVariant) -> Unit) {
    UsipipoCard(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(vertical = 8.dp)) {
            TituloGrupo(stringResource(R.string.appearance_palette))
            PALETAS.forEach { variante ->
                FilaPaleta(
                    label = stringResource(variante.labelRes()),
                    description = stringResource(variante.descriptionRes()),
                    palette = variante,
                    selected = palette == variante,
                    onClick = { onChange(variante) },
                )
            }
        }
    }
}
```

2. Añade la lista y los resolvers de string al final del archivo (antes de los previews):

```kotlin
/** Las paletas de la pantalla, en el orden en que se muestran. */
private val PALETAS = listOf(
    PaletteVariant.AzulNoche,
    PaletteVariant.VerdeBosque,
    PaletteVariant.Ambar,
    PaletteVariant.Aqua,
    PaletteVariant.VerdeSalvia,
    PaletteVariant.Elegancia,
    PaletteVariant.NeonNocturno,
    PaletteVariant.LavaFundida,
)

@StringRes
private fun PaletteVariant.labelRes(): Int = when (this) {
    PaletteVariant.AzulNoche -> R.string.appearance_palette_azul_noche
    PaletteVariant.VerdeBosque -> R.string.appearance_palette_verde_bosque
    PaletteVariant.Ambar -> R.string.appearance_palette_ambar
    PaletteVariant.Aqua -> R.string.appearance_palette_aqua
    PaletteVariant.VerdeSalvia -> R.string.appearance_palette_verde_salvia
    PaletteVariant.Elegancia -> R.string.appearance_palette_elegancia
    PaletteVariant.NeonNocturno -> R.string.appearance_palette_neon_nocturno
    PaletteVariant.LavaFundida -> R.string.appearance_palette_lava_fundida
}

@StringRes
private fun PaletteVariant.descriptionRes(): Int = when (this) {
    PaletteVariant.AzulNoche -> R.string.appearance_palette_desc_azul_noche
    PaletteVariant.VerdeBosque -> R.string.appearance_palette_desc_verde_bosque
    PaletteVariant.Ambar -> R.string.appearance_palette_desc_ambar
    PaletteVariant.Aqua -> R.string.appearance_palette_desc_aqua
    PaletteVariant.VerdeSalvia -> R.string.appearance_palette_desc_verde_salvia
    PaletteVariant.Elegancia -> R.string.appearance_palette_desc_elegancia
    PaletteVariant.NeonNocturno -> R.string.appearance_palette_desc_neon_nocturno
    PaletteVariant.LavaFundida -> R.string.appearance_palette_desc_lava_fundida
}
```

3. Sustituye el composable `OpcionPaleta` por:

```kotlin
/**
 * Fila de paleta: cinco muestras de color, el nombre y una frase.
 *
 * Las muestras se pintan con los tokens de la paleta en el modo actual, no con
 * un color fijo: la fila tiene que enseñar la paleta como se vera al elegirla.
 */
@Composable
private fun FilaPaleta(
    label: String,
    description: String,
    palette: PaletteVariant,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val tokens = palette.tokens(isDark = LocalIsDarkTheme.current)
    val swatches = listOf(
        tokens.primary,
        tokens.surfaceVariant,
        tokens.background,
        tokens.secondary,
        tokens.outline,
    )
    val borde = if (selected) {
        Modifier.border(2.dp, MaterialTheme.colorScheme.primary, RoundedCornerShape(16.dp))
    } else {
        Modifier
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .selectable(selected = selected, role = Role.RadioButton, onClick = onClick)
            .then(borde)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            swatches.forEach { color ->
                Box(
                    modifier = Modifier
                        .size(20.dp)
                        .clip(CircleShape)
                        .background(Color(color)),
                )
            }
        }
        Spacer(Modifier.width(12.dp))
        Column {
            Text(
                text = label,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = description,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
```

4. Imports nuevos en `AppearanceScreen.kt`: `androidx.annotation.StringRes`, `androidx.compose.foundation.border`, `androidx.compose.foundation.shape.RoundedCornerShape`, `com.usipipo.vpn.ui.theme.LocalIsDarkTheme`. `Icon` y `painterResource` siguen usándose en `Cabecera`, así que no se borran; `OpcionTema` conserva su check.

5. Actualiza el preview: `palette = PaletteVariant.VerdeSalvia` y añade un segundo preview con `palette = PaletteVariant.LavaFundida`.

- [ ] **Step 3: Verificar que compila**

Push y CI.
Esperado: `assembleDebug` y `assembleRelease` en **verde**. No hay test JVM para esta tarea (es UI pura); la revisión es el preview.

- [ ] **Step 4: Commitear**

```bash
git add app/src/main/res/values/strings.xml app/src/main/java/com/usipipo/vpn/ui/settings/appearance/AppearanceScreen.kt
git commit -m "$(cat <<'EOF'
feat(ui): fila de paleta con muestras, nombre y descripcion

Cada paleta se muestra con las cinco muestras de sus tokens en el modo
actual, su nombre y una frase breve; la seleccionada se marca con un borde
en el color primario en lugar del check.

Co-Authored-By: Claude Code <noreply@anthropic.com>
EOF
)"
```

---

### Task 5: Botón de conectar — pop y pausa de las animaciones infinitas

**Archivos:**
- Modificar: `app/src/main/java/com/usipipo/vpn/ui/theme/Motion.kt`
- Modificar: `app/src/main/java/com/usipipo/vpn/ui/components/ConnectButton.kt`

**Interfaces:**
- Produce: `fun rememberInfiniteProgress(cycleMillis: Int, running: Boolean = true, reverse: Boolean = false, easing: Easing = LinearEasing): Float` en `com.usipipo.vpn.ui.theme`.
- Consume: `MotionTokens` (Task 1), `LocalReduceMotion` / `rememberReduceMotion` (ya existen), `androidx.lifecycle.compose.LocalLifecycleOwner` (ya usado en `ui/UsipipoRoot.kt`).

- [ ] **Step 1: Añadir `rememberInfiniteProgress` a `ui/theme/Motion.kt`**

```kotlin
/**
 * Progreso infinito (de 0 a 1) que se congela cuando la app pasa a segundo plano.
 *
 * `cycleMillis` es la duracion de un tramo: con `reverse` el progreso hace el viaje
 * de ida y vuelta (respiracion, dos tramos) y sin el vuelve a 0 al terminar (ondas,
 * un tramo). Al pausar, el bucle se cancela y la animacion retoma desde el valor
 * congelado al volver, sin dar un salto.
 */
@Composable
fun rememberInfiniteProgress(
    cycleMillis: Int,
    running: Boolean = true,
    reverse: Boolean = false,
    easing: Easing = LinearEasing,
): Float {
    val progress = remember { Animatable(0f) }
    LaunchedEffect(cycleMillis, running, reverse, easing) {
        if (!running) return@LaunchedEffect
        while (isActive) {
            progress.animateTo(1f, tween<Float>(cycleMillis, easing = easing))
            if (reverse) {
                progress.animateTo(0f, tween<Float>(cycleMillis, easing = easing))
            } else {
                progress.snapTo(0f)
            }
        }
    }
    return progress.value
}
```

Imports nuevos en `Motion.kt`: `androidx.compose.animation.core.Animatable`, `androidx.compose.animation.core.Easing`, `androidx.compose.animation.core.LinearEasing`, `androidx.compose.animation.core.tween`, `androidx.compose.runtime.LaunchedEffect`, `kotlinx.coroutines.isActive`.

- [ ] **Step 2: Congelar las animaciones en segundo plano (ConnectButton)**

En `ConnectButton.kt`, dentro de `ConnectButton`, después de `val reduceMotion = rememberReduceMotion()`:

```kotlin
    // Las animaciones infinitas se congelan en segundo plano: al volver, el bucle
    // retoma desde el valor congelado en lugar de dar un salto.
    val lifecycleOwner = LocalLifecycleOwner.current
    var enPrimerPlano by remember {
        mutableStateOf(lifecycleOwner.lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED))
    }
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> enPrimerPlano = true
                Lifecycle.Event.ON_PAUSE -> enPrimerPlano = false
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }
    val animacionActiva = enPrimerPlano && !reduceMotion
```

Imports nuevos: `androidx.compose.runtime.DisposableEffect`, `androidx.lifecycle.Lifecycle`, `androidx.lifecycle.LifecycleEventObserver`, `androidx.lifecycle.compose.LocalLifecycleOwner`.

- [ ] **Step 3: Reemplazar las tres animaciones infinitas**

1. En el cuerpo de `ConnectButton`, las llamadas pasan a:

```kotlin
        Halo(color = container, phase = phase, reduceMotion = reduceMotion, running = animacionActiva)
        if (phase == AtmospherePhase.Drifting && animacionActiva) {
            ExpandingRing(color = container)
        }
        if (phase == AtmospherePhase.Flowing && animacionActiva) {
            ConnectionWaves(color = container)
        }
```

2. `Halo` — se queda siempre en pantalla (tiene modos estaticos), asi que recibe `running`:

```kotlin
@Composable
private fun Halo(color: Color, phase: AtmospherePhase, reduceMotion: Boolean, running: Boolean) {
    // Valores estaticos: los de Calm, salvo Flowing (respiración detenida en su punto alto).
    val staticScale = if (phase == AtmospherePhase.Flowing) 1.04f else 1f
    val staticAlpha = if (phase == AtmospherePhase.Flowing) 0.65f else 0.35f

    val scale: Float
    val alpha: Float
    if (reduceMotion || phase == AtmospherePhase.Calm || phase == AtmospherePhase.Alert) {
        scale = staticScale
        alpha = staticAlpha
    } else if (phase == AtmospherePhase.Drifting) {
        // Respiracion corta: sube y baja en un ciclo de 1.2 s.
        val progress = rememberInfiniteProgress(
            cycleMillis = 1200,
            running = running,
            reverse = true,
            easing = FastOutSlowInEasing,
        )
        scale = 1f + 0.14f * progress
        alpha = 0.35f
    } else {
        // Flowing: respiración lenta de escala y opacidad.
        val progress = rememberInfiniteProgress(
            cycleMillis = 4000,
            running = running,
            reverse = true,
            easing = FastOutSlowInEasing,
        )
        scale = 1f + 0.04f * progress
        alpha = 0.50f + 0.15f * progress
    }

    Box(
        modifier = Modifier
            .size(188.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .background(color.copy(alpha = alpha), CircleShape),
    )
}
```

3. `ExpandingRing` — sin `running`: el composable solo existe mientras la animacion esta activa.

```kotlin
@Composable
private fun ExpandingRing(color: Color) {
    val progress = rememberInfiniteProgress(cycleMillis = 1200)
    Box(
        modifier = Modifier
            .size(168.dp)
            .graphicsLayer {
                val factor = 1f + 0.30f * progress
                scaleX = factor
                scaleY = factor
            }
            .background(color.copy(alpha = 0.35f * (1f - progress)), CircleShape),
    )
}
```

4. `ConnectionWaves` — igual, sin `running`:

```kotlin
@Composable
private fun ConnectionWaves(color: Color) {
    val progress = rememberInfiniteProgress(cycleMillis = WAVE_PERIOD_MS)
    Box(
        modifier = Modifier
            .size(200.dp)
            .drawBehind {
                val start = WAVE_START_RADIUS.toPx()
                val end = WAVE_END_RADIUS.toPx()
                repeat(WAVE_COUNT) { index ->
                    val t = waveFraction(progress, index, WAVE_COUNT)
                    drawCircle(
                        color = color.copy(alpha = 0.5f * (1f - t)),
                        radius = start + (end - start) * t,
                        style = Stroke(width = 2.dp.toPx()),
                    )
                }
            },
    )
}
```

Los imports que quedan sin uso se eliminan del archivo: `LinearEasing`, `RepeatMode`, `animateFloat`, `infiniteRepeatable` y `rememberInfiniteTransition`. Se conservan `Animatable` (el temblor), `FastOutSlowInEasing` (el halo) y `keyframes` (el temblor).

- [ ] **Step 4: Pop de escala al conectar**

En el `transitionSpec` del `AnimatedContent` de `ConnectButton`, cambia solo la entrada:

```kotlin
                        (fadeIn(tween(200)) + scaleIn(
                            animationSpec = spring<Float>(
                                dampingRatio = MotionTokens.POP_DAMPING_RATIO,
                                stiffness = MotionTokens.POP_STIFFNESS,
                            ),
                            initialScale = 0.8f,
                        ))
                            .togetherWith(
                                fadeOut(tween(200)) + scaleOut(tween(200), targetScale = 0.8f),
                            )
```

Imports nuevos: `androidx.compose.animation.core.spring`, `com.usipipo.vpn.ui.theme.MotionTokens`.

El fade conserva sus 200 ms: es un valor existente y la spec deja los numeros en linea fuera de alcance.

- [ ] **Step 5: Verificar que compila y los tests siguen en verde**

Push y CI.
Esperado: `testDebugUnitTest` en **verde** (el test de `ConnectionWavesTest` sigue pasando: `waveFraction` no cambia) y `assembleDebug`/`assembleRelease` en verde.

- [ ] **Step 6: Commitear**

```bash
git add app/src/main/java/com/usipipo/vpn/ui/theme/Motion.kt app/src/main/java/com/usipipo/vpn/ui/components/ConnectButton.kt
git commit -m "$(cat <<'EOF'
feat(ui): pop al conectar y animaciones congeladas en segundo plano

El icono de conexion entra con resorte en vez de un tween, y el halo, el
aro y las ondas se detienen al salir de primer plano: el bucle se cancela
y retoma desde el valor congelado al volver.

Co-Authored-By: Claude Code <noreply@anthropic.com>
EOF
)"
```

---

### Task 6: Morph de los iconos de la barra inferior

**Archivos:**
- Modificar: `app/src/main/java/com/usipipo/vpn/ui/components/UsipipoBottomBar.kt`

**Interfaces:**
- Consume: `MotionTokens` (Task 1), `rememberReduceMotion` (ya existe).
- Produce: nada.

- [ ] **Step 1: Animar el cambio de icono**

En `UsipipoBottomBar`, sustituye el `icon = { ... }` por:

```kotlin
                icon = {
                    AnimatedContent(
                        targetState = selected,
                        transitionSpec = {
                            if (reduceMotion) {
                                EnterTransition.None togetherWith ExitTransition.None
                            } else {
                                (fadeIn(tween(MotionTokens.FAST)) + scaleIn(tween(MotionTokens.FAST), initialScale = 0.85f))
                                    .togetherWith(
                                        fadeOut(tween(MotionTokens.FAST)) + scaleOut(tween(MotionTokens.FAST), targetScale = 0.85f),
                                    )
                            }
                        },
                        label = "navIcon",
                    ) { isSelected ->
                        Icon(
                            painter = painterResource(if (isSelected) entry.selectedIconRes else entry.iconRes),
                            // La etiqueta ya está a la vista: TalkBack no debe leerla dos veces.
                            contentDescription = null,
                        )
                    }
                },
```

Y declara el reduce-motion al principio del composable:

```kotlin
    val reduceMotion = rememberReduceMotion()
```

Imports nuevos: `androidx.compose.animation.AnimatedContent`, `androidx.compose.animation.EnterTransition`, `androidx.compose.animation.ExitTransition`, `androidx.compose.animation.core.tween`, `androidx.compose.animation.fadeIn`, `androidx.compose.animation.fadeOut`, `androidx.compose.animation.scaleIn`, `androidx.compose.animation.scaleOut`, `androidx.compose.animation.togetherWith`, `com.usipipo.vpn.ui.theme.MotionTokens`, `com.usipipo.vpn.ui.theme.rememberReduceMotion`.

- [ ] **Step 2: Corregir el comentario que cuenta las paletas**

En el KDoc de `UsipipoBottomBar`, `es el par con contraste suficiente en las seis paletas` → `es el par con contraste suficiente en las ocho paletas`.

- [ ] **Step 3: Verificar que compila**

Push y CI.
Esperado: `assembleDebug` y `assembleRelease` en **verde**.

- [ ] **Step 4: Commitear**

```bash
git add app/src/main/java/com/usipipo/vpn/ui/components/UsipipoBottomBar.kt
git commit -m "$(cat <<'EOF'
feat(ui): el icono de la barra inferior pasa de contorno a relleno con animacion

El cambio de icono de la pestana activa se funde y escala en 150 ms, y
desaparece por completo con el movimiento reducido.

Co-Authored-By: Claude Code <noreply@anthropic.com>
EOF
)"
```

---

### Task 7: El badge de ping cambia de color con transicion

**Archivos:**
- Modificar: `app/src/main/java/com/usipipo/vpn/ui/details/CountryPingRow.kt`

**Interfaces:**
- Consume: `MotionTokens` (Task 1), `rememberReduceMotion` (ya existe).
- Produce: nada.

- [ ] **Step 1: Animar el color del badge**

En `CountryPingRow`, tras calcular `pingColor`:

```kotlin
    val reduceMotion = rememberReduceMotion()
    val pingColor = when {
        pingResult == null || pingResult.error || pingResult.ms == null -> pingColors.unknown
        pingResult.ms < 100 -> pingColors.good
        pingResult.ms <= 250 -> pingColors.warn
        else -> pingColors.bad
    }
    // El badge cambia de color al actualizarse la latencia: el salto seco
    // desconcierta mas que la transicion.
    val colorAnimado by animateColorAsState(
        targetValue = pingColor,
        animationSpec = tween(MotionTokens.duration(MotionTokens.NORMAL, reduceMotion)),
        label = "pingColor",
    )
```

Y usa `colorAnimado` en los dos sitios donde se pintaba `pingColor`:

```kotlin
        Text(
            text = pingText,
            style = MaterialTheme.typography.bodySmall,
            color = colorAnimado,
            modifier = Modifier
                .padding(horizontal = 8.dp, vertical = 4.dp)
                .background(
                    color = colorAnimado.copy(alpha = 0.15f),
                    shape = RoundedCornerShape(6.dp),
                ),
        )
```

Imports nuevos: `androidx.compose.animation.animateColorAsState`, `androidx.compose.animation.core.tween`, `androidx.compose.runtime.getValue`, `com.usipipo.vpn.ui.theme.MotionTokens`, `com.usipipo.vpn.ui.theme.rememberReduceMotion`.

- [ ] **Step 2: Verificar que compila**

Push y CI.
Esperado: `assembleDebug` y `assembleRelease` en **verde**; `testDebugUnitTest` en verde.

- [ ] **Step 3: Commitear**

```bash
git add app/src/main/java/com/usipipo/vpn/ui/details/CountryPingRow.kt
git commit -m "$(cat <<'EOF'
feat(ui): el badge de ping cambia de color con transicion

La latencia nueva se mezcla con la anterior en 300 ms en vez de saltar de
golpe; con el movimiento reducido el cambio es instantaneo.

Co-Authored-By: Claude Code <noreply@anthropic.com>
EOF
)"
```

---

### Task 8: Pulido visual — tarjetas de 24 dp y degradado de tres paradas

**Archivos:**
- Modificar: `app/src/main/java/com/usipipo/vpn/ui/components/UsipipoCard.kt`
- Modificar: `app/src/main/java/com/usipipo/vpn/ui/home/HomeScreen.kt`

**Interfaces:**
- Produce: nada. Consume: nada.

- [ ] **Step 1: Esquinas de 24 dp en las tarjetas**

En `UsipipoCard.kt`: `RoundedCornerShape(20.dp)` → `RoundedCornerShape(24.dp)` y actualiza el KDoc (`esquinas de 20 dp` → `esquinas de 24 dp`).

- [ ] **Step 2: Degradado de fondo con parada intermedia**

En `HomeScreen.kt`, `GradientLayer` queda:

```kotlin
@Composable
private fun GradientLayer(top: Color, bottom: Color, reduceMotion: Boolean) {
    val spec = tween<Color>(durationMillis = 600)
    val animatedTop = if (reduceMotion) top else animateColorAsState(top, spec, label = "atmosphereTop").value
    val animatedBottom = if (reduceMotion) bottom else animateColorAsState(bottom, spec, label = "atmosphereBottom").value
    // Parada intermedia: da profundidad al degradado sin anadir tokens.
    val medio = lerp(animatedTop, animatedBottom, 0.55f)
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(animatedTop, medio, animatedBottom))),
    )
}
```

Import nuevo: `androidx.compose.ui.graphics.lerp`.

- [ ] **Step 3: Verificar que compila**

Push y CI.
Esperado: `assembleDebug` y `assembleRelease` en **verde**; `testDebugUnitTest` en verde.

- [ ] **Step 4: Commitear**

```bash
git add app/src/main/java/com/usipipo/vpn/ui/components/UsipipoCard.kt app/src/main/java/com/usipipo/vpn/ui/home/HomeScreen.kt
git commit -m "$(cat <<'EOF'
feat(ui): tarjetas de 24 dp y degradado de fondo con tres paradas

Las esquinas siguen el lenguaje de los mockups y el degradado de la
atmosfera gana una parada intermedia para dar profundidad.

Co-Authored-By: Claude Code <noreply@anthropic.com>
EOF
)"
```

---

## Cierre

- [ ] **Step 1: CI en verde de punta a punta**

Push final de la rama y lectura del job `android-ci.yml`: `testDebugUnitTest`, `assembleDebug` y `assembleRelease` en **verde**.

- [ ] **Step 2: Abrir la PR**

PR de `feat/apariencias-modernas` → `main` según `CONTRIBUTING.md`, con el resumen de las 8 tareas y el enlace a la spec y a este plan. El cuerpo termina con:

```
🤖 Generated with [Claude Code](https://claude.com/claude-code)
```
