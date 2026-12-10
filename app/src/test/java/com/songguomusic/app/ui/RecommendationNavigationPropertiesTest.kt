package com.songguomusic.app.ui

import com.songguomusic.app.data.model.MusicSource
import com.songguomusic.app.ui.screens.home.NeteaseRecommendationCollection
import org.junit.Assert.*
import org.junit.Test
import kotlin.random.Random

class RecommendationNavigationPropertiesTest {
    @Test fun radarAlwaysOpensTheSelectedServersRealPlaylist() {
        val random=Random(9012)
        repeat(1000) {
            // Configured source IDs are opaque UUID-like values, independent of display labels.
            val id=java.util.UUID(random.nextLong(),random.nextLong()).toString()
            val radar=radarPlaylistId(MusicSource.NAVIDROME,NeteaseRecommendationCollection.RADAR,id)
            assertEquals("server:$id:__radar__",radar)
            assertNull(radarPlaylistId(MusicSource.NAVIDROME,NeteaseRecommendationCollection.DAILY,id))
            for(source in listOf(MusicSource.NETEASE,MusicSource.QQ,MusicSource.KUGOU))
                for(collection in NeteaseRecommendationCollection.entries)
                    assertEquals(Routes.recommendation(source,collection.name),recommendationRoute(source,collection,id))
        }
    }
}
