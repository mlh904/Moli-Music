package com.songguomusic.app.ui.screens.home

import com.songguomusic.app.data.model.Song
import com.songguomusic.app.data.sources.NavidromeRecommendation
import java.time.LocalDate

/** One atomic publication: a cover cache identity can never trail a newly published song list. */
internal data class NavidromeHomeRecommendation(
    val serverId: String? = null,
    val songs: List<Song> = emptyList(),
    val mosaic: RecommendationMosaicSnapshot? = null,
)

/** The validated opaque owner and repository calendar-date cache window, never credentials. */
internal data class NavidromeRecommendationIdentity(
    val kind: NavidromeRecommendation,
    val serverId: String,
    val owner: String,
    val windowDate: LocalDate,
) {
    val mosaicIdentity: RecommendationMosaicIdentity
        get() = RecommendationMosaicIdentity(
            "NAVIDROME:$kind:${navidromeScopeId(serverId, owner)}", owner, windowDate)
}

private fun navidromeScopeId(serverId: String, owner: String): String =
    java.util.Base64.getUrlEncoder().withoutPadding()
        .encodeToString("$serverId:$owner".toByteArray(Charsets.UTF_8))

/** Empty/stale/other-server rows never gain a durable Home mosaic identity. */
internal fun navidromeHomeRecommendation(
    identity: NavidromeRecommendationIdentity,
    songs: List<Song>,
    currentWindow: LocalDate = LocalDate.now(),
): NavidromeHomeRecommendation {
    val rows = songs.toList()
    val mosaic = rows.takeIf {
        identity.windowDate == currentWindow && it.isNotEmpty() &&
            it.all { song -> song.dataSourceId == identity.serverId }
    }?.let { RecommendationMosaicSnapshot(identity.mosaicIdentity, it) }
    return NavidromeHomeRecommendation(identity.serverId, rows, mosaic)
}
