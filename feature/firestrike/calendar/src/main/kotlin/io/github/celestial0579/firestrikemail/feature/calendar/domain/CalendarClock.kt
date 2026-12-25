package io.github.celestial0579.firestrikemail.feature.calendar.domain

import java.util.Calendar
import java.util.TimeZone

/**
 * Current time, time zone and first day of the week.
 */
interface CalendarClock {
    fun nowMillis(): Long

    fun timeZone(): TimeZone

    /** `Calendar.SUNDAY` to `Calendar.SATURDAY`. */
    fun firstDayOfWeek(): Int
}

internal class SystemCalendarClock : CalendarClock {
    override fun nowMillis(): Long = System.currentTimeMillis()

    override fun timeZone(): TimeZone = TimeZone.getDefault()

    override fun firstDayOfWeek(): Int = Calendar.getInstance().firstDayOfWeek
}
