package com.songguomusic.app.diagnostics

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.songguomusic.app.ui.theme.SongText as Text
import java.util.Locale

/** Visible over scrolling pages while enabled. It has no pointer handlers or frame timer. */
@Composable
internal fun FramePerformanceOverlay(modifier: Modifier = Modifier) {
    val snapshot by FramePerformanceDiagnostics.snapshot.collectAsStateWithLifecycle()
    Column(modifier.testTag("frame_performance_overlay")
        .background(Color(0xD91C1C1C), RoundedCornerShape(8.dp)).padding(8.dp)) {
        val sample = snapshot
        if (sample == null) {
            Text("帧诊断：等待窗口数据…", color = Color.White, style = MaterialTheme.typography.labelSmall)
        } else {
            val rate = if (sample.refreshRateHz > 0f) String.format(Locale.ROOT, "%.1f Hz", sample.refreshRateHz)
                else "刷新率未知"
            Text("屏幕 $rate · 平均 %.2f ms".format(Locale.ROOT, sample.averageFrameMillis),
                color = Color.White, style = MaterialTheme.typography.labelSmall)
            Text("最大 %.2f ms · 超预算 %.1f%%".format(Locale.ROOT, sample.maximumFrameMillis, sample.overBudgetPercent),
                color = Color.White, style = MaterialTheme.typography.labelSmall)
        }
    }
}
