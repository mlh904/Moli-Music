package com.songguomusic.app.ui.screens.christmas

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.PathMeasure
import android.graphics.RadialGradient
import android.graphics.Shader

internal enum class Ornament { GIFT, BELL, BAUBLE, CANE, BOW }

internal fun ornamentBitmap(kind: Ornament): Bitmap {
    val bitmap = Bitmap.createBitmap(160, 160, Bitmap.Config.ARGB_8888)
    with(Canvas(bitmap)) {
        when (kind) {
            Ornament.GIFT -> gift()
            Ornament.BELL -> bell()
            Ornament.BAUBLE -> bauble()
            Ornament.CANE -> cane()
            Ornament.BOW -> bow()
        }
    }
    return bitmap
}

private const val CREAM = 0xfff6d7
private const val HONEY = 0xffc452
private const val RUBY = 0xcd1239
private const val WINE = 0x750c32

private fun ink(rgb: Int, opacity: Int = 255) = Paint(Paint.ANTI_ALIAS_FLAG).apply {
    color = rgb or (opacity shl 24)
}

private fun Paint.stroke(width: Float) = apply {
    style = Paint.Style.STROKE
    strokeWidth = width
    strokeCap = Paint.Cap.ROUND
    strokeJoin = Paint.Join.ROUND
}

private fun colors(rgb: IntArray) = IntArray(rgb.size) { Color.BLACK or rgb[it] }

private fun silk(left: Float, top: Float, right: Float, bottom: Float, vararg rgb: Int) = ink(CREAM).apply {
    shader = LinearGradient(left, top, right, bottom, colors(rgb), null, Shader.TileMode.CLAMP)
}

private fun gloss(cx: Float, cy: Float, radius: Float, vararg rgb: Int) = ink(CREAM).apply {
    shader = RadialGradient(cx, cy, radius, colors(rgb), null, Shader.TileMode.CLAMP)
}

private inline fun Canvas.mirrored(drawHalf: Canvas.() -> Unit) {
    drawHalf()
    save()
    scale(-1f, 1f, 80f, 80f)
    drawHalf()
    restore()
}

private fun Canvas.spark(cx: Float, cy: Float, size: Float) {
    val star = Path().apply {
        moveTo(cx, cy - size)
        quadTo(cx + size * .12f, cy - size * .14f, cx + size * .8f, cy)
        quadTo(cx + size * .12f, cy + size * .14f, cx, cy + size)
        quadTo(cx - size * .12f, cy + size * .14f, cx - size * .8f, cy)
        quadTo(cx - size * .12f, cy - size * .14f, cx, cy - size)
        close()
    }
    drawPath(star, ink(CREAM))
}

private fun Canvas.gift() {
    drawRoundRect(14f, 59f, 146f, 152f, 9f, 9f,
        silk(19f, 71f, 133f, 155f, 0xff7866, 0xf43343, RUBY, WINE))
    mirrored {
        spark(38f, 100f, 11f)
        spark(49f, 131f, 8f)
        drawCircle(28f, 122f, 3f, ink(HONEY))
        drawCircle(54f, 110f, 2.5f, ink(CREAM))
    }
    drawRoundRect(61f, 60f, 99f, 153f, 3f, 3f,
        silk(61f, 0f, 99f, 0f, 0xe89428, 0xffeb97, HONEY, 0xe98925))
    drawRect(14f, 68f, 146f, 84f, silk(0f, 68f, 0f, 84f, 0x6b1026, 0xdd4033).apply { alpha = 110 })
    drawRoundRect(5f, 40f, 155f, 75f, 7f, 7f,
        silk(0f, 40f, 0f, 75f, 0xffab83, 0xff5149, 0xed1d3e, 0x9b1031))
    drawRoundRect(59f, 40f, 101f, 75f, 3f, 3f,
        silk(0f, 40f, 0f, 75f, HONEY, CREAM, 0xffd25b, 0xe78222))
    drawLine(14f, 45f, 52f, 45f, ink(CREAM, 180).stroke(3f))
    mirrored {
        val loop = Path().apply {
            moveTo(81f, 41f)
            cubicTo(62f, -4f, 26f, -4f, 23f, 26f)
            cubicTo(21f, 45f, 54f, 44f, 81f, 41f)
            close()
        }
        drawPath(loop, silk(31f, 8f, 56f, 46f, 0xffef9e, HONEY, 0xffe783, 0xce651d))
        drawPath(Path().apply {
            moveTo(70f, 37f)
            cubicTo(48f, 12f, 32f, 17f, 33f, 28f)
            quadTo(34f, 38f, 70f, 37f)
        }, silk(35f, 20f, 44f, 39f, 0x8e3319, 0xe99223, 0xffdb69))
    }
    drawRoundRect(65f, 21f, 95f, 45f, 10f, 10f,
        gloss(74f, 25f, 24f, CREAM, HONEY, 0xd46b1d))
}

