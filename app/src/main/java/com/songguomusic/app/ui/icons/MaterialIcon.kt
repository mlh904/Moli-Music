// Copyright 2018 The Android Open Source Project
// SPDX-License-Identifier: Apache-2.0
package com.songguomusic.app.ui.icons

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.addPathNodes
import androidx.compose.ui.unit.dp

/** Builds the pinned upstream vectors once; getters retain their cached ImageVector. */
internal fun materialIcon(name: String, mirrored: Boolean, vararg paths: String): ImageVector =
    ImageVector.Builder(name, 24.dp, 24.dp, 24f, 24f, autoMirror = mirrored).apply {
        paths.forEach { path ->
            addPath(
                pathData = addPathNodes(path),
                fill = SolidColor(Color.Black),
                strokeLineWidth = 1f,
                strokeLineCap = StrokeCap.Butt,
                strokeLineJoin = StrokeJoin.Bevel,
                strokeLineMiter = 1f,
            )
        }
    }.build()
