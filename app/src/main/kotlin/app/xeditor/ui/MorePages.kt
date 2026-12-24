package app.xeditor.ui

import android.content.Intent
import android.media.MediaPlayer
import android.net.Uri
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.Stop
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import app.xeditor.project.AdvancedEdits
import app.xeditor.project.ThemeProject
import app.xeditor.util.formatSize

// ---------- sounds ----------

@Composable
fun SoundsPage(state: EditorState, vm: EditorViewModel, onBack: () -> Unit) {
    val ctx = LocalContext.current
    var pendingKind by remember { mutableStateOf<String?>(null) }
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        val k = pendingKind; pendingKind = null
        if (uri != null && k != null) vm.setSound(k, uri)
    }
    var playing by remember { mutableStateOf<String?>(null) }
    val player = remember { mutableStateOf<MediaPlayer?>(null) }
    fun stop() { player.value?.release(); player.value = null; playing = null }
    DisposableEffect(Unit) { onDispose { stop() } }

    PageScaffold(
        "声音", onBack, state, vm,
        "主题可以自带铃声、通知音和闹钟音。应用不带这些声音的主题会把你的声音重置为默认值，" +
            "因此请将当前使用的声音一并加入，以保留它们。",
    ) {
        item {
            GroupCard(null) {
                ThemeProject.SOUNDS.forEach { (kind, label) ->
                    val file = remember(state.revision) { ThemeProject.soundFile(vm.file(""), kind) }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(label, style = MaterialTheme.typography.bodyLarge)
                            Text(
                                file?.let { "${it.name} · ${formatSize(it.length())}" } ?: "不在此主题中（将重置为默认值）",
                                style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        if (file != null) IconButton(onClick = {
                            if (playing == kind) stop() else {
                                stop()
                                player.value = runCatching {
                                    MediaPlayer().apply { setDataSource(file.path); setOnCompletionListener { stop() }; prepare(); start() }
                                }.getOrNull()
                                playing = kind.takeIf { player.value != null }
                            }
                        }) { Icon(if (playing == kind) Icons.Outlined.Stop else Icons.Outlined.PlayArrow, if (playing == kind) "停止" else "播放 $label") }
                        TextButton(onClick = { pendingKind = kind; picker.launch("audio/*") }) { Text(if (file == null) "选择" else "更换") }
                        if (file != null) IconButton(onClick = { stop(); vm.removeSound(kind) }) { Icon(Icons.Outlined.DeleteOutline, "移除 $label") }
                    }
                }
                FilledTonalButton(onClick = vm::useCurrentSounds, modifier = Modifier.fillMaxWidth()) { Text("使用当前声音") }
            }
        }
        item {
            GroupCard("保护声音设置") {
                Text(
                    "应用主题还可能重置杜比全景声等声音设置。本应用会在应用前保存这些设置，并在你返回时恢复" +
                        "所有发生变化的内容。修改铃声需要“修改系统设置”权限（或 Shizuku）；其他声音设置需要 Shizuku。",
                    style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                if (!state.canGuardSounds) {
                    OutlinedButton(onClick = {
                        ctx.startActivity(
                            Intent(Settings.ACTION_MANAGE_WRITE_SETTINGS, Uri.parse("package:${ctx.packageName}")).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
                        )
                    }) { Text("允许恢复铃声") }
                } else {
                    Text("已就绪。", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.primary)
                }
            }
        }
    }
}

// ---------- mix & match ----------

