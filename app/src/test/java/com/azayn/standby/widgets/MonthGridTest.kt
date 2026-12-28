package com.azayn.standby.widgets

import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.DayOfWeek.MONDAY
import java.time.DayOfWeek.SUNDAY
import java.time.YearMonth

class MonthGridTest {
    @Test fun `reference picture, june 2023 from sunday`() {
        val weeks = monthGrid(YearMonth.of(2023, 6), SUNDAY)
        assertEquals(5, weeks.size)
        assertEquals(listOf(null, null, null, null, 1, 2, 3), weeks.first())
        assertEquals(listOf(25, 26, 27, 28, 29, 30, null), weeks.last())
    }

    @Test fun `same month from monday`() =
        assertEquals(listOf(null, null, null, 1, 2, 3, 4), monthGrid(YearMonth.of(2023, 6), MONDAY).first())

    @Test fun `shortest month fits four weeks`() =
        assertEquals(4, monthGrid(YearMonth.of(2027, 2), MONDAY).size)

    @Test fun `longest layout needs six weeks`() =
        assertEquals(6, monthGrid(YearMonth.of(2023, 10), MONDAY).size)

    @Test fun `every day appears once and every week has seven cells`() {
        for (year in 2024..2028) for (month in 1..12) for (first in listOf(SUNDAY, MONDAY)) {
            val ym = YearMonth.of(year, month)
            val weeks = monthGrid(ym, first)
            assertEquals((1..ym.lengthOfMonth()).toList(), weeks.flatten().filterNotNull())
            weeks.forEach { assertEquals(7, it.size) }
        }
    }
}
