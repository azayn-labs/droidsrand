package com.azayn.standby.widgets

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import com.azayn.standby.standby.Inter
import com.azayn.standby.standby.StandbyColors
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.TextStyle.FULL_STANDALONE
import java.time.format.TextStyle.NARROW_STANDALONE
import java.time.temporal.WeekFields
import java.util.Locale

private val Weekend = setOf(DayOfWeek.SATURDAY, DayOfWeek.SUNDAY)

@Composable
fun MonthCalendar(
    today: LocalDate,
    colors: StandbyColors,
    modifier: Modifier = Modifier,
    locale: Locale = LocalConfiguration.current.locales[0],
) {
    val first = WeekFields.of(locale).firstDayOfWeek
    val days = remember(first) { List(7) { first.plus(it.toLong()) } }
    val weeks = remember(today, first) { monthGrid(YearMonth.from(today), first) }
    val measurer = rememberTextMeasurer(cacheSize = 48)

    Canvas(modifier) {
        val rows = weeks.size + 2 // month name and weekday letters
        val column = minOf(size.width / 7, size.height / rows * 1.08f)
        val row = minOf(size.height / rows, column)
        val left = (size.width - column * 7) / 2
        val top = (size.height - row * rows) / 2
        val style = TextStyle(fontFamily = Inter, fontWeight = FontWeight.SemiBold, fontSize = (row * 0.46f).toSp())

        fun cell(text: String, x: Int, y: Int, color: Color) {
            val measured = measurer.measure(text, style.copy(color = color))
            val middle = Offset(left + column * (x + 0.5f), top + row * (y + 0.5f))
            drawText(measured, topLeft = middle - Offset(measured.size.width / 2f, measured.size.height / 2f))
        }

        val month = measurer.measure(
            today.month.getDisplayName(FULL_STANDALONE, locale).uppercase(locale),
            style.copy(color = colors.accent),
        )
        // Lines the name up with the left edge of the letters below it.
        drawText(month, topLeft = Offset(left + column * 0.3f, top + (row - month.size.height) / 2f))

        days.forEachIndexed { x, day ->
            val color = if (day in Weekend) colors.secondary else colors.primary
            cell(day.getDisplayName(NARROW_STANDALONE, locale), x, 1, color)
            weeks.forEachIndexed { week, cells ->
                val date = cells[x] ?: return@forEachIndexed
                val y = week + 2
                if (date == today.dayOfMonth) {
                    drawCircle(colors.accent, row * 0.47f, Offset(left + column * (x + 0.5f), top + row * (y + 0.5f)))
                }
                cell(date.toString(), x, y, if (date == today.dayOfMonth) colors.onAccent else color)
            }
        }
    }
}
