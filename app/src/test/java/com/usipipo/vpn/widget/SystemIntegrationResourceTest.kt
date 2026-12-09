package com.usipipo.vpn.widget

import java.io.File
import javax.xml.parsers.DocumentBuilderFactory
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.w3c.dom.Document
import org.w3c.dom.Element
import org.w3c.dom.NodeList

class SystemIntegrationResourceTest {

    @Test
    fun `el layout compacto declara los ids del widget`() {
        val ids = layoutIds(WIDGET_LAYOUT_PATH)

        assertEquals(REQUIRED_WIDGET_IDS, ids)
    }

    @Test
    fun `el layout ancho declara los ids del widget`() {
        val ids = layoutIds(WIDGET_WIDE_LAYOUT_PATH)

        assertEquals(REQUIRED_WIDGET_IDS, ids)
    }

    @Test
    fun `los layouts del widget llenan el alto asignado sin estirar el estado`() {
        listOf(WIDGET_LAYOUT_PATH, WIDGET_WIDE_LAYOUT_PATH).forEach { path ->
            val root = layoutRoot(path)
            val status = root.getElementsByTagName("*").elements()
                .single { it.androidAttribute("id") == "@+id/widget_status" }

            assertEquals(
                "el layout $path no llena el alto que asigna el launcher",
                "match_parent",
                root.androidAttribute("layout_height"),
            )
            assertEquals(
                "la pastilla de estado de $path debe ajustar su contenido",
                "wrap_content",
                status.androidAttribute("layout_height"),
            )
        }
    }

    @Test
    fun `el alto minimo del widget cubre el diseno compacto`() {
        val provider = widgetProviderInfo()

        val minHeight = provider.androidAttribute("minHeight").toDp()

        assertTrue(
            "el layout compacto necesita ${COMPACT_LAYOUT_MIN_HEIGHT_DP} dp y minHeight es $minHeight dp",
            minHeight >= COMPACT_LAYOUT_MIN_HEIGHT_DP,
        )
    }

    @Test
    fun `el receptor del widget no atiende la accion privada del boton`() {
        val receiver = manifestReceiver()

        assertTrue(
            "la accion privada no puede vivir en un receptor exportado",
            ACTION_TOGGLE !in receiverActions(receiver),
        )
    }

    @Test
    fun `la accion privada vive en un receptor cerrado y sin filtro`() {
        val receiver = manifestReceiver(ACTION_RECEIVER_NAME)

        assertEquals(
            "el receptor de la accion debe estar cerrado a otras apps",
            "false",
            receiver.androidAttribute("exported"),
        )
        assertTrue(
            "sin intent-filter ninguna emision implicita puede alcanzarlo",
            receiver.getElementsByTagName("intent-filter").length == 0,
        )
    }

    @Test
    fun `el widget declara tamano por defecto de 2 celdas`() {
        val provider = widgetProviderInfo()
        assertEquals("2", provider.androidAttribute("targetCellWidth"))
        assertEquals("2", provider.androidAttribute("targetCellHeight"))
        assertEquals("110dp", provider.androidAttribute("minWidth"))
        assertEquals("110dp", provider.androidAttribute("minHeight"))
    }

    @Test
    fun `los metadatos del widget declaran su tamano y comportamiento`() {
        val provider = widgetProviderInfo()

        assertEquals("0", provider.androidAttribute("updatePeriodMillis"))
        assertEquals("horizontal|vertical", provider.androidAttribute("resizeMode"))
        assertEquals("home_screen", provider.androidAttribute("widgetCategory"))
        assertEquals("@layout/widget_usipipo", provider.androidAttribute("initialLayout"))
    }

    @Test
    fun `el manifiesto declara el receiver del widget`() {
        val receiver = manifestReceiver()

        assertEquals("true", receiver.androidAttribute("exported"))
    }

