package com.songguomusic.app.ui.screens.christmas

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RadialGradient
import android.graphics.Shader

private const val FROST = 0xffe8f6ff.toInt()
private const val COAL = 0xff252337.toInt()
private const val BERRY = 0xffb63746.toInt()
private const val GOLD = 0xffffd18a.toInt()
private const val SHADOW = 0x47375479

internal fun groundArt(): Bitmap = Bitmap.createBitmap(900, 250, Bitmap.Config.ARGB_8888).also {
    val canvas = Canvas(it)
    val ink = Paint(Paint.ANTI_ALIAS_FLAG).apply { strokeCap = Paint.Cap.ROUND }
    canvas.drawSnowman(ink)
    canvas.drawFawn(ink)
    canvas.drawParcel(ink, 251f, 209f, 1f, BERRY, GOLD)
    canvas.drawParcel(ink, 321f, 224f, .72f, 0xff246677.toInt(), FROST)
    canvas.drawParcel(ink, 595f, 215f, .85f, 0xffcf884e.toInt(), BERRY)
}

private fun Canvas.drawParcel(ink: Paint, center: Float, bottom: Float, size: Float, wrap: Int, ribbon: Int) {
    save()
    translate(center, bottom)
    scale(size, size)
    ink.color = SHADOW
    drawOval(-53f, -8f, 57f, 8f, ink)
    ink.color = wrap
    drawRoundRect(-42f, -60f, 42f, 0f, 5f, 5f, ink)
    ink.color = 0x50271938
    drawRect(22f, -56f, 42f, -2f, ink)
    drawRect(-42f, -56f, 42f, -48f, ink)
    ink.color = wrap
    drawRoundRect(-46f, -66f, 46f, -52f, 4f, 4f, ink)
    ink.color = FROST
    drawOval(-46f, -70f, -12f, -63f, ink)
    drawOval(14f, -69f, 45f, -63f, ink)
    ink.color = ribbon
    drawRect(-10f, -66f, 3f, 0f, ink)
    ink.style = Paint.Style.STROKE
    ink.strokeWidth = 5f
    for (side in intArrayOf(-1, 1)) {
        rotate(side * -32f, -4f, -67f)
        val loop = -4f + side * 12f
        drawOval(loop - 12f, -74f, loop + 12f, -60f, ink)
        rotate(side * 32f, -4f, -67f)
    }
    ink.style = Paint.Style.FILL
    restore()
}

private fun Canvas.drawSnowman(ink: Paint) {
    ink.color = SHADOW
    drawOval(41f, 192f, 189f, 214f, ink)
    ink.color = 0xff53343a.toInt()
    ink.strokeWidth = 5f
    drawLine(88f, 154f, 33f, 114f, ink)
    drawLine(50f, 126f, 49f, 109f, ink)
    drawLine(142f, 152f, 189f, 116f, ink)
    ink.color = -1
    for (center in intArrayOf(155, 85)) {
        val radius = if (center == 155) 52f else 39f
        ink.shader = RadialGradient(98f, center - 19f, radius * 1.48f,
            intArrayOf(-1, FROST, 0xff8baacf.toInt()), null, Shader.TileMode.CLAMP)
        drawCircle(113f, center.toFloat(), radius, ink)
    }
    ink.shader = null
    ink.color = COAL
    drawCircle(109f, 84f, 3.8f, ink)
    drawCircle(135f, 84f, 3.8f, ink)
    drawCircle(119f, 147f, 4f, ink)
    drawCircle(119f, 169f, 4f, ink)
    ink.color = 0xffec843e.toInt()
    drawPath(Path().apply {
        moveTo(121f, 89f)
        lineTo(156f, 95f)
        lineTo(121f, 99f)
        close()
    }, ink)
    ink.color = BERRY
    drawRoundRect(77f, 111f, 149f, 129f, 9f, 9f, ink)
    drawRoundRect(86f, 119f, 101f, 162f, 5f, 5f, ink)
    save()
    rotate(-10f, 110f, 65f)
    drawRoundRect(77f, 25f, 143f, 73f, 26f, 26f, ink)
    ink.color = FROST
    drawCircle(104f, 22f, 12f, ink)
    drawRoundRect(70f, 56f, 150f, 72f, 8f, 8f, ink)
    restore()
}

private fun Canvas.drawFawn(ink: Paint) {
    ink.color = SHADOW
    drawOval(685f, 193f, 862f, 211f, ink)
    ink.color = 0xff643b36.toInt()
    ink.strokeWidth = 10f
    for (leg in intArrayOf(738, 756, 803, 820)) {
        drawLine(leg.toFloat(), 155f, leg + (leg % 3 - 1) * 6f, 199f, ink)
    }
    ink.strokeWidth = 6f
    for (side in intArrayOf(-1, 1)) {
        val tip = 717f + side * 28f
        drawLine(717f + side * 12f, 80f, tip, 28f, ink)
        drawLine(tip - side * 6f, 48f, tip + side * 12f, 37f, ink)
    }
    ink.color = 0xffbf7748.toInt()
    drawOval(810f, 117f, 854f, 139f, ink)
    drawOval(720f, 118f, 835f, 174f, ink)
    ink.strokeWidth = 37f
    drawLine(744f, 146f, 720f, 94f, ink)
    drawOval(667f, 61f, 709f, 83f, ink)
    drawOval(729f, 58f, 772f, 80f, ink)
    drawCircle(717f, 89f, 34f, ink)
    ink.color = 0xffffdfb2.toInt()
    drawOval(673f, 93f, 719f, 118f, ink)
    drawCircle(772f, 134f, 5f, ink)
    drawCircle(790f, 145f, 4f, ink)
    drawCircle(805f, 133f, 5f, ink)
    ink.color = COAL
    drawCircle(708f, 85f, 5f, ink)
    drawCircle(676f, 101f, 7f, ink)
    ink.color = BERRY
    ink.strokeWidth = 10f
    drawLine(714f, 132f, 750f, 116f, ink)
    ink.color = GOLD
    drawCircle(718f, 139f, 7f, ink)
}