private fun Canvas.holly() {
    mirrored {
        drawPath(Path().apply {
            moveTo(80f, 29f)
            quadTo(67f, 35f, 59f, 42f)
            quadTo(55f, 32f, 41f, 33f)
            quadTo(45f, 23f, 31f, 13f)
            quadTo(49f, 17f, 53f, 6f)
            quadTo(60f, 17f, 69f, 13f)
            close()
        }, silk(60f, 9f, 49f, 37f, 0xafffd5, 0x26c59a, 0x006352))
        drawLine(45f, 19f, 73f, 28f, ink(0xbaffca, 175).stroke(2.5f))
    }
    for ((cx, cy) in listOf(80f to 15f, 69f to 30f, 91f to 30f)) {
        drawCircle(cx, cy, 12f, gloss(cx - 4f, cy - 5f, 17f, 0xff997c, 0xfc2440, WINE))
        drawCircle(cx - 4f, cy - 5f, 2.6f, ink(CREAM))
    }
}

private fun Canvas.bell() {
    val shell = Path().apply {
        moveTo(10f, 124f)
        cubicTo(10f, 113f, 27f, 111f, 30f, 74f)
        cubicTo(34f, 2f, 126f, 2f, 130f, 74f)
        cubicTo(133f, 111f, 150f, 113f, 150f, 124f)
        close()
    }
    drawPath(shell, silk(12f, 0f, 148f, 0f,
        0xc3631a, 0xffbb32, 0xffef9b, 0xffcf42, 0xf69218, 0xb5480d, 0xffbc49))
    drawPath(Path().apply {
        moveTo(42f, 77f)
        quadTo(44f, 56f, 55f, 49f)
    }, ink(CREAM, 210).stroke(7f))
    val trim = Path().apply {
        moveTo(24f, 98f)
        quadTo(80f, 86f, 136f, 98f)
    }
    drawPath(trim, ink(0x96391b, 170).stroke(7f))
    drawPath(trim, ink(0xffe484).stroke(3f))
    drawOval(9f, 106f, 151f, 142f, silk(0f, 106f, 0f, 142f, CREAM, HONEY, 0xc85f16))
    drawOval(16f, 114f, 144f, 137f, silk(0f, 114f, 0f, 137f, 0x56201b, 0xb84413))
    drawCircle(80f, 137f, 18f, gloss(74f, 131f, 24f, CREAM, 0xffb52c, 0xb54712))
    spark(51f, 67f, 14f)
    holly()
}

private fun Canvas.bauble() {
    drawCircle(80f, 88f, 68f, gloss(54f, 56f, 105f,
        0xb0fff0, 0x37dbbf, 0x079e96, 0x004562, 0x36d9bf))
    drawCircle(80f, 88f, 67f, ink(0xdbffea, 145).stroke(2f))
    val border = ink(HONEY).stroke(4f)
    drawPath(Path().apply {
        moveTo(21f, 57f)
        quadTo(80f, 30f, 139f, 57f)
        moveTo(21f, 119f)
        quadTo(80f, 146f, 139f, 119f)
    }, border)
    val branch = Path().apply {
        moveTo(80f, 54f)
        lineTo(80f, 88f)
        moveTo(70f, 62f)
        lineTo(80f, 71f)
        lineTo(90f, 62f)
    }
    val frost = ink(CREAM).stroke(5f)
    save()
    repeat(6) {
        drawPath(branch, frost)
        rotate(60f, 80f, 88f)
    }
    restore()
    drawCircle(80f, 88f, 7f, ink(HONEY))
    mirrored {
        spark(31f, 88f, 11f)
        drawCircle(35f, 71f, 3f, ink(CREAM))
        drawCircle(35f, 105f, 3f, ink(CREAM))
    }
    drawArc(23f, 31f, 137f, 145f, 205f, 34f, false, ink(0xffffff, 175).stroke(8f))
    drawArc(19f, 27f, 141f, 149f, 20f, 45f, false, ink(0xafffe6, 135).stroke(4f))
    drawRoundRect(56f, 5f, 104f, 30f, 7f, 7f,
        silk(56f, 0f, 104f, 0f, 0xcb6c19, CREAM, HONEY, 0xb95913, 0xffdf83))
    for (cx in 63..98 step 7) {
        drawLine(cx.toFloat(), 12f, cx.toFloat(), 24f, ink(0x9d4815, 120).stroke(3f))
    }
    drawRoundRect(53f, 24f, 107f, 32f, 4f, 4f, silk(0f, 24f, 0f, 32f, CREAM, 0xda791f))
}

