package app.xeditor.ui

import android.Manifest
import android.app.Application
import android.content.Context
import android.net.Uri
import android.os.Build
import android.text.format.DateUtils
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.outlined.Checklist
import androidx.compose.material.icons.outlined.HelpOutline
import androidx.compose.material.icons.outlined.RadioButtonUnchecked
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import app.xeditor.keeper.Keeper
import app.xeditor.keeper.SetupChecks
import app.xeditor.keeper.SetupStep
import app.xeditor.shizuku.ShizukuShell
import app.xeditor.util.displayNameOf
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class KeeperState(
    val themeName: String? = null,
    val enabled: Boolean = false,
    val lastReapply: Long = 0L,
    val steps: List<Pair<SetupStep, Boolean?>> = emptyList(),
    val shizuku: ShizukuShell.Status = ShizukuShell.Status.NOT_INSTALLED,
    val canApplyDirectly: Boolean = true,
    val busy: String? = null,
    val message: String? = null,
)

class KeeperViewModel(app: Application) : AndroidViewModel(app) {
    private val ctx: Context get() = getApplication()
    private val _state = MutableStateFlow(KeeperState())
    val state: StateFlow<KeeperState> = _state.asStateFlow()

    init { refresh() }

    fun refresh() {
        _state.update {
            it.copy(
                themeName = Keeper.themeName(ctx),
                enabled = Keeper.isEnabled(ctx),
                lastReapply = Keeper.lastReapply(ctx),
                steps = SetupChecks.visibleSteps(ctx).map { s -> s to SetupChecks.status(ctx, s) },
                shizuku = ShizukuShell.status(ctx),
                canApplyDirectly = app.xeditor.theme.ThemeApplier.hasThemeManager(ctx),
            )
        }
    }

    fun dismissMessage() = _state.update { it.copy(message = null) }

    fun pickTheme(uri: Uri) {
        viewModelScope.launch {
            _state.update { it.copy(busy = "正在保存主题…", message = null) }
            val msg = runCatching {
                withContext(Dispatchers.IO) {
                    ctx.contentResolver.openInputStream(uri)?.use {
                        Keeper.setTheme(ctx, ctx.displayNameOf(uri), it)
                    } ?: error("无法读取该文件")
                }
                "主题已保存。点按“立即应用”以应用。"
            }.getOrElse { it.message ?: it.toString() }
            _state.update { it.copy(busy = null, message = msg) }
            refresh()
        }
    }

    fun requestShizuku() = ShizukuShell.requestPermission { refresh() }

    fun grantAllWithShizuku() {
        viewModelScope.launch {
            _state.update { it.copy(busy = "正在授权…", message = null) }
            val failed = withContext(Dispatchers.IO) { SetupChecks.grantAllWithShizuku(ctx) }
            val msg = if (failed.isEmpty()) "已授予全部权限"
            else "已授予此手机允许的权限。请手动设置以下权限：" + failed.joinToString("、") { it.title }
            _state.update { it.copy(busy = null, message = msg) }
            refresh()
        }
    }

    fun setEnabled(on: Boolean) {
        Keeper.setEnabled(ctx, on)
        if (!on) viewModelScope.launch(Dispatchers.IO) { runCatching { app.xeditor.util.Downloads.cleanTemp(ctx, 0) } }
        refresh()
    }

