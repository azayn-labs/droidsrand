package com.azayn.standby.clocks

import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF

/** Our own fat, round-ended digits: a centre line per digit, thickened. One unit is the digit's full height. */
class FloatDigit(val outline: Path, val width: Float)

private const val STROKE = 0.215f
private const val EDGE = STROKE / 2

private val pen = Paint().apply {
    style = Paint.Style.STROKE
    strokeWidth = STROKE
    strokeCap = Paint.Cap.ROUND
    strokeJoin = Paint.Join.ROUND
}

private fun digit(width: Float, vararg strokes: Path.() -> Unit): FloatDigit {
    val outline = Path()
    strokes.forEach { draw ->
        // Thicken at 100x: Android flattens curves for on-screen sizes, so tiny paths come out jagged.
        val big = Path().apply(draw).apply { transform(scaling(100f)) }
        val fat = Path()
        Paint(pen).apply { strokeWidth = STROKE * 100 }.getFillPath(big, fat)
        fat.transform(scaling(0.01f))
        outline.op(fat, Path.Op.UNION)
    }
    return FloatDigit(outline, width)
}

private fun scaling(by: Float) = android.graphics.Matrix().apply { setScale(by, by) }
private fun Path.oval(x: Float, y: Float, rx: Float, ry: Float) = addOval(RectF(x - rx, y - ry, x + rx, y + ry), Path.Direction.CW)

val FloatDigits: List<FloatDigit> by lazy {
    listOf(
        digit(0.76f, { oval(0.38f, 0.5f, 0.27f, 0.5f - EDGE) }),
        digit(0.55f, { moveTo(EDGE, 0.30f); quadTo(0.30f, 0.19f, 0.40f, EDGE + 0.01f); lineTo(0.42f, 1 - EDGE) }),
        digit(0.77f, {
            moveTo(0.12f, 0.31f)
            cubicTo(0.16f, 0.03f, 0.63f, 0.04f, 0.63f, 0.34f)
            cubicTo(0.63f, 0.52f, 0.36f, 0.68f, 0.13f, 1 - EDGE)
            lineTo(0.66f, 1 - EDGE)
        }),
        digit(0.76f, {
            moveTo(0.13f, 0.25f)
            cubicTo(0.20f, 0.05f, 0.61f, 0.05f, 0.61f, 0.29f)
            cubicTo(0.61f, 0.43f, 0.48f, 0.48f, 0.34f, 0.48f)
            cubicTo(0.52f, 0.48f, 0.65f, 0.55f, 0.65f, 0.69f)
            cubicTo(0.65f, 0.96f, 0.19f, 0.97f, 0.11f, 0.73f)
        }),
        digit(0.94f,
            { moveTo(0.67f, EDGE); lineTo(0.12f, 0.71f); lineTo(0.83f, 0.71f) },
            { moveTo(0.67f, EDGE); lineTo(0.67f, 1 - EDGE) },
        ),
        digit(0.76f, {
            moveTo(0.60f, EDGE); lineTo(0.22f, EDGE); lineTo(0.17f, 0.46f)
            cubicTo(0.32f, 0.35f, 0.65f, 0.37f, 0.65f, 0.63f)
            cubicTo(0.65f, 0.96f, 0.19f, 0.97f, 0.11f, 0.76f)
        }),
        digit(0.76f,
            { moveTo(0.55f, EDGE); cubicTo(0.32f, 0.17f, 0.11f, 0.38f, 0.11f, 0.64f) },
            { oval(0.38f, 0.64f, 0.27f, 0.36f - EDGE) },
        ),
        digit(0.72f, { moveTo(EDGE, EDGE); lineTo(0.61f, EDGE); cubicTo(0.46f, 0.36f, 0.34f, 0.62f, 0.29f, 1 - EDGE) }),
        digit(0.76f, { oval(0.38f, 0.295f, 0.22f, 0.295f - EDGE) }, { oval(0.38f, 0.69f, 0.27f, 0.31f - EDGE) }),
        digit(0.76f,
            { moveTo(0.65f, 0.36f); cubicTo(0.65f, 0.62f, 0.44f, 0.83f, 0.21f, 1 - EDGE) },
            { oval(0.38f, 0.36f, 0.27f, 0.36f - EDGE) },
        ),
    )
}
