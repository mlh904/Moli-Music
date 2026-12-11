package com.songguomusic.app.ui.screens.settings

import android.content.ClipData
import android.content.Intent
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import com.songguomusic.app.diagnostics.OperationLogRuntime
import com.songguomusic.app.diagnostics.formatOperationLog
import com.songguomusic.app.diagnostics.operationLogActivity
import com.songguomusic.app.ui.components.GlassSwitch
import com.songguomusic.app.ui.components.settingsDetailSurface
import com.songguomusic.app.ui.theme.SongText as Text
import java.io.File
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/** Uses the existing settings carrier and switch; collection never updates Compose per frame. */
@Composable
internal fun OperationLogSettingsCard() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val enabled = OperationLogRuntime.enabled
    val hasSession = OperationLogRuntime.hasSession
    var busy by remember { mutableStateOf(false) }
    var pendingSave by remember { mutableStateOf<String?>(null) }
    val shape = RoundedCornerShape(22.dp)
    val save = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("text/plain")) { uri ->
        val report = pendingSave
        pendingSave = null
        if (uri == null || report == null) {
            busy = false
        } else scope.launch {
            try {
                withContext(Dispatchers.IO) {
                    checkNotNull(context.contentResolver.openOutputStream(uri, "wt")).bufferedWriter(Charsets.UTF_8).use {
                        it.write(report)
                    }
                }
                Toast.makeText(context, "操作日志已保存，可把文件发给助理", Toast.LENGTH_LONG).show()
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                Toast.makeText(context, "保存失败，请重新选择保存位置", Toast.LENGTH_LONG).show()
            } finally {
                busy = false
            }
        }
    }
    fun export(share: Boolean) {
        if (busy) return
        OperationLogRuntime.stop()
        val session = OperationLogRuntime.session ?: return
        busy = true
        scope.launch {
            try {
                val report = withContext(Dispatchers.IO) { formatOperationLog(session.snapshot()) }
                if (share) {
                    val file = withContext(Dispatchers.IO) {
                        File(context.cacheDir, "operation-logs").apply { mkdirs() }
                            .resolve("moli-operation-log.txt").apply { writeText(report, Charsets.UTF_8) }
                    }
                    val uri = FileProvider.getUriForFile(context, "${context.packageName}.operation-logs", file)
                    val intent = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(Intent.EXTRA_STREAM, uri)
                        clipData = ClipData.newRawUri("操作日志", uri)
                        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                    }
                    context.startActivity(Intent.createChooser(intent, "分享操作日志"))
                    busy = false
                } else {
                    pendingSave = report
                    save.launch("moli-operation-log.txt")
                }
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                busy = false
                pendingSave = null
                Toast.makeText(context, "导出失败，请重试", Toast.LENGTH_LONG).show()
            }
        }
    }
    Column(Modifier.fillMaxWidth().testTag("settings_operation_log"), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        val interaction = remember { MutableInteractionSource() }
        Row(
            Modifier.fillMaxWidth().settingsDetailSurface(shape)
                .testTag("settings_operation_log_switch")
                .toggleable(enabled, interaction, indication = null, enabled = !busy, role = Role.Switch) { value ->
                    if (value) {
                        @Suppress("DEPRECATION")
                        val rate = context.operationLogActivity()?.windowManager?.defaultDisplay?.refreshRate ?: 60f
                        OperationLogRuntime.start(rate)
                    } else OperationLogRuntime.stop()
                }
                .padding(horizontal = 18.dp, vertical = 13.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f)) {
                Text("操作日志", style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium)
                Spacer(Modifier.height(4.dp))
                Text(if (enabled) "正在记录切页、手势、帧耗时与各阶段耗时" else "默认关闭；打开后开始一份新日志",
                    style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Spacer(Modifier.width(10.dp))
            GlassSwitch(enabled, onCheckedChange = null, enabled = !busy, interactionSource = interaction, settingsStyle = true)
        }
        Text("只记录固定页面名称、时间和系统帧阶段，不记录账号、服务器、歌曲内容或地址，也不会上传。保存或分享会先停止记录。",
            Modifier.padding(horizontal = 18.dp, vertical = 4.dp), style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant)
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OperationLogAction(if (enabled) "停止并保存到文件" else "保存到文件", "settings_operation_log_save",
                hasSession && !busy, Modifier.weight(1f)) { export(share = false) }
            OperationLogAction(if (enabled) "停止并分享日志" else "分享日志", "settings_operation_log_share",
                hasSession && !busy, Modifier.weight(1f)) { export(share = true) }
        }
        if (busy) Text("正在导出…", Modifier.padding(horizontal = 18.dp), style = MaterialTheme.typography.bodySmall)
    }
}

@Composable
private fun OperationLogAction(label: String, tag: String, enabled: Boolean, modifier: Modifier, onClick: () -> Unit) {
    Row(modifier.heightIn(min = 48.dp).settingsDetailSurface(RoundedCornerShape(22.dp))
        .testTag(tag).clickable(enabled = enabled, role = Role.Button, onClick = onClick)
        .padding(horizontal = 18.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(label, style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = if (enabled) 1f else .45f))
    }
}
