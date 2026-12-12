package com.songguomusic.app.data.prefs

import androidx.datastore.preferences.core.intPreferencesKey

internal val cacheCapacityChoicesMb = listOf(512, 1024, 2048, 4096)
internal val artworkConcurrencyChoices = listOf(2, 4, 8, 12)
internal fun cacheCapacityMb(value: Int?) = value?.takeIf { it in cacheCapacityChoicesMb } ?: 1024
internal fun artworkConcurrency(value: Int?) = value?.takeIf { it in artworkConcurrencyChoices } ?: 12

internal object CachePreferenceKeys {
    val artworkCapacity = intPreferencesKey("artwork_cache_capacity_mb_v1")
    val artworkConcurrency = intPreferencesKey("artwork_request_concurrency_v1")
}
