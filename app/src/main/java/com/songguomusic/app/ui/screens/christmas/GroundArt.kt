package com.songguomusic.app.ui.screens.christmas

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RadialGradient
import android.graphics.Shader

private const val FROST = 0xffe8faff.toInt()
private const val GOLD = 0xffffdda0.toInt()
private const val NIGHT = 0xff20334e.toInt()
private const val ROSE = 0xd8cc647b.toInt()

internal fun groundArt(): Bitmap = Bitmap.createBitmap(900, 250, Bitmap.Config.ARGB_8888).also {
    val canvas = Canvas(it)
    val ink = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
    }
    canvas.drawSnowman(ink)
    canvas.drawFawn(ink)
    canvas.drawParcel(ink, 251f, 209f, 1f, ROSE, GOLD)
    canvas.drawParcel(ink, 321f, 224f, .72f, 0xce64cbbd.toInt(), FROST)
    canvas.drawParcel(ink, 595f, 215f, .85f, 0xd2ab99dc.toInt(), GOLD)
}

private fun Paint.tint(color: Int, width: Float = 0f) {
    shader = null
    this.color = color
    style = if (width > 0f) Paint.Style.STROKE else Paint.Style.FILL
    strokeWidth = width
}

private fun Paint.satin(left: Float, right: Float, shade: Int, light: Int) {
    tint(FROST)
    shader = LinearGradient(left, 0f, right, 0f,
        intArrayOf(shade, light, shade, light, shade),
        floatArrayOf(0f, .25f, .58f, .87f, 1f), Shader.TileMode.CLAMP)
}

private fun Canvas.glow(ink: Paint, x: Float, y: Float, radius: Float, color: Int) {
    ink.tint(FROST)
    ink.shader = RadialGradient(x, y, radius, color, color and 0xffffff, Shader.TileMode.CLAMP)
    drawCircle(x, y, radius, ink)
    ink.shader = null
}

private fun Canvas.spark(ink: Paint, x: Float, y: Float, radius: Float, color: Int = FROST) {
    glow(ink, x, y, radius * 5f, (color and 0xffffff) or 0x6a000000)
    ink.tint(color)
    drawCircle(x, y, radius, ink)
}

private fun Canvas.reflection(ink: Paint, x: Float, y: Float, radius: Float) {
    save()
    translate(x, y)
    scale(1f, .19f)
    glow(ink, 0f, 0f, radius, 0x790b2242)
    glow(ink, 0f, 14f, radius * .72f, 0x5890fff1)
    restore()
}

private fun Canvas.drawParcel(ink: Paint, center: Float, bottom: Float, size: Float, wrap: Int, ribbon: Int) {
    save()
    translate(center, bottom)
    scale(size, size)
    reflection(ink, 0f, 0f, 62f)
    glow(ink, -4f, -44f, 65f, 0x47ffdfb0)
    ink.tint(FROST)
    ink.shader = LinearGradient(-42f, -60f, 36f, 6f,
        intArrayOf(0xcce1faff.toInt(), wrap, 0xcc292949.toInt()), null, Shader.TileMode.CLAMP)
    drawRoundRect(-42f, -60f, 42f, 0f, 3f, 3f, ink)
    ink.tint(0x48202647)
    drawRect(23f, -53f, 42f, -2f, ink)
    ink.satin(-46f, 46f, 0xd3382c50.toInt(), wrap)
    drawRoundRect(-46f, -66f, 46f, -52f, 3f, 3f, ink)
    ink.tint(0xbfffe5c3.toInt(), 1.6f)
    drawLine(-43f, -65f, 43f, -65f, ink)
    drawLine(-41f, -52f, 41f, -52f, ink)
    ink.satin(-10f, 2f, 0xde975974.toInt(), ribbon)
    drawRect(-10f, -66f, 2f, 0f, ink)
    ink.tint(ribbon, 2.3f)
    for (side in intArrayOf(-1, 1)) {
        save()
        translate(-4f, -66f)
        scale(side.toFloat(), 1f)
        drawPath(Path().apply {
            moveTo(0f, 0f)
            cubicTo(24f, -36f, 46f, -5f, 0f, 0f)
            quadTo(13f, 5f, 17f, 18f)
        }, ink)
        restore()
    }
    spark(ink, -4f, -67f, 3.6f, ribbon)
    spark(ink, -36f, -65f, 1.9f)
    spark(ink, 22f, -35f, 1.5f, ribbon)
    spark(ink, 14f, -28f, 1f)
    restore()
}

