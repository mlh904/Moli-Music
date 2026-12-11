// Copyright 2018 The Android Open Source Project
// SPDX-License-Identifier: Apache-2.0
// Used icon subset from material-icons-extended 1.7.8; exact upstream path coordinates.
// Reproduce/verify with docs/round16/extract-material-icons.py. See assets/licenses/material-icons-NOTICE.txt.
package androidx.compose.material.icons.outlined

import androidx.compose.material.icons.Icons
import androidx.compose.ui.graphics.vector.ImageVector
import com.songguomusic.app.ui.icons.materialIcon

val Icons.Outlined.DeleteOutline: ImageVector get() = cachedDeleteOutline
private val cachedDeleteOutline: ImageVector by lazy {
    materialIcon("Outlined.DeleteOutline", false, "M6.0 19.0c0.0 1.1 0.9 2.0 2.0 2.0h8.0c1.1 0.0 2.0 -0.9 2.0 -2.0L18.0 7.0L6.0 7.0v12.0ZM8.0 9.0h8.0v10.0L8.0 19.0L8.0 9.0ZM15.5 4.0l-1.0 -1.0h-5.0l-1.0 1.0L5.0 4.0v2.0h14.0L19.0 4.0h-3.5Z")
}

val Icons.Outlined.GridView: ImageVector get() = cachedGridView
private val cachedGridView: ImageVector by lazy {
    materialIcon("Outlined.GridView", false, "M3.0 3.0v8.0h8.0V3.0H3.0ZM9.0 9.0H5.0V5.0h4.0V9.0ZM3.0 13.0v8.0h8.0v-8.0H3.0ZM9.0 19.0H5.0v-4.0h4.0V19.0ZM13.0 3.0v8.0h8.0V3.0H13.0ZM19.0 9.0h-4.0V5.0h4.0V9.0ZM13.0 13.0v8.0h8.0v-8.0H13.0ZM19.0 19.0h-4.0v-4.0h4.0V19.0Z")
}

val Icons.Outlined.History: ImageVector get() = cachedHistory
private val cachedHistory: ImageVector by lazy {
    materialIcon("Outlined.History", false, "M13.0 3.0c-4.97 0.0 -9.0 4.03 -9.0 9.0L1.0 12.0l3.89 3.89l0.07 0.14L9.0 12.0L6.0 12.0c0.0 -3.87 3.13 -7.0 7.0 -7.0s7.0 3.13 7.0 7.0s-3.13 7.0 -7.0 7.0c-1.93 0.0 -3.68 -0.79 -4.94 -2.06l-1.42 1.42C8.27 19.99 10.51 21.0 13.0 21.0c4.97 0.0 9.0 -4.03 9.0 -9.0s-4.03 -9.0 -9.0 -9.0ZM12.0 8.0v5.0l4.25 2.52l0.77 -1.28l-3.52 -2.09L13.5 8.0Z")
}

val Icons.Outlined.ViewAgenda: ImageVector get() = cachedViewAgenda
private val cachedViewAgenda: ImageVector by lazy {
    materialIcon("Outlined.ViewAgenda", false, "M19.0 13.0H5.0c-1.1 0.0 -2.0 0.9 -2.0 2.0v4.0c0.0 1.1 0.9 2.0 2.0 2.0h14.0c1.1 0.0 2.0 -0.9 2.0 -2.0v-4.0C21.0 13.9 20.1 13.0 19.0 13.0ZM19.0 19.0H5.0v-4.0h14.0V19.0Z", "M19.0 3.0H5.0C3.9 3.0 3.0 3.9 3.0 5.0v4.0c0.0 1.1 0.9 2.0 2.0 2.0h14.0c1.1 0.0 2.0 -0.9 2.0 -2.0V5.0C21.0 3.9 20.1 3.0 19.0 3.0ZM19.0 9.0H5.0V5.0h14.0V9.0Z")
}
