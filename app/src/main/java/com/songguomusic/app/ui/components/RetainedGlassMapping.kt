package com.songguomusic.app.ui.components

import androidx.compose.ui.unit.IntSize

/** Keep one successful sampling transform through a page's transient placement gap. */
internal class RetainedGlassMapping {
    private var producer: Any? = null
    private var sourceSize = IntSize.Zero
    private var consumerSize = IntSize.Zero
    private var padding = 0
    private var affine: MenuBackdropAffine? = null

    fun resolve(
        source: Any,
        sourceSize: IntSize,
        consumerSize: IntSize,
        updatesAllowed: Boolean,
        padding: Int = 0,
        // A dock lens moves independently of the page: its valid live map must keep tracking it.
        preferRetained: Boolean = true,
        live: () -> MenuBackdropAffine?,
    ): MenuBackdropAffine? {
        if (sourceSize.width <= 0 || sourceSize.height <= 0 ||
            consumerSize.width <= 0 || consumerSize.height <= 0) {
            producer = null
            affine = null
            return null
        }
        val sameGeometry = producer === source && this.sourceSize == sourceSize &&
            this.consumerSize == consumerSize && this.padding == padding
        if (!updatesAllowed && preferRetained && sameGeometry && affine != null) return affine
        val next = live()
        if (next == null && !updatesAllowed && sameGeometry) return affine
        producer = if (next != null) source else null
        this.sourceSize = sourceSize
        this.consumerSize = consumerSize
        this.padding = padding
        affine = next
        return next
    }
}
