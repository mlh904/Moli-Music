package com.songguomusic.app.ui.screens.home

/** Keep the existing tiles until a replacement has actually decoded for this identity. */
internal data class MosaicPresentation(
    val key: String?,
    val decodedKey: String? = null,
) {
    val showTiles: Boolean get() = key == null || decodedKey != key
    fun decoded(requestKey: String): MosaicPresentation =
        if (requestKey == key) copy(decodedKey = requestKey) else this
    fun failed(requestKey: String): MosaicPresentation =
        if (requestKey == key) copy(decodedKey = null) else this
}
