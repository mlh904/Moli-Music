package com.songguomusic.app.ui.screens.settings

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Intent
import android.widget.Toast
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.songguomusic.app.BuildConfig
import com.songguomusic.app.diagnostics.AppCrashDiagnostics
import com.songguomusic.app.diagnostics.FramePerformanceDiagnostics
import com.songguomusic.app.ui.components.SettingsReferenceGlassInk
import com.songguomusic.app.ui.components.SettingsReferenceGlassSecondaryInk
import com.songguomusic.app.ui.components.settingsDetailSurface
import com.songguomusic.app.ui.screens.home.ListeningCardPalette
import com.songguomusic.app.ui.theme.SongText as Text
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Composable
internal fun FrameDiagnosticsSection(
    enabled: Boolean,
    onEnabledChange: (Boolean) -> Unit,
    palette: ListeningCardPalette,
    settingEnabled: Boolean,
) {
    val context = LocalContext.current
    val snapshot by FramePerformanceDiagnostics.snapshot.collectAsStateWithLifecycle()
    var report by remember(context) { mutableStateOf<String?>(null) }
    var showingReport by remember { mutableStateOf(false) }
    var copyState by remember { mutableStateOf<String?>(null) }
    LaunchedEffect(context) {
        report = withContext(Dispatchers.IO) { AppCrashDiagnostics.readLatestReport(context) }
    }

    Column(Modifier.fillMaxWidth().padding(horizontal = 18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        PlaybackSettingSwitch(
            title = "显示刷新率与帧耗时",
            description = "默认关闭。开启后只在前台记录本窗口的刷新率、帧耗时和超预算比例。",
            checked = enabled,
            tag = "settings_frame_performance_diagnostics",
            palette = palette,
            onChange = onEnabledChange,
            enabled = settingEnabled,
        )
        if (enabled) {
            Column(Modifier.fillMaxWidth().settingsDetailSurface(androidx.compose.foundation.shape.RoundedCornerShape(22.dp))
                .testTag("frame_performance_snapshot").padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("窗口刷新率与帧耗时", style = MaterialTheme.typography.titleSmall,
                    color = SettingsReferenceGlassInk, fontWeight = FontWeight.SemiBold)
                val details = snapshot?.let {
                    val rate = if (it.refreshRateHz > 0f) "%.1f Hz".format(it.refreshRateHz) else "刷新率未知"
                    "$rate · 平均帧耗时 %.2f ms · 最大 %.2f ms · 超预算 %.1f%% · ${it.sampleFrames} 帧 · 回调丢失 ${it.droppedMetricCallbacks}"
                        .format(it.averageFrameMillis, it.maximumFrameMillis, it.overBudgetPercent)
                } ?: "等待窗口帧数据…"
                Text(details, style = MaterialTheme.typography.bodySmall, color = SettingsReferenceGlassSecondaryInk)
                Text("超预算比例按当前显示预算与 Window.FrameMetrics 总耗时估算，不代表 SurfaceFlinger 实际丢帧。",
                    style = MaterialTheme.typography.bodySmall, color = SettingsReferenceGlassSecondaryInk)
            }
        }

        Column(Modifier.fillMaxWidth().settingsDetailSurface(androidx.compose.foundation.shape.RoundedCornerShape(22.dp))
            .padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text("本机崩溃记录", style = MaterialTheme.typography.titleSmall,
                color = SettingsReferenceGlassInk, fontWeight = FontWeight.SemiBold)
            Text(
                if (report == null) "没有已保存的崩溃记录。崩溃时只保存在本机；异常消息不会写入记录，避免带入账号或服务器信息。"
                else "已保存一条本机崩溃记录。可在这里查看、复制或通过系统分享。",
                style = MaterialTheme.typography.bodySmall, color = SettingsReferenceGlassSecondaryInk,
            )
            if (report != null) Row(verticalAlignment = Alignment.CenterVertically) {
                TextButton(onClick = { showingReport = !showingReport }) {
                    Text(if (showingReport) "收起记录" else "查看记录")
                }
                TextButton(onClick = {
                    val text = report ?: return@TextButton
                    runCatching {
                        requireNotNull(context.getSystemService(ClipboardManager::class.java))
                            .setPrimaryClip(ClipData.newPlainText("Moli Music crash report", text))
                        Toast.makeText(context, "崩溃记录已复制", Toast.LENGTH_SHORT).show()
                    }.onSuccess {
                        copyState = "已复制到剪贴板"
                    }.onFailure { copyState = "复制失败" }
                }) { Text("复制") }
                TextButton(onClick = {
                    runCatching {
                        val file = AppCrashDiagnostics.latestReportFile(context)
                        val uri = FileProvider.getUriForFile(context, "${BuildConfig.APPLICATION_ID}.crash-reports", file)
                        val share = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_STREAM, uri)
                            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                        }
                        context.startActivity(Intent.createChooser(share, "分享崩溃记录"))
                    }.onFailure { copyState = "无法打开系统分享面板" }
                }) { Text("分享") }
            }
            copyState?.let { Text(it, style = MaterialTheme.typography.bodySmall, color = SettingsReferenceGlassSecondaryInk) }
            if (showingReport && report != null) {
                SelectionContainer {
                    Text(report.orEmpty(), Modifier.heightIn(max = 260.dp).verticalScroll(rememberScrollState())
                        .testTag("crash_report_content"),
                        style = MaterialTheme.typography.bodySmall, color = SettingsReferenceGlassInk)
                }
            }
        }
    }
}
