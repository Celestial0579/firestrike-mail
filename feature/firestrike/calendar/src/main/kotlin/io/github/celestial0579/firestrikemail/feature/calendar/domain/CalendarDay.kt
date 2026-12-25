package io.github.celestial0579.firestrikemail.feature.calendar.domain

import java.util.Calendar
import java.util.TimeZone

/**
 * A calendar date without time zone.
 *
 * @param month 1 (January) to 12 (December).
 */
data class CalendarDay(
    val year: Int,
    val month: Int,
    val day: Int,
) : Comparable<CalendarDay> {

    override fun compareTo(other: CalendarDay): Int {
        return compareValuesBy(this, other, CalendarDay::year, CalendarDay::month, CalendarDay::day)
    }

    fun plusDays(days: Int): CalendarDay {
        val calendar = utcCalendarAt(this)
        calendar.add(Calendar.DAY_OF_MONTH, days)
        return calendar.toCalendarDay()
    }

    /**
     * Milliseconds of 00:00 of this day in [timeZone].
     */
    fun startMillis(timeZone: TimeZone): Long {
        return Calendar.getInstance(timeZone).apply {
            clear()
            set(year, month - 1, day)
        }.timeInMillis
    }

    val calendarMonth: CalendarMonth
        get() = CalendarMonth(year, month)

    companion object {
        fun of(millis: Long, timeZone: TimeZone): CalendarDay {
            return Calendar.getInstance(timeZone).apply { timeInMillis = millis }.toCalendarDay()
        }
    }
}

/**
 * A month of a year.
 *
 * @param month 1 (January) to 12 (December).
 */
data class CalendarMonth(
    val year: Int,
    val month: Int,
) {
    val firstDay: CalendarDay
        get() = CalendarDay(year, month, 1)

    val dayCount: Int
        get() = utcCalendarAt(firstDay).getActualMaximum(Calendar.DAY_OF_MONTH)

    fun plusMonths(months: Int): CalendarMonth {
        val index = year * MONTHS_PER_YEAR + (month - 1) + months
        return CalendarMonth(
            year = index.floorDiv(MONTHS_PER_YEAR),
            month = index.mod(MONTHS_PER_YEAR) + 1,
        )
    }

    private companion object {
        const val MONTHS_PER_YEAR = 12
    }
}

private val UTC: TimeZone = TimeZone.getTimeZone("UTC")

private fun utcCalendarAt(day: CalendarDay): Calendar {
    return Calendar.getInstance(UTC).apply {
        clear()
        set(day.year, day.month - 1, day.day)
    }
}

private fun Calendar.toCalendarDay(): CalendarDay {
    return CalendarDay(
        year = get(Calendar.YEAR),
        month = get(Calendar.MONTH) + 1,
        day = get(Calendar.DAY_OF_MONTH),
    )
}
