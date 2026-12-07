package com.usipipo.vpn.settings

/**
 * Variante de paleta de color. Cada variante define TODOS los tokens de color
 * (esquema Material, estado del botón, ping, barra inferior, atmósfera) para
 * modo claro y oscuro, así nunca quedan huecos al cambiar de paleta.
 */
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

    companion object {
        /**
         * Recupera la variante a partir de su clave. Una clave desconocida (o
         * ausente) vuelve a la paleta por defecto: Azul noche.
         */
        fun fromKey(key: String?): PaletteVariant = entries.firstOrNull { it.key == key } ?: AzulNoche
    }
}

/** Todos los tokens de color de una paleta, en modo claro u oscuro. */
data class PaletteTokens(
    // Esquema Material 3
    val primary: Int,
    val onPrimary: Int,
    val primaryContainer: Int,
    val background: Int,
    val surface: Int,
    val surfaceVariant: Int,
    val outline: Int,
    val secondary: Int,
    val error: Int,
    // Estado del túnel (botones y badges)
    val statusIdle: Int,
    val statusConnected: Int,
    val statusError: Int,
    // Ping por latencia
    val pingGood: Int,
    val pingWarn: Int,
    val pingBad: Int,
    val pingUnknown: Int,
    // Barra inferior
    val bottomBarContainer: Int,
    val bottomBarActive: Int,
    val bottomBarInactive: Int,
    val bottomBarActiveLabel: Int,
    val bottomBarInactiveLabel: Int,
    // Degradados de atmósfera por fase (calm / drifting / flowing / alert)
    val calmTop: Int,
    val calmBottom: Int,
    val driftingTop: Int,
    val driftingBottom: Int,
    val flowingTop: Int,
    val flowingBottom: Int,
    val alertTop: Int,
    val alertBottom: Int,
)

/** Tokens de cada variante, para modo claro y oscuro. */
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

// Los literales ARGB con el canal alfa a 1 no caben en un Int (Kotlin los infiere como
// Long), así que se convierten explícitamente: Compose espera colores Int.
private val AzulNocheLight = PaletteTokens(
    primary = 0xFFA8CCFF.toInt(), onPrimary = 0xFF0B2545.toInt(), primaryContainer = 0xFFD6E6FB.toInt(),
    background = 0xFFF3F8FF.toInt(), surface = 0xFFFFFFFF.toInt(), surfaceVariant = 0xFFE8F1FD.toInt(),
    outline = 0xFFD6E6FB.toInt(), secondary = 0xFF4A6283.toInt(), error = 0xFFF4A3A3.toInt(),
    statusIdle = 0xFFA8CCFF.toInt(), statusConnected = 0xFF6FCFC0.toInt(), statusError = 0xFFF4A3A3.toInt(),
    pingGood = 0xFF1B7F4B.toInt(), pingWarn = 0xFF8A5A00.toInt(), pingBad = 0xFFB3261E.toInt(),
    pingUnknown = 0xFF4A6283.toInt(),
    bottomBarContainer = 0xFFE8F1FD.toInt(), bottomBarActive = 0xFF0B57C9.toInt(),
    bottomBarInactive = 0xFF5B6E8C.toInt(), bottomBarActiveLabel = 0xFF0B2545.toInt(),
    bottomBarInactiveLabel = 0xFF5B6E8C.toInt(),
    calmTop = 0xFFF3F8FF.toInt(), calmBottom = 0xFFD6E6FB.toInt(),
    driftingTop = 0xFFEDF7FD.toInt(), driftingBottom = 0xFFC6E9E0.toInt(),
    flowingTop = 0xFFE3F1FE.toInt(), flowingBottom = 0xFFA9E5D8.toInt(),
    alertTop = 0xFFFDF6F7.toInt(), alertBottom = 0xFFF7DCE2.toInt(),
)

