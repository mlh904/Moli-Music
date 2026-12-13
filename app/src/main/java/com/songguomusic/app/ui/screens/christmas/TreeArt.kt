package com.songguomusic.app.ui.screens.christmas

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.Shader
import kotlin.math.cos
import kotlin.math.sin

internal class TreeArt {
    val ornaments = Array(Ornament.entries.size) { ornamentBitmap(Ornament.entries[it]) }
    val star = facetedStar()
}

private fun facetedStar(): Bitmap {
    val bitmap = Bitmap.createBitmap(256, 256, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bitmap)
    canvas.translate(128f, 128f)
    val ink = Paint(Paint.ANTI_ALIAS_FLAG)
    val facet = Path()
    val shades = intArrayOf(0xfffffbd4.toInt(), 0xffffbb34.toInt(), 0xffffdc68.toInt(), 0xffe98219.toInt(),
        0xffffac22.toInt(), 0xffffde60.toInt(), 0xfff58e20.toInt(), 0xffffe789.toInt(), 0xfffffaac.toInt(), 0xffffb12c.toInt())
    for (index in shades.indices) {
        val angle = TAU * index / 10
        val next = angle + TAU / 10
        val outer = if (index % 2 == 0) 125f else 57f
        val inner = 182f - outer
        facet.rewind()
        facet.moveTo(0f, 0f)
        facet.lineTo(sin(angle) * outer, -cos(angle) * outer)
        facet.lineTo(sin(next) * inner, -cos(next) * inner)
        facet.close()
        ink.shader = LinearGradient(0f, 0f, sin(angle) * outer, -cos(angle) * outer, shades[index],
            if (index % 2 == 0) 0xfffffff1.toInt() else 0xffffc139.toInt(), Shader.TileMode.CLAMP)
        ink.style = Paint.Style.FILL_AND_STROKE
        ink.strokeWidth = 1f
        canvas.drawPath(facet, ink)
    }
    return bitmap
}