private fun Canvas.cane() {
    save()
    translate(-5f, -9f)
    rotate(28f, 80f, 80f)
    val stick = Path().apply {
        moveTo(64f, 162f)
        lineTo(64f, 60f)
        arcTo(64f, 24f, 136f, 96f, 180f, 180f, false)
        lineTo(136f, 68f)
    }
    val sugar = ink(CREAM).stroke(37f)
    drawPath(stick, sugar)
    val outline = Path()
    sugar.getFillPath(stick, outline)
    clipPath(outline)
    val measure = PathMeasure(stick, false)
    val position = FloatArray(2)
    val tangent = FloatArray(2)
    fun Path.edge(start: Float, reverse: Boolean) {
        for (step in 0..12) {
            val offset = if (reverse) 21f - step * 3.5f else step * 3.5f - 21f
            measure.getPosTan(start + offset * .45f, position, tangent)
            val px = position[0] - tangent[1] * offset
            val py = position[1] + tangent[0] * offset
            if (step == 0 && !reverse) moveTo(px, py) else lineTo(px, py)
        }
    }
    val stripe = ink(0xf12541)
    for (start in 11..191 step 36) {
        drawPath(Path().apply {
            edge(start.toFloat(), false)
            edge(start + 18f, true)
            close()
        }, stripe)
    }
    drawPath(outline, ink(WINE, 70).stroke(10f))
    drawPath(outline, ink(WINE, 65).stroke(4f))
    drawPath(Path().apply {
        moveTo(57f, 163f)
        lineTo(57f, 60f)
        arcTo(57f, 17f, 143f, 103f, 180f, 159f, false)
    }, ink(0xffffff, 150).stroke(6f))
    restore()
    save()
    translate(54f, 74f)
    scale(.84f, .84f)
    translate(-80f, -25f)
    holly()
    restore()
}

private fun Canvas.bow() {
    mirrored {
        val tail = Path().apply {
            moveTo(69f, 60f)
            cubicTo(63f, 95f, 37f, 112f, 9f, 126f)
            lineTo(39f, 131f)
            lineTo(45f, 155f)
            cubicTo(70f, 133f, 81f, 101f, 82f, 64f)
            close()
        }
        drawPath(tail, silk(39f, 96f, 73f, 120f, WINE, 0xff514e, RUBY, WINE))
        drawPath(tail, ink(HONEY).stroke(2.5f))
        drawPath(Path().apply {
            moveTo(48f, 139f)
            quadTo(68f, 112f, 69f, 88f)
        }, ink(0xff9580, 165).stroke(3f))
    }
    mirrored {
        val wing = Path().apply {
            moveTo(81f, 48f)
            cubicTo(53f, 16f, 16f, -14f, 9f, 31f)
            cubicTo(6f, 50f, -1f, 86f, 23f, 91f)
            quadTo(47f, 95f, 81f, 71f)
            close()
        }
        drawPath(wing, silk(23f, 9f, 50f, 92f, 0xff9673, 0xff4148, RUBY, WINE, 0xf33c47))
        drawPath(wing, ink(0xffcb78).stroke(2.5f))
        drawPath(Path().apply {
            moveTo(69f, 65f)
            cubicTo(43f, 55f, 14f, 55f, 14f, 74f)
            cubicTo(15f, 94f, 45f, 84f, 69f, 65f)
        }, silk(28f, 59f, 28f, 85f, 0x560929, 0x9b1036, 0xff6653))
        drawPath(Path().apply {
            moveTo(70f, 58f)
            quadTo(42f, 29f, 24f, 34f)
            quadTo(42f, 37f, 70f, 58f)
        }, ink(0xffc09b, 175))
        drawPath(Path().apply {
            moveTo(18f, 29f)
            quadTo(21f, 5f, 42f, 24f)
        }, ink(CREAM, 170).stroke(4f))
    }
    drawRoundRect(59f, 38f, 101f, 86f, 14f, 14f,
        silk(59f, 40f, 99f, 84f, CREAM, HONEY, 0xb75216, 0xffdd77))
    drawRoundRect(64f, 42f, 96f, 81f, 11f, 11f,
        gloss(73f, 49f, 32f, 0xff9e7b, 0xff3644, 0x980d30))
    spark(74f, 52f, 8f)
}