private val AzulNocheDark = PaletteTokens(
    primary = 0xFF4C8DFF.toInt(), onPrimary = 0xFF04122B.toInt(), primaryContainer = 0xFF14386B.toInt(),
    background = 0xFF061631.toInt(), surface = 0xFF0E2447.toInt(), surfaceVariant = 0xFF12305A.toInt(),
    outline = 0xFF244A7C.toInt(), secondary = 0xFF2DD4BF.toInt(), error = 0xFFF4A3A3.toInt(),
    statusIdle = 0xFF8DBBFF.toInt(), statusConnected = 0xFF4FB3A6.toInt(), statusError = 0xFFF4A3A3.toInt(),
    pingGood = 0xFF5BD98A.toInt(), pingWarn = 0xFFF5C451.toInt(), pingBad = 0xFFF87171.toInt(),
    pingUnknown = 0xFFB7C9E2.toInt(),
    bottomBarContainer = 0xFF000A25.toInt(), bottomBarActive = 0xFF06D3FE.toInt(),
    bottomBarInactive = 0xFF6B87A0.toInt(), bottomBarActiveLabel = 0xFFE6F0FF.toInt(),
    bottomBarInactiveLabel = 0xFF6B87A0.toInt(),
    calmTop = 0xFF04132D.toInt(), calmBottom = 0xFF0B2147.toInt(),
    driftingTop = 0xFF06182E.toInt(), driftingBottom = 0xFF15403C.toInt(),
    flowingTop = 0xFF071D33.toInt(), flowingBottom = 0xFF114C40.toInt(),
    alertTop = 0xFF231620.toInt(), alertBottom = 0xFF32202B.toInt(),
)

private val VerdeBosqueLight = PaletteTokens(
    primary = 0xFF2E7D5B.toInt(), onPrimary = 0xFFFFFFFF.toInt(), primaryContainer = 0xFFD8F3E4.toInt(),
    background = 0xFFF1F8F4.toInt(), surface = 0xFFFFFFFF.toInt(), surfaceVariant = 0xFFE3F0E9.toInt(),
    outline = 0xFFD8F3E4.toInt(), secondary = 0xFF4A6283.toInt(), error = 0xFFF4A3A3.toInt(),
    statusIdle = 0xFF5BD98A.toInt(), statusConnected = 0xFF2E7D5B.toInt(), statusError = 0xFFF4A3A3.toInt(),
    // El ping es igual en todas las paletas claras (tabla del diseño).
    pingGood = 0xFF1B7F4B.toInt(), pingWarn = 0xFF8A5A00.toInt(), pingBad = 0xFFB3261E.toInt(),
    pingUnknown = 0xFF4A6283.toInt(),
    bottomBarContainer = 0xFFE3F0E9.toInt(), bottomBarActive = 0xFF2E7D5B.toInt(),
    bottomBarInactive = 0xFF5B6E8C.toInt(), bottomBarActiveLabel = 0xFF2E7D5B.toInt(),
    bottomBarInactiveLabel = 0xFF5B6E8C.toInt(),
    calmTop = 0xFFF1F8F4.toInt(), calmBottom = 0xFFD8F3E4.toInt(),
    driftingTop = 0xFFE9F4EC.toInt(), driftingBottom = 0xFFBEE0CC.toInt(),
    flowingTop = 0xFFE8F4ED.toInt(), flowingBottom = 0xFFB9E8D0.toInt(),
    alertTop = 0xFFFDF6F7.toInt(), alertBottom = 0xFFF7DCE2.toInt(),
)

