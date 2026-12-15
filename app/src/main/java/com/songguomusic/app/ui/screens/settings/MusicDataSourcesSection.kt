package com.songguomusic.app.ui.screens.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.ui.Alignment
import com.songguomusic.app.ui.components.MusicSourceResourceImage
import com.songguomusic.app.ui.components.serverMark
import com.songguomusic.app.ui.components.transparentMusicSourceResource
import com.songguomusic.app.ui.components.musicSourceMarkLabel
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.songguomusic.app.ui.components.settingsDetailSurface
import com.songguomusic.app.ui.theme.SongOutlinedTextField as OutlinedTextField
import com.songguomusic.app.ui.theme.SongText as Text
import com.songguomusic.app.update.UpdateActionButton

@Composable
internal fun MusicDataSourcesSection(
    viewModel: MusicDataSourcesViewModel,
    buttonContainerColor: Color,
    buttonBorderColor: Color,
    interactive: Boolean,
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val draft = state.draft
    val enabled = interactive && !state.busy && !state.loading
    Column(Modifier.fillMaxWidth().settingsDetailSurface(RoundedCornerShape(22.dp))
        .padding(horizontal = 18.dp, vertical = 16.dp).imePadding().testTag("settings_music_data_sources"),
        verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            if (draft != null) ServerSettingsMark(draft.protocolId)
            Text(if (draft == null) "音乐数据源" else viewModel.registry.find(draft.protocolId).title,
                style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold)
        }
        state.notice?.let { Text(it, style = MaterialTheme.typography.bodyMedium) }
        state.error?.let { Text(it, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.error) }
        if (draft == null) {
            Text("选择协议添加音乐源", style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant)
            viewModel.registry.protocols.forEach { protocol ->
                Box(contentAlignment = Alignment.CenterStart) {
                    UpdateActionButton(protocol.title, { viewModel.add(protocol.id) }, enabled = enabled,
                        modifier = Modifier.fillMaxWidth().testTag("music_source_protocol_${protocol.id}"),
                        containerColor = buttonContainerColor, borderColor = buttonBorderColor,
                        contentColor = MaterialTheme.colorScheme.onSurface)
                    ServerSettingsMark(protocol.id, Modifier.padding(start = 16.dp))
                }
            }
            Text("已添加的源", style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold)
            if (state.loading) Text("正在读取…", style = MaterialTheme.typography.bodyMedium)
            else if (state.sources.isEmpty()) Text("尚未添加音乐源", style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant)
            state.sources.forEach { source ->
                Column(Modifier.fillMaxWidth().padding(vertical = 8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        ServerSettingsMark(source.protocolId)
                        Text(source.name, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold)
                    }
                    Text(source.address, style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                    val deleting = state.deleteId == source.id
                    if (deleting) Text("确认删除此音乐源及其凭证？", style = MaterialTheme.typography.bodyMedium)
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        UpdateActionButton(if (deleting) "取消" else "编辑",
                            { if (deleting) viewModel.requestDelete(null) else viewModel.edit(source) },
                            enabled = enabled, modifier = Modifier.weight(1f),
                            containerColor = buttonContainerColor, borderColor = buttonBorderColor,
                            contentColor = MaterialTheme.colorScheme.onSurface)
                        UpdateActionButton(if (deleting) "确认删除" else "删除",
                            { if (deleting) viewModel.delete() else viewModel.requestDelete(source.id) },
                            enabled = enabled, modifier = Modifier.weight(1f),
                            containerColor = buttonContainerColor, borderColor = buttonBorderColor,
                            contentColor = MaterialTheme.colorScheme.onSurface)
                    }
                }
            }
        } else {
            MusicSourceField("音乐源名称", draft.name, enabled, "music_source_name") { value ->
                viewModel.change { it.copy(name = value) }
            }
            MusicSourceField(if (draft.protocolId == "navidrome") "API 地址" else "服务器地址", draft.address, enabled, "music_source_address", KeyboardType.Uri) { value ->
                viewModel.change { it.copy(address = value) }
            }
            MusicSourceField("用户名", draft.username, enabled, "music_source_username") { value ->
                viewModel.change { it.copy(username = value) }
            }
            MusicSourceField("密码", draft.password, enabled, "music_source_password", KeyboardType.Password, true) { value ->
                viewModel.change { it.copy(password = value) }
            }
            Text("检测成功后直接保存并返回列表", style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant)
            UpdateActionButton(if (state.busy) "正在检测并保存…" else "检测API连通性", viewModel::checkAndSave,
                enabled = enabled, modifier = Modifier.fillMaxWidth().testTag("music_source_check_save"),
                containerColor = buttonContainerColor, borderColor = buttonBorderColor,
                contentColor = MaterialTheme.colorScheme.onSurface)
            UpdateActionButton("返回协议列表", viewModel::back, enabled = interactive,
                modifier = Modifier.fillMaxWidth(), containerColor = buttonContainerColor,
                borderColor = buttonBorderColor, contentColor = MaterialTheme.colorScheme.onSurface)
        }
    }
}

@Composable
private fun ServerSettingsMark(protocol: String, modifier: Modifier = Modifier) {
    val ink = MaterialTheme.colorScheme.onSurface
    val mark = serverMark(protocol)
    MusicSourceResourceImage(transparentMusicSourceResource(mark) ?: 0, musicSourceMarkLabel(mark, null), modifier.size(24.dp),
        fallbackTint = ink, vectorTint = ink)
}

@Composable
private fun MusicSourceField(
    label: String, value: String, enabled: Boolean, tag: String,
    keyboardType: KeyboardType = KeyboardType.Text, password: Boolean = false,
    onValueChange: (String) -> Unit,
) {
    val ink = MaterialTheme.colorScheme.onSurface
    OutlinedTextField(value = value, onValueChange = onValueChange, label = { Text(label) },
        enabled = enabled, singleLine = true, modifier = Modifier.fillMaxWidth().testTag(tag),
        shape = RoundedCornerShape(18.dp), textStyle = MaterialTheme.typography.bodyLarge.copy(color = ink),
        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = ink.copy(alpha = .55f),
            unfocusedBorderColor = ink.copy(alpha = .24f), cursorColor = ink),
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType, autoCorrectEnabled = false),
        visualTransformation = if (password) PasswordVisualTransformation() else VisualTransformation.None)
}