@Composable
fun MixMatchPage(state: EditorState, vm: EditorViewModel, onBack: () -> Unit) {
    val open = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri -> uri?.let(vm::openForMix) }
    var chosen by remember(state.mixName) { mutableStateOf(setOf<String>()) }
    val mine = state.components.map { it.name }.toSet()
    PageScaffold(
        "混搭", { vm.closeMix(); onBack() }, state, vm,
        "从另一个主题中取用所需部分——锁屏样式、息屏显示、闹钟界面、时钟小组件、超级壁纸、" +
            "状态栏、声音或其他任何内容——并将它们添加到你的主题。",
    ) {
        item { Button(onClick = { open.launch(arrayOf("*/*")) }, modifier = Modifier.fillMaxWidth()) { Text("打开另一个主题（.mtz）…") } }
        val comps = state.mixComponents
        if (comps != null) {
            item { Text("${state.mixName} 的部分", style = MaterialTheme.typography.titleMedium) }
            items(comps, key = { it.name }) { c ->
                Row(
                    Modifier.fillMaxWidth().clickable { chosen = if (c.name in chosen) chosen - c.name else chosen + c.name },
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Checkbox(c.name in chosen, null)
                    Column(Modifier.weight(1f)) {
                        Text(c.label, style = MaterialTheme.typography.bodyLarge)
                        Text(
                            (if (c.label != c.name) "${c.name} · " else "") + formatSize(c.sizeBytes) +
                                if (c.name in mine) " · 将替换现有内容" else "",
                            style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
            item {
                Button(onClick = { vm.copyMix(chosen) }, enabled = chosen.isNotEmpty(), modifier = Modifier.fillMaxWidth()) {
                    Text("将 ${chosen.size} 个部分添加到我的主题")
                }
            }
        }
    }
}

// ---------- advanced ----------

private val TYPES = listOf("color", "dimen", "integer", "bool", "string")

@Composable
fun AdvancedPage(state: EditorState, vm: EditorViewModel, onBack: () -> Unit) {
    val values = AdvancedEdits.values(state.edits)
    val pictures = AdvancedEdits.pictures(state.edits)
    var component by remember { mutableStateOf(AdvancedEdits.COMPONENTS.first().first) }
    var type by remember { mutableStateOf("color") }
    var name by remember { mutableStateOf("") }
    var value by remember { mutableStateOf("") }
    var picComponent by remember { mutableStateOf(AdvancedEdits.COMPONENTS.first().first) }
    var picName by remember { mutableStateOf("") }
    val picPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null && picName.isNotBlank()) vm.addAdvancedPicture(picComponent.trim(), picName.trim(), uri)
    }

    PageScaffold(
        "高级", onBack, state, vm,
        "按资源名称更改主题引擎支持的任何内容——数值会写入应用的 theme_values.xml，" +
            "图片会替换 drawable。它们的优先级高于其他所有页面。可使用 apktool 等工具从应用的 APK 中读取资源名称。",
    ) {
        item {
            GroupCard("添加数值") {
                ComponentField(component) { component = it }
                Chips(TYPES, type, { it }) { type = it; value = "" }
                OutlinedTextField(name, { name = it.trim() }, Modifier.fillMaxWidth(), label = { Text("资源名称") }, singleLine = true)
                when (type) {
                    "color" -> ColorRow("数值", value.ifBlank { null }) { value = it ?: "" }
                    "bool" -> Chips(listOf("true", "false"), value, { it }) { value = it }
                    else -> OutlinedTextField(
                        value, { value = it }, Modifier.fillMaxWidth(), singleLine = true,
                        label = { Text(if (type == "dimen") "以 dp 为单位的数值" else "数值") },
                    )
                }
                Button(
                    onClick = {
                        vm.addAdvancedValue(AdvancedEdits.Value(component.trim(), type, name, value.trim()))
                        name = ""; value = ""
                    },
                    enabled = component.isNotBlank() && name.isNotBlank() && value.isNotBlank(),
                ) { Text("添加") }
            }
        }
        if (values.isNotEmpty()) item {
            GroupCard("数值（${values.size}）") {
                values.forEach { v ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text("${v.name} = ${v.value}", style = MaterialTheme.typography.bodyMedium)
                            Text("${v.type} · ${v.component}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        if (v.type == "color") ColorChip(parseArgb(v.value))
                        IconButton(onClick = { vm.removeAdvancedValue(v) }) { Icon(Icons.Outlined.DeleteOutline, "移除 ${v.name}") }
                    }
                }
            }
        }
        item {
            GroupCard("替换图片") {
                ComponentField(picComponent) { picComponent = it }
                OutlinedTextField(picName, { picName = it.trim() }, Modifier.fillMaxWidth(), label = { Text("drawable 名称（不含 .png）") }, singleLine = true)
                FilledTonalButton(
                    onClick = { picPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                    enabled = picComponent.isNotBlank() && picName.isNotBlank(),
                ) { Text("选择图片") }
                pictures.forEach { p ->
                    ImageRow("${p.name} · ${p.component}", vm.edits.imageFile(p.imageKey), true, state.revision, onPick = {}, onRemove = { vm.removeAdvancedPicture(p) })
                }
            }
        }
    }
}

@Composable
private fun ComponentField(value: String, onChange: (String) -> Unit) {
    OutlinedTextField(value, onChange, Modifier.fillMaxWidth(), label = { Text("组件（应用）") }, singleLine = true)
    Chips(AdvancedEdits.COMPONENTS, AdvancedEdits.COMPONENTS.firstOrNull { it.first == value }, { it.second }) { onChange(it.first) }
}