private val VerdeBosqueDark = PaletteTokens(
    primary = 0xFF5BD98A.toInt(), onPrimary = 0xFF04122B.toInt(), primaryContainer = 0xFF1B4332.toInt(),
    background = 0xFF061631.toInt(), surface = 0xFF0E2447.toInt(), surfaceVariant = 0xFF12305A.toInt(),
    outline = 0xFF244A7C.toInt(), secondary = 0xFF2DD4BF.toInt(), error = 0xFFF4A3A3.toInt(),
    statusIdle = 0xFF4FB3A6.toInt(), statusConnected = 0xFF5BD98A.toInt(), statusError = 0xFFF4A3A3.toInt(),
    // El ping es igual en todas las paletas oscuras (tabla del diseño).
    pingGood = 0xFF5BD98A.toInt(), pingWarn = 0xFFF5C451.toInt(), pingBad = 0xFFF87171.toInt(),
    pingUnknown = 0xFFB7C9E2.toInt(),
    bottomBarContainer = 0xFF001A1A.toInt(), bottomBarActive = 0xFF5BD98A.toInt(),
    bottomBarInactive = 0xFF6B87A0.toInt(), bottomBarActiveLabel = 0xFFE6F0FF.toInt(),
    bottomBarInactiveLabel = 0xFF6B87A0.toInt(),
    // La atmósfera oscura es la compartida de las paletas existentes (tabla del diseño).
    calmTop = 0xFF04132D.toInt(), calmBottom = 0xFF0B2147.toInt(),
    driftingTop = 0xFF06182E.toInt(), driftingBottom = 0xFF15403C.toInt(),
    flowingTop = 0xFF071D33.toInt(), flowingBottom = 0xFF114C40.toInt(),
    alertTop = 0xFF231620.toInt(), alertBottom = 0xFF32202B.toInt(),
)

private val AmbarLight = PaletteTokens(
    primary = 0xFFC8861E.toInt(), onPrimary = 0xFFFFFFFF.toInt(), primaryContainer = 0xFFFDEACB.toInt(),
    background = 0xFFFFFBF0.toInt(), surface = 0xFFFFFFFF.toInt(), surfaceVariant = 0xFFFFF0D9.toInt(),
    outline = 0xFFFDEACB.toInt(), secondary = 0xFF4A6283.toInt(), error = 0xFFF4A3A3.toInt(),
    statusIdle = 0xFFF5C451.toInt(), statusConnected = 0xFFC8861E.toInt(), statusError = 0xFFF4A3A3.toInt(),
    // El ping es igual en todas las paletas claras (tabla del diseño).
    pingGood = 0xFF1B7F4B.toInt(), pingWarn = 0xFF8A5A00.toInt(), pingBad = 0xFFB3261E.toInt(),
    pingUnknown = 0xFF4A6283.toInt(),
    bottomBarContainer = 0xFFFFF0D9.toInt(), bottomBarActive = 0xFFC8861E.toInt(),
    bottomBarInactive = 0xFF5B6E8C.toInt(), bottomBarActiveLabel = 0xFFC8861E.toInt(),
    bottomBarInactiveLabel = 0xFF5B6E8C.toInt(),
    calmTop = 0xFFFFFBF0.toInt(), calmBottom = 0xFFFDEACB.toInt(),
    driftingTop = 0xFFF7E8D0.toInt(), driftingBottom = 0xFFECD8A8.toInt(),
    flowingTop = 0xFFFFF0D9.toInt(), flowingBottom = 0xFFEBD8A8.toInt(),
    alertTop = 0xFFFDF6F7.toInt(), alertBottom = 0xFFF7DCE2.toInt(),
)

