package com.songguomusic.app.ui.screens.settings

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** Put the thread boundary at the read entry, so every caller (including refresh) inherits it. */
internal suspend fun <T> readCacheStatsOffMainThread(read: () -> T): T = withContext(Dispatchers.IO) { read() }
