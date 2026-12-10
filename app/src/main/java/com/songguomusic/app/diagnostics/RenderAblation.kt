package com.songguomusic.app.diagnostics

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.songguomusic.app.BuildConfig

/** In-memory instrumentation switches. Default/release behavior keeps every visual. */
internal object RenderAblation {
    enum class Factor { NONE, MOSAIC, BLUR, PAGER, CHROME }
    var factor by mutableStateOf(Factor.NONE)
        private set

    fun select(value: Factor) {
        check(value == Factor.NONE || BuildConfig.DEBUG || BuildConfig.SONG_RENDER_OBSERVATION) {
            "Ablation requires a diagnostic build"
        }
        factor = value
    }

    fun omits(value: Factor): Boolean =
        (BuildConfig.DEBUG || BuildConfig.SONG_RENDER_OBSERVATION) && factor == value && value != Factor.NONE
}