private val AmbarDark = PaletteTokens(
    primary = 0xFFF5C451.toInt(), onPrimary = 0xFF04122B.toInt(), primaryContainer = 0xFF7A5000.toInt(),
    background = 0xFF061631.toInt(), surface = 0xFF0E2447.toInt(), surfaceVariant = 0xFF12305A.toInt(),
    outline = 0xFF244A7C.toInt(), secondary = 0xFF2DD4BF.toInt(), error = 0xFFF4A3A3.toInt(),
    statusIdle = 0xFFE8A53C.toInt(), statusConnected = 0xFFF5C451.toInt(), statusError = 0xFFF4A3A3.toInt(),
    // El ping es igual en todas las paletas oscuras (tabla del diseño).
    pingGood = 0xFF5BD98A.toInt(), pingWarn = 0xFFF5C451.toInt(), pingBad = 0xFFF87171.toInt(),
    pingUnknown = 0xFFB7C9E2.toInt(),
    bottomBarContainer = 0xFF1A1000.toInt(), bottomBarActive = 0xFFF5C451.toInt(),
    bottomBarInactive = 0xFF6B87A0.toInt(), bottomBarActiveLabel = 0xFFE6F0FF.toInt(),
    bottomBarInactiveLabel = 0xFF6B87A0.toInt(),
    // La atmósfera oscura es la compartida de las paletas existentes (tabla del diseño).
    calmTop = 0xFF04132D.toInt(), calmBottom = 0xFF0B2147.toInt(),
    driftingTop = 0xFF06182E.toInt(), driftingBottom = 0xFF15403C.toInt(),
    flowingTop = 0xFF071D33.toInt(), flowingBottom = 0xFF114C40.toInt(),
    alertTop = 0xFF231620.toInt(), alertBottom = 0xFF32202B.toInt(),
)

// Aqua: azules agua del mockup. El acento claro (#3483E0 del mockup) baja a #0A6B90
// para mantener contraste sobre el fondo cian.
private val AquaLight = PaletteTokens(
    primary = 0xFF8AD6F2.toInt(), onPrimary = 0xFF021C2B.toInt(), primaryContainer = 0xFFCCF2FD.toInt(),
    background = 0xFFE3F6FD.toInt(), surface = 0xFFFFFFFF.toInt(), surfaceVariant = 0xFFCCF2FD.toInt(),
    outline = 0xFFB9E7F8.toInt(), secondary = 0xFF2D6FBA.toInt(), error = 0xFFF4A3A3.toInt(),
    statusIdle = 0xFF8AD6F2.toInt(), statusConnected = 0xFF16B3A6.toInt(), statusError = 0xFFF4A3A3.toInt(),
    // El ping es igual en todas las paletas claras (tabla del diseño).
    pingGood = 0xFF1B7F4B.toInt(), pingWarn = 0xFF8A5A00.toInt(), pingBad = 0xFFB3261E.toInt(),
    pingUnknown = 0xFF4A6283.toInt(),
    // El contenedor de la barra es el cian del mockup, más saturado que el de las otras
    // paletas claras: el activo baja a #0A6B90 y el inactivo a #4A6283 para no perder
    // el contraste de 4.5 que el resto de la app mantiene (PaletteContrastTest).
    bottomBarContainer = 0xFFCCF2FD.toInt(), bottomBarActive = 0xFF0A6B90.toInt(),
    bottomBarInactive = 0xFF4A6283.toInt(), bottomBarActiveLabel = 0xFF021C2B.toInt(),
    bottomBarInactiveLabel = 0xFF5B6E8C.toInt(),
    calmTop = 0xFFE3F6FD.toInt(), calmBottom = 0xFFB9E7F8.toInt(),
    driftingTop = 0xFFDCF4FD.toInt(), driftingBottom = 0xFFA9E4F8.toInt(),
    flowingTop = 0xFFD2F1FC.toInt(), flowingBottom = 0xFF7FD2FA.toInt(),
    alertTop = 0xFFFDF6F7.toInt(), alertBottom = 0xFFF7DCE2.toInt(),
)

