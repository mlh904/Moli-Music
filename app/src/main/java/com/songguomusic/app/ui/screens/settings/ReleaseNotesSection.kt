package com.songguomusic.app.ui.screens.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.songguomusic.app.ui.components.GlassPanelMotion
import com.songguomusic.app.ui.components.LocalGlassPanelMotion
import com.songguomusic.app.ui.components.glassDismissAction
import com.songguomusic.app.ui.components.settingsDetailSurface
import com.songguomusic.app.ui.motion.surfaceReturnTarget
import com.songguomusic.app.ui.theme.SongText as Text
import com.songguomusic.app.update.UpdateActionButton

private const val ReleaseNotesSource = "settings-release-notes"

/** Settings card + dialog for re-reading the current version notes without a network request. */
@Composable
internal fun rememberReleaseNotesSectionContent(
    glassColor: Color,
    buttonContainerColor: Color,
    buttonBorderColor: Color,
    showDialogs: Boolean = true,
): @Composable () -> Unit {
    var dialogOpen by remember { mutableStateOf(false) }
    var panel by remember { mutableStateOf<GlassPanelMotion?>(null) }
    LaunchedEffect(showDialogs) { if (!showDialogs) dialogOpen = false }
    val content: @Composable () -> Unit = {
        Column(
            Modifier.fillMaxWidth().settingsDetailSurface(RoundedCornerShape(22.dp)).padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("更新说明", style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold)
                Text(
                    ReleaseNotes.current.headline,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            UpdateActionButton(
                label = "查看本版更新说明",
                onClick = {
                    if (!dialogOpen) panel?.takeIf { it.closing && it.canReopen }?.reopen()
                    dialogOpen = true
                },
                enabled = true,
                containerColor = buttonContainerColor,
                borderColor = buttonBorderColor,
                contentColor = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.fillMaxWidth().testTag("settings_release_notes_open")
                    .surfaceReturnTarget(ReleaseNotesSource, cornerRadius = 14.dp),
            )
        }
    }
    if (showDialogs && dialogOpen) {
        ReleaseNotesDialog(
            glassColor = glassColor,
            onDismiss = { dialogOpen = false },
            onPanelReady = { readyPanel ->
                panel = readyPanel
                { if (panel === readyPanel) panel = null }
            },
        )
    }
    return content
}

@Composable
private fun ReleaseNotesDialog(
    glassColor: Color,
    onDismiss: () -> Unit,
    onPanelReady: (GlassPanelMotion) -> (() -> Unit),
) {
    SettingsAppearanceCard(
        title = "更新说明",
        glassColor = glassColor,
        sourceKey = ReleaseNotesSource,
        cardTag = "settings_release_notes_dialog",
        onDismiss = onDismiss,
        onPanelReady = onPanelReady,
    ) {
        val panel = LocalGlassPanelMotion.current
        val editable = panel?.let { !it.closing && !it.parentBackGestureActive } != false
        val note = ReleaseNotes.current
        Column(Modifier.fillMaxWidth().heightIn(max = 540.dp)) {
            SettingsAppearanceCardHeader("更新说明", onDismiss, closeTag = "settings_release_notes_close")
            Column(
                Modifier.weight(1f, fill = false).fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp).testTag("settings_release_notes_content"),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(
                    note.headline,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                )
                note.sections.forEach { section ->
                    Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                        Text(
                            section.title,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold,
                        )
                        section.lines.forEach { line ->
                            Text(
                                "· $line",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }
            Row(
                Modifier.fillMaxWidth().padding(start = 20.dp, top = 8.dp, end = 20.dp, bottom = 16.dp),
            ) {
                UpdateActionButton(
                    label = "知道了",
                    onClick = glassDismissAction { if (editable) onDismiss() },
                    enabled = editable,
                    containerColor = MaterialTheme.colorScheme.onSurface.copy(alpha = .10f),
                    borderColor = MaterialTheme.colorScheme.onSurface.copy(alpha = .24f),
                    contentColor = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f).testTag("settings_release_notes_close_button"),
                )
            }
        }
    }
}
