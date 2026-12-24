package app.xeditor.project

import android.content.Context
import java.io.File
import java.io.FileOutputStream
import java.io.InputStream
import java.util.zip.ZipInputStream

data class ThemeMeta(
    val title: String = "我的主题",
    val author: String = "我",
    val designer: String = "我",
    val version: String = "1.0",
    val description: String = "使用小米编辑器制作",
    val uiVersion: String = "10",
)

data class ThemeComponent(
    val name: String,
    val label: String,
    val sizeBytes: Long,
    val fileCount: Int,
)

/**
 * The theme being edited, kept unpacked on disk so every edit is a plain file
 * write and components we don't understand pass through untouched.
 *
 * An .mtz is a zip whose top-level entries are "components":
 *   description.xml, wallpaper/, fonts/, boots/, preview/, and nested zips named
 *   after the app they theme (icons, lockscreen, com.android.systemui, …).
 */
class ThemeProject(context: Context) {
    val dir = File(context.filesDir, "project")

    val exists: Boolean get() = File(dir, DESCRIPTION).exists()

    fun file(path: String): File = File(dir, path)

    fun newBlank(meta: ThemeMeta = ThemeMeta()) {
        dir.deleteRecursively()
        dir.mkdirs()
        writeMeta(meta)
    }

    fun importMtz(input: InputStream) {
        val staging = File(dir.parentFile, "project_import").apply { deleteRecursively(); mkdirs() }
        val root = staging.canonicalPath + File.separator
        ZipInputStream(input.buffered()).use { zis ->
            while (true) {
                val e = zis.nextEntry ?: break
                val target = File(staging, e.name)
                if (!target.canonicalPath.startsWith(root)) continue // zip-slip guard
                if (e.isDirectory) {
                    target.mkdirs()
                } else {
                    target.parentFile?.mkdirs()
                    FileOutputStream(target).use { zis.copyTo(it) }
                }
            }
        }
        if (!File(staging, DESCRIPTION).exists()) {
            staging.deleteRecursively()
            error("这不像一个主题——缺少 description.xml")
        }
        dir.deleteRecursively()
        staging.renameTo(dir)
    }

    fun write(path: String, input: InputStream) {
        val f = file(path)
        f.parentFile?.mkdirs()
        FileOutputStream(f).use { input.copyTo(it) }
    }

    fun write(path: String, bytes: ByteArray) {
        val f = file(path)
        f.parentFile?.mkdirs()
        f.writeBytes(bytes)
    }

    fun remove(path: String) {
        val f = file(path)
        if (f.isDirectory) f.deleteRecursively() else f.delete()
        // Drop now-empty component folders.
        var parent = f.parentFile
        while (parent != null && parent != dir && parent.list()?.isEmpty() == true) {
            parent.delete()
            parent = parent.parentFile
        }
    }

    fun components(): List<ThemeComponent> {
        val children = dir.listFiles().orEmpty().filter { it.name != DESCRIPTION }
        return children.map { f ->
            val files = if (f.isDirectory) f.walkTopDown().filter { it.isFile }.toList() else listOf(f)
            ThemeComponent(
                name = f.name,
                label = labelFor(f.name),
                sizeBytes = files.sumOf { it.length() },
                fileCount = files.size,
            )
        }.sortedWith(compareBy({ order(it.name) }, { it.label.lowercase() }))
    }

    /** Replaces a theme sound, keeping the source's audio format. */
    fun setSound(kind: String, input: java.io.InputStream, extension: String) {
        soundFile(dir, kind)?.delete()
        write("ringtones/$kind.${extension.lowercase().ifEmpty { "mp3" }}", input)
    }

    fun removeSound(kind: String) {
        soundFile(dir, kind)?.let { remove(it.relativeTo(dir).invariantSeparatorsPath) }
    }

    /** Copies the chosen top-level components of another .mtz into this theme. */
    fun copyComponents(other: java.util.zip.ZipFile, names: Set<String>) {
        val root = dir.canonicalPath + File.separator
        names.forEach { remove(it) }
        for (e in other.entries().toList()) {
            if (e.isDirectory || e.name.substringBefore('/') !in names) continue
            val target = File(dir, e.name)
            if (!target.canonicalPath.startsWith(root)) continue // zip-slip guard
            target.parentFile?.mkdirs()
            other.getInputStream(e).use { input -> FileOutputStream(target).use { input.copyTo(it) } }
        }
    }

    fun readMeta(): ThemeMeta {
        val xml = file(DESCRIPTION).takeIf { it.exists() }?.readText() ?: return ThemeMeta()
        val d = ThemeMeta()
        return ThemeMeta(
            title = tag(xml, "title") ?: d.title,
            author = tag(xml, "author") ?: d.author,
            designer = tag(xml, "designer") ?: tag(xml, "author") ?: d.designer,
            version = tag(xml, "version") ?: d.version,
            description = tag(xml, "description") ?: d.description,
            uiVersion = tag(xml, "uiVersion") ?: d.uiVersion,
        )
    }