private val AquaDark = PaletteTokens(
    primary = 0xFF45C8F0.toInt(), onPrimary = 0xFF04122B.toInt(), primaryContainer = 0xFF0B5C82.toInt(),
    // El fondo oscuro es el compartido de las paletas existentes (tabla del diseño): solo
    // cambian el primario, el contenedor, los estados y la barra inferior.
    background = 0xFF061631.toInt(), surface = 0xFF0E2447.toInt(), surfaceVariant = 0xFF12305A.toInt(),
    outline = 0xFF244A7C.toInt(), secondary = 0xFF2DD4BF.toInt(), error = 0xFFF4A3A3.toInt(),
    statusIdle = 0xFF6FDCF7.toInt(), statusConnected = 0xFF34D3C0.toInt(), statusError = 0xFFF4A3A3.toInt(),
    // El ping es igual en todas las paletas oscuras (tabla del diseño).
    pingGood = 0xFF5BD98A.toInt(), pingWarn = 0xFFF5C451.toInt(), pingBad = 0xFFF87171.toInt(),
    pingUnknown = 0xFFB7C9E2.toInt(),
    bottomBarContainer = 0xFF001A2E.toInt(), bottomBarActive = 0xFF45C8F0.toInt(),
    bottomBarInactive = 0xFF6B87A0.toInt(), bottomBarActiveLabel = 0xFFE6F0FF.toInt(),
    bottomBarInactiveLabel = 0xFF6B87A0.toInt(),
    calmTop = 0xFF04132D.toInt(), calmBottom = 0xFF0B2147.toInt(),
    driftingTop = 0xFF06182E.toInt(), driftingBottom = 0xFF15403C.toInt(),
    flowingTop = 0xFF071D33.toInt(), flowingBottom = 0xFF114C40.toInt(),
    alertTop = 0xFF231620.toInt(), alertBottom = 0xFF32202B.toInt(),
)

// Las paletas nuevas (salvia, elegancia, neón y lava) traen su propio fondo,
// superficie y atmósfera en oscuro.
private val VerdeSalviaLight = PaletteTokens(
    primary = 0xFF88976C.toInt(), onPrimary = 0xFF0F1A0A.toInt(), primaryContainer = 0xFFCFE1B9.toInt(),
    background = 0xFFF4F7EC.toInt(), surface = 0xFFFFFFFF.toInt(), surfaceVariant = 0xFFE7F5DC.toInt(),
    outline = 0xFFCFE1B9.toInt(), secondary = 0xFF4A6283.toInt(), error = 0xFFF4A3A3.toInt(),
    statusIdle = 0xFFCFE1B9.toInt(), statusConnected = 0xFF98A77C.toInt(), statusError = 0xFFF4A3A3.toInt(),
    // El ping es igual en todas las paletas claras (tabla del diseño).
    pingGood = 0xFF1B7F4B.toInt(), pingWarn = 0xFF8A5A00.toInt(), pingBad = 0xFFB3261E.toInt(),
    pingUnknown = 0xFF4A6283.toInt(),
    bottomBarContainer = 0xFFEEF3E3.toInt(), bottomBarActive = 0xFF5C6A42.toInt(),
    bottomBarInactive = 0xFF5B6E8C.toInt(), bottomBarActiveLabel = 0xFF34402A.toInt(),
    bottomBarInactiveLabel = 0xFF5B6E8C.toInt(),
    calmTop = 0xFFF4F7EC.toInt(), calmBottom = 0xFFE7F5DC.toInt(),
    driftingTop = 0xFFF1F6E6.toInt(), driftingBottom = 0xFFD2E5B8.toInt(),
    flowingTop = 0xFFEAF6E4.toInt(), flowingBottom = 0xFFB6C99B.toInt(),
    alertTop = 0xFFFDF6F7.toInt(), alertBottom = 0xFFF7DCE2.toInt(),
)