    @Test
    fun `el receiver del widget escucha las actualizaciones`() {
        val receiver = manifestReceiver()

        assertTrue(
            "el receiver no escucha $APPWIDGET_UPDATE_ACTION",
            APPWIDGET_UPDATE_ACTION in receiverActions(receiver),
        )
    }

    @Test
    fun `el receiver del widget declara los metadatos del proveedor`() {
        val receiver = manifestReceiver()

        assertEquals("@xml/usipipo_widget_info", receiverMetadata(receiver).androidAttribute("resource"))
    }

    @Test
    fun `el manifiesto declara el mosaico de ajustes rapidos`() {
        val service = manifestService(TILE_SERVICE_NAME)

        assertEquals(
            "el mosaico necesita el permiso de BIND_QUICK_SETTINGS_TILE",
            "android.permission.BIND_QUICK_SETTINGS_TILE",
            service.androidAttribute("permission"),
        )
        assertEquals(
            "el mosaico debe estar exportado para que el sistema lo use",
            "true",
            service.androidAttribute("exported"),
        )
        assertEquals(
            "el mosaico usa el escudo de la app",
            "@drawable/ic_shield_check",
            service.androidAttribute("icon"),
        )
        assertEquals(
            "el mosaico se etiqueta con el nombre de la app",
            "@string/app_name",
            service.androidAttribute("label"),
        )
    }

    @Test
    fun `el mosaico declara el filtro de accion QS_TILE`() {
        val service = manifestService(TILE_SERVICE_NAME)
        val filtros = service.getElementsByTagName("intent-filter")

        assertEquals(1, filtros.length)
        val filtro = filtros.item(0) as? Element ?: error("el mosaico no declara intent-filter")
        val acciones = filtro.childElements()
            .filter { it.tagName == "action" }
            .map { it.androidAttribute("name") }

        assertTrue(
            "falta la accion android.service.quicksettings.action.QS_TILE",
            "android.service.quicksettings.action.QS_TILE" in acciones,
        )
    }

    @Test
    fun `el manifiesto declara los metadatos del mosaico de escucha activa y conmutable`() {
        val service = manifestService(TILE_SERVICE_NAME)
        listOf(
            "android.service.quicksettings.ACTIVE_TILE",
            "android.service.quicksettings.TOGGLEABLE_TILE",
        ).forEach { nombre ->
            val meta = service.childElements().singleOrNull {
                it.tagName == "meta-data" && it.androidAttribute("name") == nombre
            } ?: throw AssertionError("falta el metadato $nombre")
            assertEquals("true", meta.androidAttribute("value"))
        }
    }

    @Test
    fun `el manifiesto declara los permisos del servicio en primer plano`() {
        val manifest = parse(File(MANIFEST_PATH))
        listOf(
            "android.permission.FOREGROUND_SERVICE",
            "android.permission.FOREGROUND_SERVICE_SPECIAL_USE",
        ).forEach { permiso ->
            assertTrue("falta el permiso $permiso en el manifiesto",
                manifest.getElementsByTagName("uses-permission").elements()
                    .any { it.androidAttribute("name") == permiso })
        }
    }

    @Test
    fun `el manifiesto declara el servicio en primer plano con tipo especial`() {
        val service = manifestService(TUNNEL_SERVICE_NAME)
        assertEquals("false", service.androidAttribute("exported"))
        assertEquals("specialUse", service.androidAttribute("foregroundServiceType"))
        val property = service.childElements().singleOrNull {
            it.tagName == "property" && it.androidAttribute("name") == "android.app.PROPERTY_SPECIAL_USE_FGS_SUBTYPE"
        } ?: throw AssertionError("falta la propiedad PROPERTY_SPECIAL_USE_FGS_SUBTYPE")
        assertTrue(
            "la propiedad PROPERTY_SPECIAL_USE_FGS_SUBTYPE debe justificar el uso",
            property.androidAttribute("value").isNotBlank(),
        )
    }

