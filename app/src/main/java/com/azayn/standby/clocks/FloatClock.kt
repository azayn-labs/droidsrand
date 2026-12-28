package com.azayn.standby.clocks

import android.graphics.Matrix
import android.graphics.Path
import android.text.format.DateFormat
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asComposePath
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.util.lerp
import com.azayn.standby.standby.StandbyColors
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.time.LocalTime
import kotlin.math.cos
import kotlin.math.sin

/** One colour per digit position. */
class FloatPalette(val digits: List<Color>)

val Violet = FloatPalette(listOf(Color(0xFFAB8FFF), Color(0xFFE069B5), Color(0xFF714AE8), Color(0xFF9F33AB)))
val Coral = FloatPalette(listOf(Color(0xFFED6755), Color(0xFFF18D83), Color(0xFFED6755), Color(0xFFF18D83)))
private val NightRed = FloatPalette(listOf(Color(0xFFD0140C), Color(0xFF8E0D08), Color(0xFFD0140C), Color(0xFF8E0D08)))

private val Tilt = listOf(-1.5f, 2f, -2.5f, 2.5f)
private const val OVERLAP = 0.085f
private const val COLON_ROOM = 0.10f

/** Where a digit sits on its wheel: [offset] down from the middle and [height], both in digit heights. */
data class DialPose(val offset: Float, val height: Float)

private const val STEP_DEGREES = 62f
private const val STEP_TRAVEL = 1f

/** [steps] is how far the wheel must still turn: 1 is waiting below, 0 faces you, -1 has gone over the top. */
fun dialPose(steps: Float): DialPose {
    val angle = Math.toRadians((steps * STEP_DEGREES).toDouble())
    val edge = Math.toRadians(STEP_DEGREES.toDouble())
    return DialPose((sin(angle) / sin(edge) * STEP_TRAVEL).toFloat(), cos(angle).toFloat().coerceAtLeast(0.05f))
}

/** For the four digit positions, left to right: whether the digit there differs. Times are lined up on the right. */
fun changedSlots(from: String, to: String): List<Boolean> =
    from.padStart(SLOTS).zip(to.padStart(SLOTS)) { a, b -> a != b }

private const val SLOTS = 4

/** Huge overlapping digits; a digit that changes rolls up like a number wheel. [time] should change once a minute. */
@Composable
fun FloatClock(time: LocalTime, palette: FloatPalette, colors: StandbyColors, modifier: Modifier = Modifier) {
    val (hour, minute) = clockParts(time, DateFormat.is24HourFormat(LocalContext.current))
    val text = hour + minute
    var from by remember { mutableStateOf(text) }
    var to by remember { mutableStateOf(text) }
    val turns = remember { List(SLOTS) { Animatable(1f) } }
    val spacing = remember { Animatable(1f) }
    LaunchedEffect(text) {
        if (text == to) return@LaunchedEffect
        val changed = changedSlots(to, text)
        // Put every wheel at its start before the new digits are drawn, so they never flash in place.
        turns.forEachIndexed { slot, turn -> turn.snapTo(if (changed[slot]) 0f else 1f) }
        spacing.snapTo(0f)
        from = to
        to = text
        launch { spacing.animateTo(1f, tween(900)) }
        // The last digit leads and the others follow, as on a mechanical counter.
        changed.indices.reversed().filter { changed[it] }.forEachIndexed { order, slot ->
            launch {
                delay(order * 90L)
                turns[slot].animateTo(1f, spring(dampingRatio = 0.68f, stiffness = 38f))
            }
        }
    }
    val old = remember(from) { FloatShape(from) }
    val new = remember(to) { FloatShape(to) }
    val fills = if (colors.isNight) NightRed.digits else palette.digits

    Canvas(modifier) {
        // Digits differ in width, so the row re-spaces itself while the wheels turn.
        val move = spacing.value
        val width = lerp(old.width, new.width, move)
        val scale = minOf(size.height, size.width / width)
        val left = center.x - width * scale / 2
        val top = center.y - scale / 2

        fun Path.addDigit(digit: FloatShape.Digit, middle: Float, steps: Float) {
            val pose = dialPose(steps)
            val turned = Path(digit.outline).apply {
                transform(Matrix().apply {
                    setScale(1f, pose.height, 0f, 0.5f)
                    postTranslate(middle, pose.offset)
                    postScale(scale, scale)
                    postTranslate(left, top)
                })
            }
            // Not addPath: that forgets how the digit's holes are marked and fills in the 4.
            op(turned, Path.Op.UNION)
        }

        val placed = List(SLOTS) { slot ->
            val leaving = old.digits[slot]
            val arriving = new.digits[slot]
            val middle = lerp((leaving ?: arriving)?.middle ?: 0f, (arriving ?: leaving)?.middle ?: 0f, move)
            val turn = turns[slot].value
            Path().apply {
                arriving?.let { addDigit(it, middle, 1f - turn) }
                if (turn < 1f) leaving?.let { addDigit(it, middle, -turn) }
            }
        }
        placed.forEachIndexed { slot, path -> drawPath(path.asComposePath(), fills[slot]) }
        placed.zipWithNext().forEachIndexed { slot, (a, b) ->
            val both = Path()
            if (both.op(a, b, Path.Op.INTERSECT)) {
                val mix = lerp(fills[slot], fills[slot + 1], 0.5f)
                drawPath(both.asComposePath(), lerp(mix, if (colors.isNight) Color(0xFFFF3B30) else Color.White, 0.5f))
            }
        }

        // Frosted balls: grey in the middle, tinted by whichever digit is behind each side.
        val ball = scale * 0.12f
        val colon = lerp(old.colon, new.colon, move)
        val grey = if (colors.isNight) Color(0xFF5E0905) else Color(0xFFC2C2C2)
        val tint = if (colors.isNight) 0f else 0.75f
        val leftTint = lerp(grey, lerp(fills[1], Color.White, 0.6f), tint)
        val rightTint = lerp(grey, lerp(fills[2], Color.White, 0.6f), tint)
        for (y in listOf(0.27f, 0.73f)) {
            val middle = Offset(left + colon * scale, top + y * scale)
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

/** A time's digits set side by side, in units of the digit height. */
private class FloatShape(text: String) {
    /** [outline] is tilted and centred on x = 0. */
    class Digit(val outline: Path, val middle: Float)

    /** Null where a 12-hour time has no first digit. */
    val digits: List<Digit?>
    val colon: Float
    val width: Float

    init {
        var x = 0f
        var colonAt = 0f
        digits = text.padStart(SLOTS).mapIndexed { slot, char ->
            if (slot == 2) {
                x += OVERLAP + COLON_ROOM
                colonAt = x - COLON_ROOM / 2
            }
            if (!char.isDigit()) return@mapIndexed null
            val shape = FloatDigits[char.digitToInt()]
            val outline = Path(shape.outline).apply {
                transform(Matrix().apply {
                    setTranslate(-shape.width / 2, 0f)
                    postRotate(Tilt[slot], 0f, 0.5f)
                })
            }
            Digit(outline, x + shape.width / 2).also { x += shape.width - OVERLAP }
        }
        colon = colonAt
        width = x + OVERLAP
    }
}
