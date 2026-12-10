package com.songguomusic.app.ui.screens.settings

import com.songguomusic.app.data.model.NavidromeStreamQuality

internal fun navidromeQualityLabel(quality: NavidromeStreamQuality): String = when (quality) {
    NavidromeStreamQuality.ORIGINAL -> "原品质"
    NavidromeStreamQuality.LOSSLESS -> "SQ 无损品质"
    NavidromeStreamQuality.HQ -> "HQ 高品质"
    NavidromeStreamQuality.HIGH -> "高品质"
    NavidromeStreamQuality.STANDARD -> "标准品质"
}
