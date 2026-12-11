package com.songguomusic.app.ui.screens.mine

/** Saved as one state so a fold cannot leave the two old presentation flags out of sync. */
internal enum class SourceListPresentation {
    QUICK,
    FULL_RETURNABLE,
    FULL_FIXED,
}

internal fun sourceListIsComplete(presentation: SourceListPresentation, signedInCount: Int): Boolean =
    presentation != SourceListPresentation.QUICK || signedInCount == 0

internal fun sourceListCanExpand(
    presentation: SourceListPresentation,
    signedInCount: Int,
    enabled: Boolean,
    busy: Boolean,
): Boolean = enabled && !busy && presentation == SourceListPresentation.QUICK && signedInCount > 0

internal fun sourceListCanFold(
    presentation: SourceListPresentation,
    signedInCount: Int,
    enabled: Boolean,
    busy: Boolean,
): Boolean = enabled && !busy && signedInCount > 0 &&
    presentation == SourceListPresentation.FULL_RETURNABLE

internal fun expandSourceList(presentation: SourceListPresentation): SourceListPresentation =
    if (presentation == SourceListPresentation.QUICK) SourceListPresentation.FULL_RETURNABLE else presentation

internal fun sourceListForLogin(presentation: SourceListPresentation): SourceListPresentation =
    if (presentation == SourceListPresentation.QUICK) SourceListPresentation.FULL_FIXED else presentation

