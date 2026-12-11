// Copyright 2018 The Android Open Source Project
// SPDX-License-Identifier: Apache-2.0
// Used icon subset from material-icons-extended 1.7.8; exact upstream path coordinates.
// Reproduce/verify with docs/round16/extract-material-icons.py. See assets/licenses/material-icons-NOTICE.txt.
package androidx.compose.material.icons.automirrored.filled

import androidx.compose.material.icons.Icons
import androidx.compose.ui.graphics.vector.ImageVector
import com.songguomusic.app.ui.icons.materialIcon

val Icons.AutoMirrored.Filled.Logout: ImageVector get() = cachedLogout
private val cachedLogout: ImageVector by lazy {
    materialIcon("AutoMirrored.Filled.Logout", true, "M17.0 7.0l-1.41 1.41L18.17 11.0H8.0v2.0h10.17l-2.58 2.58L17.0 17.0l5.0 -5.0ZM4.0 5.0h8.0V3.0H4.0c-1.1 0.0 -2.0 0.9 -2.0 2.0v14.0c0.0 1.1 0.9 2.0 2.0 2.0h8.0v-2.0H4.0V5.0Z")
}

val Icons.AutoMirrored.Filled.PlaylistAdd: ImageVector get() = cachedPlaylistAdd
private val cachedPlaylistAdd: ImageVector by lazy {
    materialIcon("AutoMirrored.Filled.PlaylistAdd", true, "M14.0 10.0H3.0v2.0h11.0V10.0ZM14.0 6.0H3.0v2.0h11.0V6.0ZM18.0 14.0v-4.0h-2.0v4.0h-4.0v2.0h4.0v4.0h2.0v-4.0h4.0v-2.0H18.0ZM3.0 16.0h7.0v-2.0H3.0V16.0Z")
}

val Icons.AutoMirrored.Filled.QueueMusic: ImageVector get() = cachedQueueMusic
private val cachedQueueMusic: ImageVector by lazy {
    materialIcon("AutoMirrored.Filled.QueueMusic", true, "M15.0 6.0H3.0v2.0h12.0V6.0ZM15.0 10.0H3.0v2.0h12.0V10.0ZM3.0 16.0h8.0v-2.0H3.0V16.0ZM17.0 6.0v8.18C16.69 14.07 16.35 14.0 16.0 14.0c-1.66 0.0 -3.0 1.34 -3.0 3.0s1.34 3.0 3.0 3.0s3.0 -1.34 3.0 -3.0V8.0h3.0V6.0H17.0Z")
}

val Icons.AutoMirrored.Filled.Sort: ImageVector get() = cachedSort
private val cachedSort: ImageVector by lazy {
    materialIcon("AutoMirrored.Filled.Sort", true, "M3.0 18.0h6.0v-2.0L3.0 16.0v2.0ZM3.0 6.0v2.0h18.0L21.0 6.0L3.0 6.0ZM3.0 13.0h12.0v-2.0L3.0 11.0v2.0Z")
}
