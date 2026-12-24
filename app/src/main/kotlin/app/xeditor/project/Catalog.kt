package app.xeditor.project

/**
 * Everything the editor can change, and which theme resources each change lands in.
 *
 * Resource names were checked against HyperOS 3 system apps (MiuiSystemUI,
 * MIUISystemUIPlugin, the POCO/MIUI launcher, framework-res). Some items also list
 * names used by older MIUI builds; a name the phone doesn't have is simply ignored
 * by the theme engine, so listing extras only widens compatibility.
 */
object Comp {
    const val SYSUI = "com.android.systemui"
    const val PLUGIN = "miui.systemui.plugin"
    const val HOME = "com.miui.home"
    const val POCO_HOME = "com.mi.android.globallauncher"
    const val FRAMEWORK = "framework-res"
    const val MMS = "com.android.mms"
    const val SETTINGS = "com.android.settings"
    const val CONTACTS = "com.android.contacts"
    const val ICONS = "icons"
}

enum class ValueType(val tag: String) { COLOR("color"), DIMEN("dimen"), INTEGER("integer"), BOOL("bool"), STRING("string") }

data class ResTarget(val component: String, val name: String)

sealed class Item {
    abstract val id: String
    abstract val label: String
}

data class ColorItem(override val id: String, override val label: String, val targets: List<ResTarget>) : Item()

data class NumberItem(
    override val id: String,
    override val label: String,
    val type: ValueType,
    val targets: List<ResTarget>,
    val min: Int,
    val max: Int,
    val default: Int,
    val unit: String,
) : Item()

data class ImageItem(
    override val id: String,
    override val label: String,
    val targets: List<ResTarget>,
    /** Longest side the picked picture is scaled down to. */
    val maxPx: Int = 1440,
) : Item()

data class Group(val title: String?, val items: List<Item>)

data class Surface(val id: String, val title: String, val hint: String?, val groups: List<Group>) {
    val items: List<Item> get() = groups.flatMap { it.items }
}

private fun t(component: String, vararg names: String) = names.map { ResTarget(component, it) }
private fun launcher(vararg names: String) = t(Comp.HOME, *names) + t(Comp.POCO_HOME, *names)

object Catalog {
    const val FINGER_ICON = "finger.icon"

    val palette = Surface(
        "palette", "主题调色板",
        "五种颜色可一次性重新绘制整个主题。在其他颜色页面中设置的任何颜色都优先于这些颜色。",
        listOf(
            Group(
                "调色板",
                listOf(
                    ColorItem(
                        "palette.accent", "强调色",
                        t(Comp.PLUGIN, "qs_icon_enabled_color", "miui_volume_color_accent", "qs_auto_brightness_icon_enabled_color") +
                            t(Comp.SYSUI, "brightness_window_slider_progress_color"),
                    ),
                    ColorItem(
                        "palette.surface", "面板与卡片",
                        t(Comp.SYSUI, "qs_panel_background_color", "notification_heads_up_bg_color") +
                            t(Comp.PLUGIN, "miui_volume_bg_color", "miui_volume_expand_background") +
                            launcher("recent_menu_bg_color"),
                    ),
                    ColorItem(
                        "palette.surfaceVariant", "按钮与标签",
                        t(Comp.PLUGIN, "miui_volume_bg_color_collapse", "miui_volume_ringer_btn_bg_color") +
                            t(Comp.SYSUI, "brightness_window_slider_progress_bg_color"),
                    ),
                    ColorItem(
                        "palette.text", "文字与图标",
                        t(Comp.SYSUI, "qs_tile_label_text_color", "notification_primary_text_color_light") +
                            t(Comp.PLUGIN, "qs_card_primary_text_enabled_color", "miui_volume_tint_light") +
                            t(Comp.FRAMEWORK, "statusbar_content_title"),
                    ),
                    ColorItem(
                        "palette.secondaryText", "次要文字",
                        t(Comp.SYSUI, "notification_time_color", "qs_footer_data_usage_text_color", "notification_secondary_text_color_light") +
                            t(Comp.PLUGIN, "qs_card_primary_text_disabled_color", "qs_icon_disabled_color") +
                            t(Comp.FRAMEWORK, "statusbar_content"),
                    ),
                ),
            ),
        ),
    )

