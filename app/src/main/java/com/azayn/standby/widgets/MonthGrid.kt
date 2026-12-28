package com.azayn.standby.widgets

import java.time.DayOfWeek
import java.time.YearMonth

/** Weeks of seven cells; cells outside the month are null. */
fun monthGrid(month: YearMonth, firstDayOfWeek: DayOfWeek): List<List<Int?>> {
    val leading = (month.atDay(1).dayOfWeek.value - firstDayOfWeek.value).mod(7)
    val cells = List<Int?>(leading) { null } + (1..month.lengthOfMonth())
    return cells.chunked(7) { week -> week + List(7 - week.size) { null } }
}