    @Test
    fun `el mosaico dibuja el escudo con el acento de cada estado`() {
        TILE_ICONS.forEach { (asset, accent) ->
            val strokes = parse(File("src/main/res/drawable/$asset.xml"))
                .getElementsByTagName("path")
                .elements()
                .map { it.androidAttribute("strokeColor") }

            assertTrue(
                "el icono $asset no se dibuja con $accent",
                strokes.isNotEmpty() && strokes.all { it == accent },
            )
        }
    }

    @Test
    fun `existen los recursos graficos del widget`() {
        WIDGET_ASSETS.forEach { asset ->
            val file = File("src/main/res/$asset.xml")
            assertTrue("no existe el recurso $asset", file.exists())
        }
    }

    @Test
    fun `el manifiesto declara la Activity de permiso VPN`() {
        val activity = manifestActivity()

        assertEquals("false", activity.androidAttribute("exported"))
        assertEquals("@style/Theme.Usipipo.Transparent", activity.androidAttribute("theme"))
    }

    @Test
    fun `la actividad de lanzamiento esta expuesta y la de la UI no`() {
        assertEquals("true", manifestActivity(LAUNCHER_ACTIVITY_NAME).androidAttribute("exported"))
        assertEquals("false", manifestActivity(MAIN_ACTIVITY_NAME).androidAttribute("exported"))
    }

    @Test
    fun `la actividad expuesta no lleva filtro que otro proceso pueda imitar`() {
        val launcher = manifestActivity(LAUNCHER_ACTIVITY_NAME)
        val filtros = launcher.getElementsByTagName("intent-filter")

        assertEquals(
            "la actividad expuesta solo debe tener el filtro de lanzador",
            1,
            filtros.length,
        )
        assertEquals("android.intent.action.MAIN", filtro(filtros, "action"))
        assertEquals("android.intent.category.LAUNCHER", filtro(filtros, "category"))
    }

    @Test
    fun `la actividad de la UI no es alcanzable desde fuera`() {
        assertEquals(
            "MainActivity no debe tener intent-filter: si lo tiene, otro proceso la alcanza",
            0,
            manifestActivity(MAIN_ACTIVITY_NAME).getElementsByTagName("intent-filter").length,
        )
    }

    /**
     * El cierre de verdad: que la actividad expuesta no mire el intent. Sin esto, el
     * manisfiesto podría volver a aceptar datos del llamante sin que ningún test de
     * manifiesto se queje, porque leer el intent es código, no declaración.
     *
     * La lista cubre todas las APIs de lectura del intent, no solo dos getters: si
     * alguien añade `intent.extras` o `getIntExtra`, la guarda tiene que fallar
     * nombrando la cadena que apareció, no pasar en verde en silencio.
     */
    @Test
    fun `la actividad expuesta no lee datos del intent`() {
        val codigo = File(LAUNCHER_ACTIVITY_PATH).readText()

        val prohibidos = listOf(
            "getStringExtra", "getBooleanExtra", "getIntExtra", "getLongExtra",
            "getParcelableExtra", "getStringArrayListExtra", "extras", "getIntent", "intent.",
        )

        prohibidos.forEach { prohibido ->
            assertFalse(
                "LauncherActivity es la única actividad alcanzable desde fuera: " +
                    "no puede leer datos del intent (aparece \"$prohibido\")",
                codigo.contains(prohibido),
            )
        }
    }

    /**
     * La actividad de lanzamiento vive ~100 ms y se ve en el arranque en frío: si no
     * consume la ventana completa, en API < 35 deja una franja sin pintar bajo las
     * barras del sistema. Es código, no declaración de manifiesto, así que se fija
     * leyendo el fuente (la compilación de CI confirma que la API existe).
     */
    @Test
    fun `la actividad de lanzamiento pinta edge a edge`() {
        val codigo = File(LAUNCHER_ACTIVITY_PATH).readText()

        assertTrue(
            "LauncherActivity debe consumir la ventana completa: enableEdgeToEdge()",
            codigo.contains("enableEdgeToEdge()"),
        )
    }

