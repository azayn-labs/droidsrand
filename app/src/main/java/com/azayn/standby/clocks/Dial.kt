package com.azayn.standby.clocks

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.drawText
import com.azayn.standby.standby.StandbyColors
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.sin

/** Shared drawing for clock faces. Angles are degrees clockwise from 12. */
internal fun DrawScope.at(angle: Float, distance: Float): Offset {
    val radians = Math.toRadians(angle.toDouble())
    return center + Offset((sin(radians) * distance).toFloat(), (-cos(radians) * distance).toFloat())
}

internal fun DrawScope.ray(
    angle: Float, from: Float, to: Float, width: Float, color: Color, cap: StrokeCap = StrokeCap.Round,
) = drawLine(color, at(angle, from), at(angle, to), width, cap)

internal fun DrawScope.centered(text: TextLayoutResult, middle: Offset) =
    drawText(text, topLeft = middle - Offset(text.size.width / 2f, text.size.height / 2f))

internal fun DrawScope.hands(angles: HandAngles, radius: Float, colors: StandbyColors) {
    hand(angles.hour, radius, radius * 0.575f, colors.primary)
    hand(angles.minute, radius, radius * 0.94f, colors.primary)
    drawCircle(colors.primary, radius * 0.05f)
    ray(angles.second, -radius * 0.16f, radius * 0.985f, radius * 0.014f, colors.secondHand)
    drawCircle(colors.secondHand, radius * 0.036f)
    drawCircle(Color.Black, radius * 0.016f)
}

/** A thin stem near the hub that widens into a round-ended bar. */
private fun DrawScope.hand(angle: Float, radius: Float, length: Float, color: Color) {
    ray(angle, 0f, radius * 0.17f, radius * 0.026f, color)
    val width = radius * 0.08f
    ray(angle, radius * 0.17f + width / 2, length - width / 2, width, color)
}

/** Distance from the centre to a rounded square reaching [half] at 12, 3, 6 and 9. */
internal fun roundedSquareRadius(angle: Float, half: Float): Float {
    val radians = Math.toRadians(angle.toDouble())
    return (half / (abs(sin(radians)).pow(10) + abs(cos(radians)).pow(10)).pow(0.1)).toFloat()
}