    val systemColours = Surface(
        "syscolors", "系统颜色",
        "只更改你选取的颜色。未作更改的颜色将保留主题原有的色彩。",
        listOf(
            Group(
                "状态栏与通知",
                listOf(
                    ColorItem("sys.sbText", "状态栏文字与时钟", t(Comp.SYSUI, "status_bar_textColor", "status_bar_clock_color")),
                    ColorItem("sys.sbTextDark", "浅色壁纸上的状态栏文字", t(Comp.SYSUI, "status_bar_textColor_darkmode")),
                    ColorItem("sys.notifTitle", "通知标题", t(Comp.FRAMEWORK, "statusbar_content_title") + t(Comp.SYSUI, "notification_primary_text_color_light")),
                    ColorItem("sys.notifText", "通知正文", t(Comp.FRAMEWORK, "statusbar_content") + t(Comp.SYSUI, "notification_secondary_text_color_light")),
                    ColorItem("sys.notifTime", "通知时间", t(Comp.SYSUI, "notification_time_color")),
                    ColorItem("sys.notifAction", "通知按钮", t(Comp.SYSUI, "notification_action_text_color", "notification_action_button_text_color")),
                    ColorItem("sys.headsUp", "弹窗通知背景", t(Comp.SYSUI, "notification_heads_up_bg_color")),
                ),
            ),
            Group(
                "快捷设置与控制中心",
                listOf(
                    ColorItem("sys.qsPanel", "面板背景", t(Comp.SYSUI, "qs_panel_background_color")),
                    ColorItem("sys.qsLabel", "快捷开关标签", t(Comp.SYSUI, "qs_tile_label_text_color")),
                    ColorItem("sys.qsDots", "页面指示点", t(Comp.SYSUI, "qs_page_indicator_dot_color")),
                    ColorItem("sys.qsData", "流量用量文字", t(Comp.SYSUI, "qs_footer_data_usage_text_color")),
                    ColorItem("sys.ccIconOn", "控制中心图标（开启）", t(Comp.PLUGIN, "qs_icon_enabled_color")),
                    ColorItem("sys.ccIconOff", "控制中心图标（关闭）", t(Comp.PLUGIN, "qs_icon_disabled_color")),
                    ColorItem("sys.ccTextOn", "控制中心卡片文字（开启）", t(Comp.PLUGIN, "qs_card_primary_text_enabled_color")),
                    ColorItem("sys.ccTextOff", "控制中心卡片文字（关闭）", t(Comp.PLUGIN, "qs_card_primary_text_disabled_color")),
                ),
            ),
            Group(
                "亮度滑块",
                listOf(
                    ColorItem("sys.brTrack", "轨道", t(Comp.SYSUI, "brightness_window_slider_progress_bg_color") + t(Comp.PLUGIN, "brightness_window_slider_progress_bg_color")),
                    ColorItem("sys.brFill", "填充", t(Comp.SYSUI, "brightness_window_slider_progress_color") + t(Comp.PLUGIN, "brightness_window_slider_progress_color")),
                    ColorItem("sys.brIcon", "图标", t(Comp.SYSUI, "toggle_slider_brightness_icon_color", "brightness_window_icon_color") + t(Comp.PLUGIN, "toggle_slider_brightness_icon_color")),
                ),
            ),
        ),
    )

    val volume = Surface(
        "volume", "音量面板",
        "只更改你选取的颜色。",
        listOf(
            Group(
                "面板",
                listOf(
                    ColorItem("vol.bg", "对话框背景", t(Comp.PLUGIN, "miui_volume_bg_color")),
                    ColorItem("vol.bgCollapsed", "收起时背景", t(Comp.PLUGIN, "miui_volume_bg_color_collapse")),
                    ColorItem("vol.expanded", "展开的面板", t(Comp.PLUGIN, "miui_volume_expand_background")),
                ),
            ),
            Group(
                "滑块",
                listOf(
                    ColorItem("vol.fill", "滑块填充", t(Comp.PLUGIN, "miui_volume_color_accent")),
                    ColorItem("vol.disabled", "禁用的滑块", t(Comp.PLUGIN, "miui_volume_disabled_color")),
                ),
            ),
            Group(
                "按钮与图标",
                listOf(
                    ColorItem("vol.selected", "选中的按钮", t(Comp.PLUGIN, "miui_volume_ringer_btn_bg_color", "vp_o3_volume_color_btn_selected", "miui_volume_color_btn_seleted")),
                    ColorItem("vol.expandBtn", "展开按钮", t(Comp.PLUGIN, "miui_volume_expand_button_color")),
                    ColorItem("vol.tintLight", "图标着色（浅色）", t(Comp.PLUGIN, "miui_volume_tint_light")),
                    ColorItem("vol.tintDark", "图标着色（深色）", t(Comp.PLUGIN, "miui_volume_tint_dark")),
                ),
            ),
        ),
    )

