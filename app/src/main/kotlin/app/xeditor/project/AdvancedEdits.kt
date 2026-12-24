package app.xeditor.project

import org.json.JSONArray
import org.json.JSONObject

/**
 * Overrides the editor has no dedicated screen for: any value or picture, in any
 * component, by resource name. Stored in the edits map as JSON lists so presets
 * and reset handle them like everything else.
 */
object AdvancedEdits {
    const val VALUES_KEY = "adv.values"
    const val PICTURES_KEY = "adv.pictures"

    data class Value(val component: String, val type: String, val name: String, val value: String)
    data class Picture(val component: String, val name: String, val imageKey: String)

    fun values(edits: Map<String, String>): List<Value> = parse(edits[VALUES_KEY]) {
        Value(it.getString("c"), it.getString("t"), it.getString("n"), it.getString("v"))
    }

    fun pictures(edits: Map<String, String>): List<Picture> = parse(edits[PICTURES_KEY]) {
        Picture(it.getString("c"), it.getString("n"), it.getString("k"))
    }

    fun encodeValues(list: List<Value>): String? = list.takeIf { it.isNotEmpty() }?.let {
        JSONArray(it.map { v -> JSONObject().put("c", v.component).put("t", v.type).put("n", v.name).put("v", v.value) }).toString()
    }

    fun encodePictures(list: List<Picture>): String? = list.takeIf { it.isNotEmpty() }?.let {
        JSONArray(it.map { p -> JSONObject().put("c", p.component).put("n", p.name).put("k", p.imageKey) }).toString()
    }

    private fun <T> parse(json: String?, f: (JSONObject) -> T): List<T> =
        runCatching { JSONArray(json ?: return emptyList()).let { a -> (0 until a.length()).map { f(a.getJSONObject(it)) } } }
            .getOrDefault(emptyList())

    /** Components worth suggesting in the Advanced editor, with what they theme. */
    val COMPONENTS = listOf(
        Comp.SYSUI to "状态栏、通知与快捷设置",
        Comp.PLUGIN to "控制中心、音量面板",
        Comp.HOME to "MIUI 桌面",
        Comp.POCO_HOME to "POCO 桌面",
        Comp.FRAMEWORK to "Android 系统（framework-res）",
        "framework-miui-res" to "MIUI 系统资源",
        Comp.SETTINGS to "设置应用",
        Comp.CONTACTS to "联系人与拨号",
        Comp.MMS to "信息",
        "com.miui.securitycenter" to "安全应用",
        "com.android.thememanager" to "主题应用",
        Comp.ICONS to "图标",
    )
}
