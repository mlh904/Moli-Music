package com.songguomusic.app.ui

import com.songguomusic.app.data.model.MusicSource
import com.songguomusic.app.ui.screens.home.NeteaseRecommendationCollection

/** Pure destination identity, shared by navigation and randomized routing regression tests. */
internal fun radarPlaylistId(source: MusicSource, collection: NeteaseRecommendationCollection, navidromeId: String?): String? =
    if (source == MusicSource.NAVIDROME && collection == NeteaseRecommendationCollection.RADAR && !navidromeId.isNullOrBlank())
        "server:$navidromeId:__radar__"
    else null

/** Keep Navidrome's real radar playlist on its native playlist page. */
internal fun recommendationRoute(source: MusicSource, collection: NeteaseRecommendationCollection, navidromeId: String?): String =
    radarPlaylistId(source, collection, navidromeId)?.let { Routes.platformPlaylist(source.name, it) }
        ?: Routes.recommendation(source, collection.name)