    fun applyNow(launchContext: Context) {
        viewModelScope.launch {
            _state.update { it.copy(busy = "正在应用…", message = null) }
            // Publishing may copy into Downloads, so do it off the main thread first.
            withContext(Dispatchers.IO) { Keeper.ensurePublished(ctx) }
            val outcome = Keeper.reapply(launchContext, fromBackground = false)
            val msg = when (outcome) {
                Keeper.Outcome.LAUNCHED -> "已发送到主题管理器"
                Keeper.Outcome.OPENED_THEMES -> "在“主题”中打开“我的账号”→“主题”，点按你的主题，然后点按“应用”"
                Keeper.Outcome.NOTIFIED -> "无法打开主题管理器——请使用通知"
                Keeper.Outcome.NO_THEME -> "请先选择主题"
                Keeper.Outcome.NO_THEME_MANAGER -> "此手机没有 MIUI/HyperOS 主题管理器"
            }
            _state.update { it.copy(busy = null, message = msg) }
            refresh()
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun KeeperScreen(vm: KeeperViewModel = viewModel()) {
    val s by vm.state.collectAsState()
    val ctx = LocalContext.current

    LaunchedEffect(Unit) { vm.refresh() }
    // Setup steps are finished in other apps' screens; re-check when we come back.
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    DisposableEffect(lifecycle) {
        val obs = LifecycleEventObserver { _, e -> if (e == Lifecycle.Event.ON_RESUME) vm.refresh() }
        lifecycle.addObserver(obs)
        onDispose { lifecycle.removeObserver(obs) }
    }

    val pickMtz = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        uri?.let(vm::pickTheme)
    }
    val notifPermission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {
        vm.refresh()
    }

    Column(Modifier.fillMaxSize()) {
        TopAppBar(title = { Text("主题守护") })
        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item { StatusBanner(s.busy, s.message, vm::dismissMessage) }
            if (!s.canApplyDirectly) item {
                androidx.compose.material3.Surface(
                    color = MaterialTheme.colorScheme.errorContainer,
                    shape = androidx.compose.foundation.shape.RoundedCornerShape(14.dp),
                ) {
                    Text(
                        "此 HyperOS 版本不支持应用重新应用主题，因此守护只能提醒你：" +
                            "重置后，它会打开“主题”应用（或发送通知），你需要自行点按“应用”。",
                        modifier = Modifier.padding(14.dp),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onErrorContainer,
                    )
                }
            }
            item {
                SectionCard(
                    "保持我的主题生效", Icons.Outlined.Shield,
                    subtitle = "HyperOS 会丢弃导入的主题和字体，通常发生在重启后。守护会在每次手机启动时恢复你的主题。无需 root。",
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(s.themeName ?: "未选择主题", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                            Text(
                                when {
                                    s.themeName == null -> "请在编辑器中使用“应用并保持”，或选择 .mtz 文件"
                                    s.enabled -> "已启用：每次重启后重新应用"
                                    else -> "已关闭"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            if (s.lastReapply > 0) {
                                Text(
                                    "上次应用：" + DateUtils.getRelativeTimeSpanString(s.lastReapply),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                        Switch(checked = s.enabled, onCheckedChange = vm::setEnabled, enabled = s.themeName != null)
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(onClick = { vm.applyNow(ctx) }, enabled = s.themeName != null && s.busy == null) { Text("立即应用") }
                        OutlinedButton(onClick = { pickMtz.launch(arrayOf("*/*")) }) { Text("选择 .mtz") }
                    }
                }
            }
            item {
                ShizukuCard(
                    s.shizuku,
                    if (s.shizuku == ShizukuShell.Status.READY)
                        "守护会在开机后通过 Shizuku 重新应用主题，因此下方的弹窗权限仅作为后备方案。"
                    else "借助 Shizuku，守护可以在重启后恢复主题，无需任何弹窗权限，" +
                        "并可一键授予下方清单中的权限。重启后 Shizuku 必须保持运行（需要 root，或启用其开机自启选项）。",
                    vm::requestShizuku,
                )
            }
            item {
                val done = s.steps.count { it.second == true }
                SectionCard(
                    "设置清单", Icons.Outlined.Checklist,
                    subtitle = "已完成 $done 项，共 ${s.steps.size} 项。HyperOS 会严格限制后台应用，因此守护需要完成以下全部设置。",
                ) {
                    if (s.shizuku == ShizukuShell.Status.READY && s.steps.any { it.second != true }) {
                        Button(onClick = vm::grantAllWithShizuku, enabled = s.busy == null) { Text("通过 Shizuku 全部授予") }
                    }
                    s.steps.forEach { (step, status) ->
                        StepRow(step, status) {
                            if (step == SetupStep.NOTIFICATIONS && Build.VERSION.SDK_INT >= 33 && status == false) {
                                notifPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
                            } else {
                                SetupChecks.open(ctx, step)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StepRow(step: SetupStep, status: Boolean?, onFix: () -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
            when (status) {
                true -> Icons.Filled.CheckCircle
                false -> Icons.Outlined.RadioButtonUnchecked
                null -> Icons.Outlined.HelpOutline
            },
            contentDescription = when (status) { true -> "完成"; false -> "未完成"; null -> "未知" },
            tint = if (status == true) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(22.dp),
        )
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(step.title, style = MaterialTheme.typography.bodyLarge)
            Text(step.why, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        if (status != true) {
            if (status == null) TextButton(onClick = onFix) { Text("前往") }
            else FilledTonalButton(onClick = onFix) { Text("修复") }
        }
    }
}
