package app.xeditor.ui

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Apps
import androidx.compose.material.icons.outlined.Brush
import androidx.compose.material.icons.outlined.Code
import androidx.compose.material.icons.outlined.Contrast
import androidx.compose.material.icons.outlined.Layers
import androidx.compose.material.icons.outlined.MusicNote
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Fingerprint
import androidx.compose.material.icons.outlined.FolderOpen
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.outlined.MoreVert
import androidx.compose.material.icons.outlined.Navigation
import androidx.compose.material.icons.outlined.NoteAdd
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.PhotoLibrary
import androidx.compose.material.icons.outlined.PlayCircle
import androidx.compose.material.icons.outlined.SettingsSuggest
import androidx.compose.material.icons.outlined.SignalCellularAlt
import androidx.compose.material.icons.outlined.TextFields
import androidx.compose.material.icons.outlined.ViewCarousel
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material.icons.outlined.VolumeUp
import androidx.compose.material.icons.outlined.Wallpaper
import androidx.compose.material.icons.outlined.Widgets
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import app.xeditor.project.Catalog
import app.xeditor.util.formatSize

private enum class Page(val title: String, val icon: ImageVector, val surface: String?) {
    WALLPAPER("壁纸与锁屏", Icons.Outlined.Wallpaper, null),
    ICONS("应用图标", Icons.Outlined.Apps, "应用图标"),
    LAUNCHER("桌面", Icons.Outlined.Home, "桌面"),
    RECENTS("最近任务背景", Icons.Outlined.ViewCarousel, "最近任务背景"),
    PALETTE("主题调色板", Icons.Outlined.Palette, "主题调色板"),
    STATUS("状态栏", Icons.Outlined.SignalCellularAlt, "状态栏"),
    NOTIFICATIONS("通知栏", Icons.Outlined.Notifications, "通知栏"),
    SYSCOLORS("系统颜色", Icons.Outlined.Contrast, "系统颜色"),
    VOLUME("音量面板", Icons.Outlined.VolumeUp, "音量面板"),
    NAVBAR("导航栏", Icons.Outlined.Navigation, "导航栏"),
    FINGERPRINT("指纹", Icons.Outlined.Fingerprint, "指纹"),
    HIDE("隐藏元素", Icons.Outlined.VisibilityOff, "隐藏元素"),
    FONTS("字体", Icons.Outlined.TextFields, null),
    APPS("应用", Icons.Outlined.Widgets, "应用"),
    SOUNDS("声音", Icons.Outlined.MusicNote, null),
    BOOT("开机动画", Icons.Outlined.PlayCircle, null),
    DESCRIPTION("描述", Icons.Outlined.Description, null),
    PREVIEW_ALL("预览主题", Icons.Outlined.Visibility, null),
    PREVIEW("预览图片", Icons.Outlined.PhotoLibrary, null),
    PRESETS("预设与重置", Icons.Outlined.SettingsSuggest, null),
    CONTENTS("主题全部内容", Icons.Outlined.Inventory2, null),
    MIX("混搭", Icons.Outlined.Layers, null),
    ADVANCED("高级", Icons.Outlined.Code, "高级"),
}