    @Test
    fun `el tema de la Activity de permiso VPN es transparente`() {
        val style = transparentStyle()

        assertEquals("true", style.itemValue("windowIsTranslucent"))
        assertEquals("@android:color/transparent", style.itemValue("windowBackground"))
    }

    private fun manifestActivity(): Element =
        parse(File(MANIFEST_PATH))
            .getElementsByTagName("activity")
            .elements()
            .singleOrNull { it.androidAttribute("name") == ACTIVITY_NAME }
            ?: throw AssertionError("no existe la Activity $ACTIVITY_NAME en el manifiesto")

    private fun manifestActivity(name: String): Element =
        parse(File(MANIFEST_PATH))
            .getElementsByTagName("activity")
            .elements()
            .singleOrNull { it.androidAttribute("name") == name }
            ?: throw AssertionError("no existe la Activity $name en el manifiesto")

    /** Valor del primer elemento `tag` dentro del único `intent-filter` de una actividad. */
    private fun filtro(filtros: NodeList, tag: String): String {
        val hijos = filtros.item(0).childNodes
        for (i in 0 until hijos.length) {
            val nodo = hijos.item(i)
            if (nodo is Element && nodo.tagName == tag) {
                return nodo.androidAttribute("name")
            }
        }
        throw AssertionError("el filtro no declara <$tag>")
    }

    private fun manifestReceiver(name: String = RECEIVER_NAME): Element =
        parse(File(MANIFEST_PATH))
            .getElementsByTagName("receiver")
            .elements()
            .singleOrNull { it.androidAttribute("name") == name }
            ?: throw AssertionError("no existe el receiver $name en el manifiesto")

    private fun manifestService(name: String): Element =
        parse(File(MANIFEST_PATH))
            .getElementsByTagName("service")
            .elements()
            .singleOrNull { it.androidAttribute("name") == name }
            ?: throw AssertionError("no existe el service $name en el manifiesto")

    private fun layoutIds(path: String): Set<String> =
        parse(File(path))
            .getElementsByTagName("*")
            .elements()
            .mapNotNull { it.androidAttribute("id").takeIf(String::isNotEmpty) }
            .map { it.substringAfterLast('/') }
            .toSet()

    private fun layoutRoot(path: String): Element = parse(File(path)).documentElement

    private fun String.toDp(): Int = removeSuffix("dp").toInt()

    private fun widgetProviderInfo(): Element = parse(File(WIDGET_INFO_PATH)).documentElement

    private fun receiverActions(receiver: Element): List<String> =
        receiver.childElements()
            .filter { it.tagName == "intent-filter" }
            .flatMap { it.childElements() }
            .filter { it.tagName == "action" }
            .map { it.androidAttribute("name") }

    private fun receiverMetadata(receiver: Element): Element =
        receiver.childElements()
            .singleOrNull {
                it.tagName == "meta-data" && it.androidAttribute("name") == PROVIDER_METADATA_NAME
            }
            ?: throw AssertionError("el receiver no declara los metadatos $PROVIDER_METADATA_NAME")

    private fun transparentStyle(): Element =
        parse(File(THEMES_PATH))
            .getElementsByTagName("style")
            .elements()
            .singleOrNull { it.getAttribute("name") == TRANSPARENT_THEME }
            ?: throw AssertionError("no existe el estilo $TRANSPARENT_THEME")

    private fun parse(file: File): Document {
        assertTrue("no existe el archivo de recursos ${file.path}", file.exists())
        return DocumentBuilderFactory.newInstance().apply { isNamespaceAware = true }
            .newDocumentBuilder()
            .parse(file)
    }

    private fun Element.androidAttribute(name: String): String = getAttributeNS(ANDROID_NAMESPACE, name)