private fun Canvas.drawSnowman(ink: Paint) {
    reflection(ink, 113f, 203f, 83f)
    glow(ink, 112f, 112f, 108f, 0x5886efef)
    ink.tint(0xdb9acdcf.toInt(), 2.8f)
    drawPath(Path().apply {
        moveTo(88f, 154f)
        quadTo(49f, 128f, 33f, 114f)
        moveTo(51f, 128f)
        lineTo(49f, 109f)
        moveTo(142f, 152f)
        quadTo(168f, 138f, 189f, 116f)
        moveTo(175f, 130f)
        lineTo(176f, 115f)
    }, ink)
    spark(ink, 33f, 114f, 2f)
    spark(ink, 189f, 116f, 2.7f, GOLD)
    for (center in intArrayOf(155, 85)) {
        val radius = if (center == 155) 52f else 39f
        ink.tint(FROST)
        ink.shader = RadialGradient(99f, center - 17f, radius * 1.44f,
            intArrayOf(FROST, 0xdcace1ef.toInt(), 0xaf567ca8.toInt(), 0xd99eece2.toInt()),
            floatArrayOf(0f, .52f, .86f, 1f), Shader.TileMode.CLAMP)
        drawCircle(113f, center.toFloat(), radius, ink)
    }
    ink.tint(NIGHT)
    drawCircle(109f, 84f, 2.7f, ink)
    drawCircle(134f, 84f, 2.7f, ink)
    drawCircle(119f, 147f, 3f, ink)
    drawCircle(119f, 165f, 2.6f, ink)
    ink.tint(FROST)
    ink.shader = LinearGradient(121f, 90f, 143f, 96f, ROSE, GOLD, Shader.TileMode.CLAMP)
    drawPath(Path().apply {
        moveTo(121f, 89f)
        lineTo(145f, 94f)
        quadTo(116f, 102f, 121f, 89f)
    }, ink)
    ink.satin(76f, 150f, 0xed652343.toInt(), ROSE)
    drawPath(Path().apply {
        moveTo(80f, 107f)
        quadTo(113f, 122f, 146f, 108f)
        quadTo(158f, 123f, 139f, 126f)
        quadTo(120f, 132f, 100f, 127f)
        quadTo(98f, 149f, 79f, 162f)
        lineTo(71f, 151f)
        quadTo(86f, 140f, 87f, 124f)
        quadTo(71f, 120f, 80f, 107f)
    }, ink)
    ink.tint(0xcdffdda0.toInt(), 1.6f)
    drawPath(Path().apply {
        moveTo(82f, 118f)
        quadTo(114f, 132f, 146f, 120f)
    }, ink)
    save()
    rotate(-10f, 110f, 65f)
    ink.satin(77f, 145f, 0xec263653.toInt(), 0xe875b7c6.toInt())
    drawPath(Path().apply {
        moveTo(77f, 62f)
        cubicTo(78f, 15f, 124f, 35f, 136f, 22f)
        quadTo(148f, 41f, 144f, 62f)
    }, ink)
    ink.satin(70f, 150f, 0xf14d688d.toInt(), FROST)
    drawRoundRect(71f, 56f, 150f, 69f, 6f, 6f, ink)
    spark(ink, 136f, 22f, 5f, GOLD)
    restore()
    spark(ink, 91f, 122f, 2.8f, GOLD)
    spark(ink, 151f, 162f, 1.7f)
    spark(ink, 144f, 175f, 1.2f)
    spark(ink, 132f, 181f, 2f)
}

private fun Canvas.drawFawn(ink: Paint) {
    reflection(ink, 774f, 202f, 98f)
    glow(ink, 739f, 104f, 96f, 0x4affcf98)
    for (side in intArrayOf(-1, 1)) {
        save()
        translate(717f, 80f)
        scale(side.toFloat(), 1f)
        ink.tint(0xeaffdda0.toInt(), 2.6f)
        drawPath(Path().apply {
            moveTo(11f, 0f)
            quadTo(34f, -29f, 28f, -52f)
            moveTo(24f, -21f)
            quadTo(17f, -30f, 18f, -41f)
            moveTo(29f, -36f)
            quadTo(38f, -38f, 44f, -48f)
        }, ink)
        spark(ink, 28f, -52f, 2.6f, GOLD)
        spark(ink, 44f, -48f, 1.7f)
        restore()
    }
    for (leg in intArrayOf(756, 803, 738, 820)) {
        val front = leg < 780
        val near = leg == 738 || leg == 820
        val knee = leg + if (front) -3f else 6f
        val hoof = leg + if (near) -6f else 6f
        ink.tint(if (near) 0xe7d2a78e.toInt() else 0xce896f82.toInt())
        drawPath(Path().apply {
            moveTo(leg - 8f, 150f)
            lineTo(knee - 4f, 179f)
            lineTo(hoof - 3f, 201f)
            lineTo(hoof + 2f, 201f)
            lineTo(knee + 3f, 179f)
            lineTo(leg + 7f, 150f)
        }, ink)
    }
    ink.tint(FROST)
    ink.shader = LinearGradient(742f, 68f, 713f, 170f,
        intArrayOf(GOLD, 0xedc48c80.toInt(), 0xc7735270.toInt(), 0xd17ccac5.toInt()),
        null, Shader.TileMode.CLAMP)
    drawPath(Path().apply {
        moveTo(675f, 100f)
        quadTo(691f, 92f, 696f, 78f)
        quadTo(672f, 75f, 669f, 57f)
        quadTo(690f, 57f, 703f, 70f)
        quadTo(716f, 61f, 730f, 70f)
        quadTo(746f, 53f, 770f, 57f)
        quadTo(760f, 78f, 734f, 80f)
        cubicTo(741f, 144f, 793f, 99f, 828f, 126f)
        quadTo(839f, 113f, 854f, 113f)
        quadTo(848f, 130f, 834f, 137f)
        cubicTo(840f, 177f, 812f, 163f, 779f, 168f)
        cubicTo(716f, 179f, 726f, 139f, 707f, 111f)
        quadTo(684f, 121f, 675f, 100f)
    }, ink)
    ink.tint(GOLD, 1.8f)
    drawPath(Path().apply {
        moveTo(734f, 80f)
        cubicTo(741f, 144f, 793f, 99f, 828f, 126f)
    }, ink)
    ink.tint(NIGHT)
    drawCircle(707f, 86f, 3.2f, ink)
    drawCircle(676f, 101f, 4.3f, ink)
    ink.tint(ROSE, 5f)
    drawLine(717f, 129f, 746f, 114f, ink)
    spark(ink, 721f, 134f, 4.5f, GOLD)
    spark(ink, 760f, 131f, 1.6f)
    spark(ink, 776f, 135f, 2.8f, GOLD)
    spark(ink, 788f, 145f, 1.8f)
    spark(ink, 798f, 128f, 2.1f)
    spark(ink, 813f, 135f, 1.4f, GOLD)
}