private val VerdeSalviaDark = PaletteTokens(
    primary = 0xFFCFE1B9.toInt(), onPrimary = 0xFF04122B.toInt(), primaryContainer = 0xFF2A3A24.toInt(),
    background = 0xFF0A1A12.toInt(), surface = 0xFF122019.toInt(), surfaceVariant = 0xFF1C2E22.toInt(),
    outline = 0xFF2E4635.toInt(), secondary = 0xFF2DD4BF.toInt(), error = 0xFFF4A3A3.toInt(),
    statusIdle = 0xFFD9E4C4.toInt(), statusConnected = 0xFFB6C99B.toInt(), statusError = 0xFFF4A3A3.toInt(),
    // El ping es igual en todas las paletas oscuras (tabla del diseño).
    pingGood = 0xFF5BD98A.toInt(), pingWarn = 0xFFF5C451.toInt(), pingBad = 0xFFF87171.toInt(),
    pingUnknown = 0xFFB7C9E2.toInt(),
    bottomBarContainer = 0xFF07120C.toInt(), bottomBarActive = 0xFFCFE1B9.toInt(),
    bottomBarInactive = 0xFF6B87A0.toInt(), bottomBarActiveLabel = 0xFFE6F0FF.toInt(),
    bottomBarInactiveLabel = 0xFF6B87A0.toInt(),
    calmTop = 0xFF0A1A12.toInt(), calmBottom = 0xFF122019.toInt(),
    driftingTop = 0xFF0B1E14.toInt(), driftingBottom = 0xFF173B2F.toInt(),
    flowingTop = 0xFF0C2318.toInt(), flowingBottom = 0xFF1B4A32.toInt(),
    alertTop = 0xFF231620.toInt(), alertBottom = 0xFF32202B.toInt(),
)

private val EleganciaLight = PaletteTokens(
    primary = 0xFFFCA311.toInt(), onPrimary = 0xFF14213D.toInt(), primaryContainer = 0xFFF5E1B5.toInt(),
    background = 0xFFFFFFFF.toInt(), surface = 0xFFFFFFFF.toInt(), surfaceVariant = 0xFFF5F5F5.toInt(),
    outline = 0xFFE5E5E5.toInt(), secondary = 0xFF4A6283.toInt(), error = 0xFFF4A3A3.toInt(),
    statusIdle = 0xFFE5E5E5.toInt(), statusConnected = 0xFFFCA311.toInt(), statusError = 0xFFF4A3A3.toInt(),
    // El ping es igual en todas las paletas claras (tabla del diseño).
    pingGood = 0xFF1B7F4B.toInt(), pingWarn = 0xFF8A5A00.toInt(), pingBad = 0xFFB3261E.toInt(),
    pingUnknown = 0xFF4A6283.toInt(),
    bottomBarContainer = 0xFFF5F5F5.toInt(), bottomBarActive = 0xFF14213D.toInt(),
    bottomBarInactive = 0xFF5B6E8C.toInt(), bottomBarActiveLabel = 0xFF14213D.toInt(),
    bottomBarInactiveLabel = 0xFF5B6E8C.toInt(),
    calmTop = 0xFFFFFFFF.toInt(), calmBottom = 0xFFF7F7F7.toInt(),
    driftingTop = 0xFFFFFFFF.toInt(), driftingBottom = 0xFFF0F0F0.toInt(),
    flowingTop = 0xFFFFFDF3.toInt(), flowingBottom = 0xFFFBE7BC.toInt(),
    alertTop = 0xFFFDF6F7.toInt(), alertBottom = 0xFFF7DCE2.toInt(),
)

private val EleganciaDark = PaletteTokens(
    primary = 0xFFFCA311.toInt(), onPrimary = 0xFF000000.toInt(), primaryContainer = 0xFF6B4A00.toInt(),
    background = 0xFF000000.toInt(), surface = 0xFF0D1526.toInt(), surfaceVariant = 0xFF14213D.toInt(),
    outline = 0xFF22304F.toInt(), secondary = 0xFF2DD4BF.toInt(), error = 0xFFF4A3A3.toInt(),
    statusIdle = 0xFFE5E5E5.toInt(), statusConnected = 0xFFFCA311.toInt(), statusError = 0xFFF4A3A3.toInt(),
    // El ping es igual en todas las paletas oscuras (tabla del diseño).
    pingGood = 0xFF5BD98A.toInt(), pingWarn = 0xFFF5C451.toInt(), pingBad = 0xFFF87171.toInt(),
    pingUnknown = 0xFFB7C9E2.toInt(),
    bottomBarContainer = 0xFF000000.toInt(), bottomBarActive = 0xFFFCA311.toInt(),
    bottomBarInactive = 0xFF6B87A0.toInt(), bottomBarActiveLabel = 0xFFE6F0FF.toInt(),
    bottomBarInactiveLabel = 0xFF6B87A0.toInt(),
    calmTop = 0xFF000000.toInt(), calmBottom = 0xFF0D1526.toInt(),
    driftingTop = 0xFF060A12.toInt(), driftingBottom = 0xFF132036.toInt(),
    flowingTop = 0xFF080A10.toInt(), flowingBottom = 0xFF1F2A45.toInt(),
    alertTop = 0xFF231620.toInt(), alertBottom = 0xFF32202B.toInt(),
)