    private val handleTargets = listOf(Comp.SYSUI, Comp.PLUGIN, Comp.HOME, Comp.POCO_HOME)

    val navBar = Surface(
        "navbar", "导航栏",
        "按钮图片适用于三键导航；手势提示条颜色适用于手势导航。",
        listOf(
            Group(
                "按钮",
                listOf(
                    ImageItem("nav.back", "返回（浅色背景）", t(Comp.SYSUI, "ic_sysbar_back_darkmode"), 192),
                    ImageItem("nav.backDark", "返回（深色背景）", t(Comp.SYSUI, "ic_sysbar_back"), 192),
                    ImageItem("nav.home", "主屏幕（浅色背景）", t(Comp.SYSUI, "ic_sysbar_home_darkmode"), 192),
                    ImageItem("nav.homeDark", "主屏幕（深色背景）", t(Comp.SYSUI, "ic_sysbar_home"), 192),
                    ImageItem("nav.recent", "最近任务（浅色背景）", t(Comp.SYSUI, "ic_sysbar_recent_darkmode"), 192),
                    ImageItem("nav.recentDark", "最近任务（深色背景）", t(Comp.SYSUI, "ic_sysbar_recent"), 192),
                ),
            ),
            Group(
                "手势提示条",
                listOf(
                    ColorItem("nav.handleOnLight", "浅色内容上的提示条", handleTargets.map { ResTarget(it, "navigation_bar_home_handle_dark_color") }),
                    ColorItem("nav.handleOnDark", "深色内容上的提示条", handleTargets.map { ResTarget(it, "navigation_bar_home_handle_light_color") }),
                ),
            ),
        ),
    )

    val launcher = Surface(
        "launcher", "桌面", null,
        listOf(
            Group(
                "背景",
                listOf(
                    ImageItem("home.folderBg", "文件夹背景", launcher("folder_background")),
                    ImageItem("home.searchBg", "搜索栏背景", launcher("bg_search_bar_light"), 1080),
                    ImageItem("home.recentsMenuBg", "最近任务菜单背景", launcher("recent_menu_bg"), 1080),
                ),
            ),
            Group(
                "桌面颜色",
                listOf(
                    ColorItem("home.searchBgLight", "搜索栏背景（浅色）", launcher("search_bar_bg_color_light")),
                    ColorItem("home.searchBgDark", "搜索栏背景（深色）", launcher("search_bar_bg_color_dark")),
                    ColorItem("home.searchStrokeLight", "搜索栏轮廓（浅色）", launcher("search_bar_stroke_color_light")),
                    ColorItem("home.searchStrokeDark", "搜索栏轮廓（深色）", launcher("search_bar_stroke_color_dark")),
                    ColorItem("home.recentsMenu", "最近任务菜单背景", launcher("recent_menu_bg_color")),
                    ColorItem("home.memory", "内存信息文字", launcher("txt_memory_info_color")),
                ),
            ),
            Group(
                "网格与布局",
                listOf(
                    NumberItem("grid.columns", "主屏幕列数", ValueType.INTEGER, launcher("config_cell_count_x"), 3, 6, 4, ""),
                    NumberItem("grid.rows", "主屏幕行数", ValueType.INTEGER, launcher("config_cell_count_y"), 4, 8, 6, ""),
                    NumberItem("grid.dock", "停靠栏高度", ValueType.DIMEN, launcher("hotseats_height"), 60, 140, 96, "dp"),
                ),
            ),
        ),
    )

    val notifications = Surface(
        "notifications", "通知栏",
        "开关图标最适合使用透明背景的白色 PNG；系统会为其着色。",
        listOf(
            Group(
                "背景",
                listOf(ImageItem("notif.panelBg", "通知栏背景", t(Comp.SYSUI, "notification_panel_window_bg"))),
            ),
            Group(
                "快捷面板图标",
                TOGGLES.flatMap { (key, label) ->
                    listOf(
                        ImageItem("toggle.$key.on", "$label（开启）", t(Comp.PLUGIN, "ic_cc_qs_${key}_on") + t(Comp.SYSUI, "ic_cc_qs_${key}_on"), 192),
                        ImageItem("toggle.$key.off", "$label（关闭）", t(Comp.PLUGIN, "ic_cc_qs_${key}_off") + t(Comp.SYSUI, "ic_cc_qs_${key}_off"), 192),
                    )
                },
            ),
        ),
    )

