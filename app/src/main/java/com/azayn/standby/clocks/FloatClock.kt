package com.azayn.standby.clocks

import android.graphics.Matrix
import android.graphics.Path
import android.text.format.DateFormat
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asComposePath
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.LocalContext
import com.azayn.standby.standby.StandbyColors
import java.time.LocalTime

/** One colour per digit position. */
class FloatPalette(val digits: List<Color>)

val Violet = FloatPalette(listOf(Color(0xFFAB8FFF), Color(0xFFE069B5), Color(0xFF714AE8), Color(0xFF9F33AB)))
val Coral = FloatPalette(listOf(Color(0xFFED6755), Color(0xFFF18D83), Color(0xFFED6755), Color(0xFFF18D83)))
private val NightRed = FloatPalette(listOf(Color(0xFFD0140C), Color(0xFF8E0D08), Color(0xFFD0140C), Color(0xFF8E0D08)))

private val Tilt = listOf(-1.5f, 2f, -2.5f, 2.5f)
private const val OVERLAP = 0.085f
private const val COLON_ROOM = 0.10f

/** Huge overlapping digits. [time] should change once a minute. */
@Composable
fun FloatClock(time: LocalTime, palette: FloatPalette, colors: StandbyColors, modifier: Modifier = Modifier) {
    val (hour, minute) = clockParts(time, DateFormat.is24HourFormat(LocalContext.current))
    val text = hour + minute
    // Digits that change spring in; the others stay put.
    val shown = remember { arrayOf(text) }
    val changed = remember(text) { text.indices.map { shown[0].length != text.length || shown[0][it] != text[it] } }
    val arrival = remember { Animatable(1f) }
    LaunchedEffect(text) {
        if (shown[0] != text) {
            shown[0] = text
            arrival.snapTo(0f)
            arrival.animateTo(1f, spring(dampingRatio = 0.6f, stiffness = 200f))
        }
    }
    val shape = remember(text) { FloatShape(text, hour.length) }
    val fills = if (colors.isNight) NightRed.digits else palette.digits

    Canvas(modifier) {
        val scale = minOf(size.height, size.width / shape.width)
        val origin = Offset(center.x - shape.width * scale / 2, center.y - scale / 2)
        // A three-digit time uses the last three colours, so minutes keep theirs.
        val colorOf = { index: Int -> fills[index + 4 - text.length] }

        val placed = shape.digits.mapIndexed { index, digit ->
            val grow = if (changed[index]) 0.7f + 0.3f * arrival.value else 1f
            Path(digit).apply {
                transform(Matrix().apply {
                    setScale(grow, grow, shape.middles[index], 0.5f)
                    postScale(scale, scale)
                    postTranslate(origin.x, origin.y)
                })
            }
        }
        placed.forEachIndexed { index, path -> drawPath(path.asComposePath(), colorOf(index)) }
        placed.zipWithNext().forEachIndexed { index, (a, b) ->
            val both = Path()
            if (both.op(a, b, Path.Op.INTERSECT)) {
                val mix = lerp(colorOf(index), colorOf(index + 1), 0.5f)
                drawPath(both.asComposePath(), lerp(mix, if (colors.isNight) Color(0xFFFF3B30) else Color.White, 0.5f))
            }
        }

        // Frosted balls: grey in the middle, tinted by whichever digit is behind each side.
        val ball = scale * 0.12f
        val grey = if (colors.isNight) Color(0xFF5E0905) else Color(0xFFC2C2C2)
        val leftTint = lerp(grey, lerp(colorOf(hour.length - 1), Color.White, 0.6f), if (colors.isNight) 0f else 0.75f)
        val rightTint = lerp(grey, lerp(colorOf(hour.length), Color.White, 0.6f), if (colors.isNight) 0f else 0.75f)
        for (y in listOf(0.27f, 0.73f)) {
            val middle = origin + Offset(shape.colon * scale, y * scale)
            drawCircle(
                Brush.horizontalGradient(
                    0f to leftTint, 0.45f to grey, 0.6f to grey, 1f to rightTint,
                    startX = middle.x - ball, endX = middle.x + ball,
                ),
                ball, middle,
            )
        }
    }
}

/** Digits set side by side, in units of the digit height. */
private class FloatShape(text: String, hourDigits: Int) {
    val digits = mutableListOf<Path>()
    val middles = mutableListOf<Float>()
    var colon = 0f
    val width: Float

    init {
        var x = 0f
        text.forEachIndexed { index, char ->
            if (index == hourDigits) {
                x += OVERLAP + COLON_ROOM
                colon = x - COLON_ROOM / 2
            }
            val digit = FloatDigits[char.digitToInt()]
            digits += Path(digit.outline).apply {
                transform(Matrix().apply {
                    setRotate(Tilt[index + 4 - text.length], digit.width / 2, 0.5f)
                    postTranslate(x, 0f)
                })
            }
            middles += x + digit.width / 2
            x += digit.width - OVERLAP
        }
        width = x + OVERLAP
    }
}