private val NeonNocturnoLight = PaletteTokens(
    primary = 0xFFA9F00C.toInt(), onPrimary = 0xFF0A2105.toInt(), primaryContainer = 0xFFE4FDD0.toInt(),
    background = 0xFFFDFEFE.toInt(), surface = 0xFFFFFFFF.toInt(), surfaceVariant = 0xFFEFFCE8.toInt(),
    outline = 0xFFD8F0C8.toInt(), secondary = 0xFF4A6283.toInt(), error = 0xFFF4A3A3.toInt(),
    statusIdle = 0xFFD9FBC0.toInt(), statusConnected = 0xFF7FCE0A.toInt(), statusError = 0xFFF4A3A3.toInt(),
    // El ping es igual en todas las paletas claras (tabla del diseño).
    pingGood = 0xFF1B7F4B.toInt(), pingWarn = 0xFF8A5A00.toInt(), pingBad = 0xFFB3261E.toInt(),
    pingUnknown = 0xFF4A6283.toInt(),
    bottomBarContainer = 0xFFEFFCE8.toInt(), bottomBarActive = 0xFF3F8006.toInt(),
    bottomBarInactive = 0xFF4A6283.toInt(), bottomBarActiveLabel = 0xFF12200A.toInt(),
    bottomBarInactiveLabel = 0xFF4A6283.toInt(),
    calmTop = 0xFFFDFEFE.toInt(), calmBottom = 0xFFEFFCE8.toInt(),
    driftingTop = 0xFFF7FEF4.toInt(), driftingBottom = 0xFFE4FAD8.toInt(),
    flowingTop = 0xFFF4FEEF.toInt(), flowingBottom = 0xFFC8F5A8.toInt(),
    alertTop = 0xFFFDF6F7.toInt(), alertBottom = 0xFFF7DCE2.toInt(),
)

private val NeonNocturnoDark = PaletteTokens(
    primary = 0xFF95FE0C.toInt(), onPrimary = 0xFF04122B.toInt(), primaryContainer = 0xFF2A3D0A.toInt(),
    background = 0xFF050F1B.toInt(), surface = 0xFF141E2A.toInt(), surfaceVariant = 0xFF1B2A3C.toInt(),
    outline = 0xFF24344C.toInt(), secondary = 0xFF2DD4BF.toInt(), error = 0xFFF4A3A3.toInt(),
    statusIdle = 0xFFC8F5A8.toInt(), statusConnected = 0xFF95FE0C.toInt(), statusError = 0xFFF4A3A3.toInt(),
    // El ping es igual en todas las paletas oscuras (tabla del diseño).
    pingGood = 0xFF5BD98A.toInt(), pingWarn = 0xFFF5C451.toInt(), pingBad = 0xFFF87171.toInt(),
    pingUnknown = 0xFFB7C9E2.toInt(),
    bottomBarContainer = 0xFF050F1B.toInt(), bottomBarActive = 0xFF95FE0C.toInt(),
    bottomBarInactive = 0xFF6B87A0.toInt(), bottomBarActiveLabel = 0xFFE6F0FF.toInt(),
    bottomBarInactiveLabel = 0xFF6B87A0.toInt(),
    calmTop = 0xFF050F1B.toInt(), calmBottom = 0xFF0D1A2C.toInt(),
    driftingTop = 0xFF06141F.toInt(), driftingBottom = 0xFF0F2E2A.toInt(),
    flowingTop = 0xFF071A1A.toInt(), flowingBottom = 0xFF0F3D2E.toInt(),
    alertTop = 0xFF231620.toInt(), alertBottom = 0xFF32202B.toInt(),
)

