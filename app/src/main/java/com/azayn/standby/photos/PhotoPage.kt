package com.azayn.standby.photos

import android.text.format.DateFormat
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import com.azayn.standby.standby.Inter
import com.azayn.standby.standby.StandbyColors
import kotlinx.coroutines.delay
import java.io.File
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

private const val EACH_PHOTO_MILLIS = 60_000L

/** Brightness only, in the red channel. */
private val RedOnly = ColorMatrix(
    floatArrayOf(
        0.2f, 0.5f, 0.1f, 0f, 0f,
        0f, 0f, 0f, 0f, 0f,
        0f, 0f, 0f, 0f, 0f,
        0f, 0f, 0f, 1f, 0f,
    ),
)

@Composable
fun PhotoPage(photos: List<File>, now: LocalDateTime, colors: StandbyColors, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    var shown by remember { mutableStateOf<ImageBitmap?>(null) }
    LaunchedEffect(photos) {
        val store = PhotoStore(context)
        val order = photos.shuffled()
        var next = 0
        while (order.isNotEmpty()) {
            store.load(order[next++ % order.size])?.let { shown = it.asImageBitmap() }
            delay(EACH_PHOTO_MILLIS)
        }
    }
    val pattern = if (DateFormat.is24HourFormat(context)) "HH:mm" else "h:mm"
    BoxWithConstraints(modifier) {
        Crossfade(shown, animationSpec = tween(1_500), label = "photo") { photo ->
            if (photo != null) {
                Image(
                    photo, contentDescription = null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop,
                    colorFilter = if (colors.isNight) ColorFilter.colorMatrix(RedOnly) else null,
                )
            }
        }
        Text(
            now.format(DateTimeFormatter.ofPattern(pattern)),
            Modifier.align(Alignment.BottomEnd).padding(maxHeight * 0.1f),
            style = TextStyle(
                color = colors.primary, fontFamily = Inter, fontWeight = FontWeight.SemiBold,
                fontSize = with(LocalDensity.current) { maxHeight.toSp() } * 0.16f,
                shadow = Shadow(Color.Black.copy(alpha = 0.6f), Offset.Zero, 24f),
            ),
        )
    }
}