    val recents = Surface(
        "recents", "最近任务背景", null,
        listOf(Group(null, listOf(ImageItem("recents.bg", "最近任务背景", launcher("recents_background", "recent_task_bg"))))),
    )

    val apps = Surface(
        "apps", "应用",
        "联系人、拨号和信息的项目仅影响小米自家版本的相关应用。",
        listOf(
            Group(
                "设置",
                listOf(
                    ImageItem("app.settingsBg", "设置背景", t(Comp.SETTINGS, "miuix_appcompat_settings_window_bg_light", "settings_window_bg_light")),
                    ImageItem("app.settingsBgDark", "设置背景（深色模式）", t(Comp.SETTINGS, "miuix_appcompat_settings_window_bg_dark")),
                ),
            ),
            Group(
                "信息",
                listOf(
                    ColorItem("app.mmsBg", "会话背景", t(Comp.MMS, "conversation_bg")),
                    ColorItem("app.mmsBar", "会话顶部栏", t(Comp.MMS, "conversation_actionbar_bg")),
                ),
            ),
            Group(
                "联系人与拨号",
                listOf(
                    ImageItem("app.callBtn", "通话按钮背景", t(Comp.CONTACTS, "dialer_btn_call_bg"), 480),
                    ImageItem("app.incallBg", "通话中背景", t(Comp.CONTACTS, "incall_bg", "ic_incall_bg")),
                    ImageItem("app.dialpadBg", "拨号盘背景", t(Comp.CONTACTS, "dialpad_bg", "fragment_dialpad_bg")),
                    ColorItem("app.missedCall", "未接来电文字", t(Comp.CONTACTS, "missed_call_text_color", "call_log_missed_call_text_color")),
                ),
            ),
        ),
    )

    val fingerprint = Surface(
        "fingerprint", "指纹",
        "仅在配备屏下指纹传感器的手机上显示。",
        listOf(
            Group(
                null,
                listOf(ImageItem(FINGER_ICON, "指纹图标", t(Comp.SYSUI, "finger_circle_image_normal", "finger_circle_image_light", "finger_circle_image_aod"), 480)),
            ),
        ),
    )

    /** Screens driven entirely by this catalog. */
    val genericSurfaces = listOf(palette, systemColours, volume, navBar, launcher, notifications, recents, apps, fingerprint)

    fun surface(id: String) = genericSurfaces.first { it.id == id }

    val hideItems = listOf(
        HideItem("hide.notifBg", "通知栏背景", images = t(Comp.SYSUI, "notification_panel_window_bg")),
        HideItem("hide.brightnessIcons", "亮度滑块两端图标", images = t(Comp.SYSUI, "ic_brightness_slider_animate_icon") + t(Comp.PLUGIN, "ic_brightness_slider_animate_icon")),
        HideItem("hide.searchBar", "主屏幕搜索栏", images = launcher("bg_search_bar_light")),
        HideItem("hide.fingerIcon", "指纹图标", images = t(Comp.SYSUI, "finger_circle_image_normal", "finger_circle_image_light", "finger_circle_image_aod")),
        HideItem("hide.handle", "手势提示条", colors = handleTargets.flatMap {
            listOf(ResTarget(it, "navigation_bar_home_handle_dark_color"), ResTarget(it, "navigation_bar_home_handle_light_color"))
        }),
    )

    const val FINGER_FRAMES = 24
    val fingerStyles = listOf("a", "b", "c", "d", "e", "f")
}

data class HideItem(
    val id: String,
    val label: String,
    val images: List<ResTarget> = emptyList(),
    val colors: List<ResTarget> = emptyList(),
)

val TOGGLES = listOf(
    "wifi" to "Wi-Fi", "bluetooth" to "蓝牙", "cellular" to "移动数据", "airplane" to "飞行模式",
    "flashlight" to "手电筒", "rotation_lock" to "方向锁定", "location" to "位置", "gps" to "GPS",
    "hotspot" to "热点", "nfc" to "NFC", "mute" to "静音", "vibrate" to "振动", "quiet" to "勿扰模式",
    "night_mode" to "深色模式", "paper_mode" to "阅读模式", "power_save" to "省电模式",
    "auto_brightness" to "自动亮度", "drive_mode" to "驾驶模式", "sync" to "同步",
)