    private fun Element.itemValue(name: String): String {
        val item = childElements()
            .singleOrNull { it.tagName == "item" && it.itemName() == name }
            ?: throw AssertionError("el estilo no declara el atributo $name")
        return item.textContent.trim()
    }

    /** El nombre de un item puede traer prefijo de namespace: "android:windowIsTranslucent". */
    private fun Element.itemName(): String = getAttribute("name").substringAfterLast(':')

    private fun Element.childElements(): List<Element> =
        (0 until childNodes.length)
            .map { childNodes.item(it) }
            .filterIsInstance<Element>()

    private fun NodeList.elements(): List<Element> =
        (0 until length)
            .map { item(it) }
            .filterIsInstance<Element>()

    private companion object {
        const val MANIFEST_PATH = "src/main/AndroidManifest.xml"
        const val LAUNCHER_ACTIVITY_PATH = "src/main/java/com/usipipo/vpn/LauncherActivity.kt"
        const val THEMES_PATH = "src/main/res/values/themes.xml"
        const val WIDGET_LAYOUT_PATH = "src/main/res/layout/widget_usipipo.xml"
        const val WIDGET_WIDE_LAYOUT_PATH = "src/main/res/layout/widget_usipipo_wide.xml"
        const val WIDGET_INFO_PATH = "src/main/res/xml/usipipo_widget_info.xml"

        /**
         * Alto que necesita el layout compacto vertical: padding 8+8, cabecera 20,
         * margen 4, botón 40, margen 2, perfil 15 (13 sp) y país 13 (11 sp).
         */
        const val COMPACT_LAYOUT_MIN_HEIGHT_DP: Int = 106
        const val ACTIVITY_NAME = ".widget.VpnPermissionActivity"
        const val MAIN_ACTIVITY_NAME = ".MainActivity"
        const val LAUNCHER_ACTIVITY_NAME = ".LauncherActivity"
        const val RECEIVER_NAME = ".widget.UsipipoWidgetProvider"
        const val ACTION_RECEIVER_NAME = ".widget.UsipipoWidgetActionReceiver"
        const val TILE_SERVICE_NAME = ".widget.UsipipoTileService"
        const val TUNNEL_SERVICE_NAME = ".tunnel.TunnelForegroundService"
        const val TRANSPARENT_THEME = "Theme.Usipipo.Transparent"
        const val APPWIDGET_UPDATE_ACTION = "android.appwidget.action.APPWIDGET_UPDATE"
        const val ACTION_TOGGLE = "com.usipipo.vpn.widget.action.TOGGLE"
        const val PROVIDER_METADATA_NAME = "android.appwidget.provider"
        const val ANDROID_NAMESPACE = "http://schemas.android.com/apk/res/android"

        val REQUIRED_WIDGET_IDS: Set<String> = setOf(
            "widget_root",
            "widget_logo",
            "widget_status",
            "widget_action",
            "widget_progress",
            "widget_profile_name",
            "widget_country",
        )

        val WIDGET_ASSETS: List<String> = listOf(
            "drawable/widget_bg_disconnected",
            "drawable/widget_bg_connected",
            "drawable/widget_bg_failed",
            "drawable/widget_button_disconnected",
            "drawable/widget_button_connected",
            "drawable/widget_button_failed",
            "drawable/ic_widget_power",
            "drawable/ic_widget_power_failed",
            "drawable/ic_widget_add",
            "drawable/ic_widget_shield_check",
        )

        /**
         * El mosaico no tiene API de color: cada estado usa el escudo de la app dibujado con
         * su acento.
         */
        val TILE_ICONS: Map<String, String> = mapOf(
            "ic_tile_shield_disconnected" to "@color/widget_accent_disconnected",
            "ic_tile_shield_connected" to "@color/widget_accent_connected",
            "ic_tile_shield_failed" to "@color/widget_accent_failed",
        )
    }
}