private val SECTIONS = listOf(
    "主屏幕与锁屏" to listOf(Page.WALLPAPER, Page.ICONS, Page.LAUNCHER, Page.RECENTS),
    "系统界面" to listOf(Page.PALETTE, Page.STATUS, Page.NOTIFICATIONS, Page.SYSCOLORS, Page.VOLUME, Page.NAVBAR, Page.FINGERPRINT, Page.HIDE),
    "应用、字体、声音与开机" to listOf(Page.FONTS, Page.APPS, Page.SOUNDS, Page.BOOT),
    "主题详情" to listOf(Page.PREVIEW_ALL, Page.DESCRIPTION, Page.PREVIEW, Page.PRESETS, Page.CONTENTS, Page.MIX, Page.ADVANCED),
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditorScreen(
    onOpenIcons: () -> Unit,
    onOpenBootAnimation: () -> Unit,
    vm: EditorViewModel = viewModel(),
) {
    val state by vm.state.collectAsState()
    val ctx = LocalContext.current
    var page by rememberSaveable { mutableStateOf<Page?>(null) }
    val back = { page = null }

    when (page) {
        Page.WALLPAPER -> return WallpaperPage(state, vm, back)
        Page.ICONS -> return IconsPage(state, vm, back, onOpenIcons)
        Page.LAUNCHER -> return SurfacePage(Catalog.launcher, state, vm, back)
        Page.RECENTS -> return SurfacePage(Catalog.recents, state, vm, back)
        Page.PALETTE -> return SurfacePage(Catalog.palette, state, vm, back)
        Page.STATUS -> return StatusBarPage(state, vm, back)
        Page.NOTIFICATIONS -> return SurfacePage(Catalog.notifications, state, vm, back)
        Page.SYSCOLORS -> return SurfacePage(Catalog.systemColours, state, vm, back)
        Page.VOLUME -> return SurfacePage(Catalog.volume, state, vm, back)
        Page.NAVBAR -> return SurfacePage(Catalog.navBar, state, vm, back)
        Page.FINGERPRINT -> return FingerprintPage(state, vm, back)
        Page.HIDE -> return HidePage(state, vm, back)
        Page.FONTS -> return FontsPage(state, vm, back)
        Page.APPS -> return SurfacePage(Catalog.apps, state, vm, back)
        Page.DESCRIPTION -> return DescriptionPage(state, vm, back)
        Page.PREVIEW -> return PreviewPage(state, vm, back)
        Page.PREVIEW_ALL -> return FullPreviewPage(state, vm, back)
        Page.SOUNDS -> return SoundsPage(state, vm, back)
        Page.MIX -> return MixMatchPage(state, vm, back)
        Page.ADVANCED -> return AdvancedPage(state, vm, back)
        Page.PRESETS -> return PresetsPage(state, vm, back)
        Page.CONTENTS -> return ComponentsPage(state, vm, back)
        Page.BOOT, null -> Unit
    }

    val lifecycle = androidx.compose.ui.platform.LocalLifecycleOwner.current.lifecycle
    androidx.compose.runtime.DisposableEffect(lifecycle) {
        val obs = androidx.lifecycle.LifecycleEventObserver { _, e ->
            if (e == androidx.lifecycle.Lifecycle.Event.ON_RESUME) { vm.refresh(); vm.restoreSoundsIfNeeded() }
        }
        lifecycle.addObserver(obs)
        onDispose { lifecycle.removeObserver(obs) }
    }
    val openMtz = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri -> uri?.let(vm::importMtz) }
    val openFolder = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocumentTree()) { uri -> uri?.let(vm::listFolder) }
    var menu by remember { mutableStateOf(false) }
    var showExport by remember { mutableStateOf(false) }
    if (showExport) ExportDialog(state, vm) { showExport = false }

    Column(Modifier.fillMaxSize()) {
        TopAppBar(
            title = { Text(if (state.hasProject) state.meta.title else "主题编辑器", maxLines = 1, overflow = TextOverflow.Ellipsis) },
            actions = {
                IconButton(onClick = { menu = true }) { Icon(Icons.Outlined.MoreVert, "菜单") }
                DropdownMenu(expanded = menu, onDismissRequest = { menu = false }) {
                    DropdownMenuItem(
                        text = { Text("打开 .mtz…") }, leadingIcon = { Icon(Icons.Outlined.FolderOpen, null) },
                        onClick = { menu = false; openMtz.launch(arrayOf("*/*")) },
                    )
                    DropdownMenuItem(
                        text = { Text("已安装的主题（Shizuku）") }, leadingIcon = { Icon(Icons.Outlined.Palette, null) },
                        onClick = { menu = false; vm.listInstalled() },
                    )
                    DropdownMenuItem(
                        text = { Text("文件夹中的主题…") }, leadingIcon = { Icon(Icons.Outlined.Image, null) },
                        onClick = { menu = false; openFolder.launch(null) },
                    )
                    DropdownMenuItem(
                        text = { Text("新建空白主题") }, leadingIcon = { Icon(Icons.Outlined.NoteAdd, null) },
                        onClick = { menu = false; vm.newTheme() },
                    )
                }
            },
        )

        val folder = state.folderThemes
        if (!state.hasProject || folder != null || state.installedThemes != null) {
            PickTheme(
                state, vm,
                onOpen = { openMtz.launch(arrayOf("*/*")) },
                onFolder = { openFolder.launch(null) },
            )
            return@Column
        }

        LazyVerticalGrid(
            columns = GridCells.Fixed(3),
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(16.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            item(span = { GridItemSpan(maxLineSpan) }) { StatusBanner(state.busy, state.message, vm::dismissMessage) }
            if (state.justInstalled != null && state.busy == null) item(span = { GridItemSpan(maxLineSpan) }) {
                FilledTonalButton(onClick = { vm.openThemesApp(ctx) }, modifier = Modifier.fillMaxWidth()) { Text("打开主题应用") }
            }
            for ((title, pages) in SECTIONS) {
                item(span = { GridItemSpan(maxLineSpan) }) {
                    Text(title, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary, modifier = Modifier.padding(top = 8.dp))
                }
                items(pages, key = { it.name }) { p ->
                    val edited = p.surface != null && p.surface in state.editedSurfaces
                    Tile(p, edited) { if (p == Page.BOOT) onOpenBootAnimation() else page = p }
                }
            }
            item(span = { GridItemSpan(maxLineSpan) }) {
                Text(
                    if (state.canApplyDirectly)
                        "HyperOS 会重置非商店提供的主题，通常在几小时内或重启后生效。使用“应用并保持”，守护页会自动帮你恢复。"
                    else "此版本的 HyperOS 主题应用只会应用带有小米许可的主题，其他主题在点击“应用”后会被移除。" +
                        "没有 root 权限时，最后一步必须通过 MIUI Theme Editor 完成，由它写入相应许可。",
                    style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 8.dp),
                )
            }
            if (state.editedSurfaces.isNotEmpty()) item(span = { GridItemSpan(maxLineSpan) }) {
                Text(
                    "已编辑：" + state.editedSurfaces.joinToString("、"),
                    style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        Surface(tonalElevation = 3.dp) {
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedButton(onClick = { showExport = true }, enabled = state.busy == null) { Text("导出") }
                if (state.canApplyDirectly) {
                    FilledTonalButton(onClick = { vm.apply(ctx, keep = false) }, enabled = state.busy == null) { Text("应用") }
                    Button(onClick = { vm.apply(ctx, keep = true) }, enabled = state.busy == null, modifier = Modifier.weight(1f)) {
                        Text("应用并保持")
                    }
                } else {
                    Button(
                        onClick = { vm.handOffToThemeEditor(ctx) }, enabled = state.busy == null && state.hasThemeEditor,
                        modifier = Modifier.weight(1f),
                    ) { Text(if (state.hasThemeEditor) "用主题编辑器安装" else "无法应用") }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun Tile(p: Page, edited: Boolean, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        modifier = Modifier.fillMaxWidth().height(104.dp),
    ) {
        Box {
            Column(
                Modifier.fillMaxSize().padding(10.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Icon(p.icon, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(28.dp))
                Spacer(Modifier.height(8.dp))
                Text(p.title, style = MaterialTheme.typography.labelMedium, textAlign = TextAlign.Center, maxLines = 2)
            }
            if (edited) {
                Box(
                    Modifier.align(Alignment.TopEnd).padding(10.dp).size(8.dp)
                        .background(MaterialTheme.colorScheme.tertiary, CircleShape),
                )
            }
        }
    }
}

@Composable
private fun PickTheme(state: EditorState, vm: EditorViewModel, onOpen: () -> Unit, onFolder: () -> Unit) {
    androidx.compose.foundation.lazy.LazyColumn(
        Modifier.fillMaxSize(),
        contentPadding = PaddingValues(24.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        item { StatusBanner(state.busy, state.message, vm::dismissMessage) }
        item { Icon(Icons.Outlined.Brush, null, Modifier.size(56.dp), tint = MaterialTheme.colorScheme.primary) }
        item { Text("制作 HyperOS 主题", style = MaterialTheme.typography.headlineSmall) }
        item {
            Text(
                "打开 .mtz 进行编辑，从文件夹（如 MIUI/theme 或 Download）中选择一个，或从零开始。" +
                    "然后编辑图标、字体、壁纸、颜色和开机动画，再将其导出。",
                style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center,
            )
        }
        if (state.shizuku != app.xeditor.shizuku.ShizukuShell.Status.READY) item {
            ShizukuCard(
                state.shizuku,
                "从 Android 11 起，手机上已有的主题存放在应用无法读取的文件夹中。" +
                    "Shizuku 可授予访问权限，让你编辑已安装的主题，并将自己的主题直接安装到主题应用。",
                vm::requestShizuku,
            )
        }
        item {
            Button(
                onClick = vm::listInstalled, modifier = Modifier.fillMaxWidth(),
                enabled = state.shizuku == app.xeditor.shizuku.ShizukuShell.Status.READY,
            ) { Text("选择已安装主题") }
        }
        val installed = state.installedThemes.orEmpty()
        if (installed.isNotEmpty()) {
            item { Text("已安装的主题", style = MaterialTheme.typography.titleMedium, modifier = Modifier.fillMaxWidth()) }
            items(installed.size) { i ->
                val t = installed[i]
                Row(
                    Modifier.fillMaxWidth().clickable { vm.openInstalled(t) }.padding(vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(Icons.Outlined.Palette, null, tint = MaterialTheme.colorScheme.primary)
                    Spacer(Modifier.size(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(t.title, style = MaterialTheme.typography.bodyLarge)
                        Text(
                            listOfNotNull(t.designer.ifBlank { null }, if (t.ours) "由小米编辑器安装" else null).joinToString(" · "),
                            style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    if (t.ours) IconButton(onClick = { vm.uninstallInstalled(t) }) {
                        Icon(androidx.compose.material.icons.Icons.Outlined.Delete, "移除 ${t.title}")
                    }
                    Text("编辑", color = MaterialTheme.colorScheme.primary)
                }
            }
        }
        item { OutlinedButton(onClick = onOpen, modifier = Modifier.fillMaxWidth()) { Text("打开 .mtz") } }
        item { FilledTonalButton(onClick = onFolder, modifier = Modifier.fillMaxWidth()) { Text("从文件夹选择主题") } }
        item { OutlinedButton(onClick = vm::newTheme, modifier = Modifier.fillMaxWidth()) { Text("从零开始") } }
        val folder = state.folderThemes.orEmpty()
        if (folder.isNotEmpty()) {
            item { Text("该文件夹中的主题", style = MaterialTheme.typography.titleMedium, modifier = Modifier.fillMaxWidth()) }
            items(folder.size) { i ->
                val t = folder[i]
                Row(
                    Modifier.fillMaxWidth().clickable { vm.importMtz(t.uri); vm.closeFolder() }.padding(vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(Icons.Outlined.Palette, null, tint = MaterialTheme.colorScheme.primary)
                    Spacer(Modifier.size(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(t.name, style = MaterialTheme.typography.bodyLarge)
                        Text(formatSize(t.size), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Text("编辑", color = MaterialTheme.colorScheme.primary)
                }
            }
        }
        if (state.hasProject && (state.folderThemes != null || state.installedThemes != null)) {
            item { OutlinedButton(onClick = vm::closeFolder) { Text("返回当前主题") } }
        }
    }
}

@Composable
private fun ExportDialog(state: EditorState, vm: EditorViewModel, onClose: () -> Unit) {
    val m = state.meta
    var fileName by remember { mutableStateOf(vm.safeFileName(m.title)) }
    var fileNameTouched by remember { mutableStateOf(false) }
    val saveAs = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/octet-stream")) { uri ->
        if (uri != null) { vm.exportTo(uri); onClose() }
    }
    androidx.compose.material3.AlertDialog(
        onDismissRequest = onClose,
        title = { Text("导出或安装") },
        text = {
            androidx.compose.foundation.lazy.LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                item {
                    androidx.compose.material3.OutlinedTextField(
                        m.title,
                        { t ->
                            vm.updateMeta(m.copy(title = t))
                            if (!fileNameTouched) fileName = vm.safeFileName(t)
                        },
                        label = { Text("主题应用中的名称") }, singleLine = true, modifier = Modifier.fillMaxWidth(),
                    )
                }
                item {
                    androidx.compose.material3.OutlinedTextField(
                        m.designer, { vm.updateMeta(m.copy(designer = it, author = it)) },
                        label = { Text("设计者") }, singleLine = true, modifier = Modifier.fillMaxWidth(),
                    )
                }
                item {
                    androidx.compose.material3.OutlinedTextField(
                        fileName, { fileName = it; fileNameTouched = true },
                        label = { Text("文件名") }, singleLine = true, modifier = Modifier.fillMaxWidth(),
                    )
                }
                item { Text("此主题包含", style = MaterialTheme.typography.titleSmall) }
                item {
                    val parts = state.components.map { it.label }
                    Text(
                        (if (parts.isEmpty()) "• 仅主题信息" else parts.joinToString("\n") { "• $it" }) + "\n" +
                            if (state.editedSurfaces.isEmpty()) "尚未编辑任何内容，因此主题将按原样导出。"
                            else "你的更改涉及：" + state.editedSurfaces.joinToString("、"),
                        style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                item {
                    val ready = state.shizuku == app.xeditor.shizuku.ShizukuShell.Status.READY
                    Button(onClick = { vm.installToThemesApp(fileName); onClose() }, enabled = ready, modifier = Modifier.fillMaxWidth()) {
                        Text("安装到主题应用")
                    }
                    Text(
                        when {
                            !ready -> "安装需要 Shizuku（${state.shizuku.label.lowercase()}）。"
                            !state.canApplyDirectly -> "会将其列在“我的主题”中。此版本的 HyperOS 会在你点击“应用”后再次将其移除，因为它没有小米许可。"
                            else -> "会将其列在“我的主题”中，可直接应用。"
                        },
                        style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                item {
                    OutlinedButton(onClick = { saveAs.launch(vm.safeFileName(fileName)) }, modifier = Modifier.fillMaxWidth()) {
                        Text("保存到我选择的文件夹…")
                    }
                }
            }
        },
        confirmButton = {
            androidx.compose.material3.TextButton(onClick = { vm.export(fileName); onClose() }) { Text("保存到“下载”文件夹") }
        },
        dismissButton = { androidx.compose.material3.TextButton(onClick = onClose) { Text("取消") } },
    )
}