    /**
     * Updates the fields we edit in place so anything else an imported theme
     * carries (platform, locale titles, ui version, …) survives.
     */
    fun writeMeta(meta: ThemeMeta) {
        val f = file(DESCRIPTION)
        var xml = f.takeIf { it.exists() }?.readText()?.takeIf { "</theme>" in it } ?: DEFAULT_DESCRIPTION
        for ((name, value) in listOf(
            "title" to meta.title,
            "designer" to meta.designer,
            "author" to meta.author,
            "version" to meta.version,
            "description" to meta.description,
            "uiVersion" to meta.uiVersion,
        )) {
            val re = Regex("<$name>.*?</$name>", RegexOption.DOT_MATCHES_ALL)
            val replacement = "<$name>${escape(value)}</$name>"
            xml = if (re.containsMatchIn(xml)) {
                re.replaceFirst(xml, Regex.escapeReplacement(replacement))
            } else {
                xml.replace("</theme>", "    $replacement\n</theme>")
            }
        }
        f.parentFile?.mkdirs()
        f.writeText(xml)
    }

    companion object {
        const val DESCRIPTION = "description.xml"
        const val WALLPAPER = "wallpaper/default_wallpaper.jpg"
        const val LOCK_WALLPAPER = "wallpaper/default_lock_wallpaper.jpg"
        const val ICONS = "icons"
        const val BOOT_ANIMATION = "boots/bootanimation.zip"
        const val BOOT_AUDIO = "boots/bootaudio.mp3"

        /** Theme sounds: kind -> file stem in `ringtones/` (extension kept from the source). */
        val SOUNDS = linkedMapOf("ringtone" to "铃声", "notification" to "通知音", "alarm" to "闹钟音")

        fun soundFile(dir: File, kind: String): File? =
            File(dir, "ringtones").listFiles().orEmpty().firstOrNull { it.nameWithoutExtension == kind }

        /** MIUI reads Roboto-Regular; MIUI 12–14 MiLanProVF; HyperOS MiSansVF. */
        val FONT_FILES = listOf("fonts/Roboto-Regular.ttf", "fonts/MiLanProVF.ttf", "fonts/MiSansVF.ttf")

        private val DEFAULT_DESCRIPTION = """
            <?xml version="1.0" encoding="utf-8"?>
            <theme>
                <title>我的主题</title>
                <designer>我</designer>
                <author>我</author>
                <version>1.0</version>
                <uiVersion>10</uiVersion>
                <platform>2</platform>
                <description>使用小米编辑器制作</description>
            </theme>
        """.trimIndent() + "\n"

        private val LABELS = mapOf(
            "wallpaper" to "壁纸",
            "icons" to "应用图标",
            "fonts" to "字体",
            "boots" to "开机动画",
            "lockscreen" to "锁屏",
            "preview" to "预览图片",
            "com.android.systemui" to "状态栏与控制中心",
            "com.miui.home" to "主屏幕",
            "com.mi.android.globallauncher" to "主屏幕（POCO 桌面）",
            "miui.systemui.plugin" to "控制中心与音量",
            "framework-res" to "系统颜色（Android）",
            "framework-miui-res" to "系统颜色（MIUI）",
            "com.android.contacts" to "联系人与拨号",
            "com.android.mms" to "信息",
            "com.android.settings" to "设置",
            "com.miui.securitycenter" to "安全",
            "com.android.thememanager" to "主题应用",
            "ringtones" to "铃声",
            "audios" to "声音",
            "ringtones" to "铃声、通知音与闹钟音",
            "powermenu" to "电源菜单",
            "keyguardmusicview" to "锁屏音乐播放器",
            "fonts_fallback" to "后备字体",
            "alarmscreen" to "闹钟界面",
            "aod" to "息屏显示",
            "lockstyle" to "锁屏样式",
            "miwallpaper" to "超级壁纸",
            "bootanimation" to "开机动画",
        )

        private val ORDER = listOf("wallpaper", "icons", "fonts", "boots", "lockscreen")

        fun labelFor(name: String): String = LABELS[name] ?: when {
            name.startsWith("clock_") -> "时钟小组件（$name）"
            name.startsWith("photoframe_") -> "相框小组件（$name）"
            else -> name
        }

        private fun order(name: String): Int = ORDER.indexOf(name).let { if (it < 0) ORDER.size else it }

        private fun tag(xml: String, name: String): String? =
            Regex("<$name>(.*?)</$name>", RegexOption.DOT_MATCHES_ALL).find(xml)
                ?.groupValues?.get(1)?.trim()?.let(::unescape)

        private fun escape(s: String) = s
            .replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;")

        private fun unescape(s: String) = s
            .replace("&lt;", "<").replace("&gt;", ">").replace("&quot;", "\"").replace("&amp;", "&")
    }
}