private val LavaFundidaLight = PaletteTokens(
    primary = 0xFFFFBB7C.toInt(), onPrimary = 0xFF2A0E08.toInt(), primaryContainer = 0xFFFFE3CF.toInt(),
    background = 0xFFF0EAD6.toInt(), surface = 0xFFFFFDF8.toInt(), surfaceVariant = 0xFFF3E8D8.toInt(),
    outline = 0xFFE3D3BC.toInt(), secondary = 0xFF4A6283.toInt(), error = 0xFFF4A3A3.toInt(),
    statusIdle = 0xFFFFDFC0.toInt(), statusConnected = 0xFFFF9E6B.toInt(), statusError = 0xFFF4A3A3.toInt(),
    // El ping es igual en todas las paletas claras (tabla del diseño).
    pingGood = 0xFF1B7F4B.toInt(), pingWarn = 0xFF8A5A00.toInt(), pingBad = 0xFFB3261E.toInt(),
    pingUnknown = 0xFF4A6283.toInt(),
    bottomBarContainer = 0xFFF3E8D8.toInt(), bottomBarActive = 0xFFB5332E.toInt(),
    bottomBarInactive = 0xFF4A6283.toInt(), bottomBarActiveLabel = 0xFF5A1E16.toInt(),
    bottomBarInactiveLabel = 0xFF4A6283.toInt(),
    calmTop = 0xFFFAF6EA.toInt(), calmBottom = 0xFFF0EAD6.toInt(),
    driftingTop = 0xFFF6F0E0.toInt(), driftingBottom = 0xFFF5DCC0.toInt(),
    flowingTop = 0xFFFBF3E4.toInt(), flowingBottom = 0xFFF5CFA8.toInt(),
    alertTop = 0xFFFDF6F7.toInt(), alertBottom = 0xFFF7DCE2.toInt(),
)

private val LavaFundidaDark = PaletteTokens(
    primary = 0xFFFFBB7C.toInt(), onPrimary = 0xFF1C130E.toInt(), primaryContainer = 0xFF6B3A1A.toInt(),
    background = 0xFF1C130E.toInt(), surface = 0xFF2A1D15.toInt(), surfaceVariant = 0xFF3A2A20.toInt(),
    outline = 0xFF4E3A2E.toInt(), secondary = 0xFF2DD4BF.toInt(), error = 0xFFF4A3A3.toInt(),
    statusIdle = 0xFFFFCFA0.toInt(), statusConnected = 0xFFFF9E6B.toInt(), statusError = 0xFFF4A3A3.toInt(),
    // El ping es igual en todas las paletas oscuras (tabla del diseño).
    pingGood = 0xFF5BD98A.toInt(), pingWarn = 0xFFF5C451.toInt(), pingBad = 0xFFF87171.toInt(),
    pingUnknown = 0xFFB7C9E2.toInt(),
    bottomBarContainer = 0xFF140D09.toInt(), bottomBarActive = 0xFFFFBB7C.toInt(),
    bottomBarInactive = 0xFF6B87A0.toInt(), bottomBarActiveLabel = 0xFFE6F0FF.toInt(),
    bottomBarInactiveLabel = 0xFF6B87A0.toInt(),
    calmTop = 0xFF1C130E.toInt(), calmBottom = 0xFF2A1D15.toInt(),
    driftingTop = 0xFF221610.toInt(), driftingBottom = 0xFF3A2418.toInt(),
    flowingTop = 0xFF26180F.toInt(), flowingBottom = 0xFF4A2E1A.toInt(),
    alertTop = 0xFF231620.toInt(), alertBottom = 0xFF32202B.toInt(),
)
