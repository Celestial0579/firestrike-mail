package io.github.celestial0579.firestrikemail.feature.calendar.domain

import io.github.celestial0579.firestrikemail.feature.calendar.data.CalendarEvent
import java.util.Calendar
import java.util.TimeZone

/**
 * The events of one day, in display order.
 */
data class AgendaDay(
    val day: CalendarDay,
    val events: List<CalendarEvent>,
)

/**
 * List and month logic of the calendar tab, free of Android types so it can be tested.
 */
object AgendaGrouping {
    /** An event that lasts longer than this is shown only on its first days. */
    const val MAX_EVENT_DAYS = 400

    private val UTC: TimeZone = TimeZone.getTimeZone("UTC")

    /**
     * The days an event covers. All-day events are stored in UTC (midnight to midnight), so their days are taken
     * in UTC; timed events in [timeZone]. The end is exclusive: an event ending at 00:00 does not cover that day.
     */
    fun daysOf(event: CalendarEvent, timeZone: TimeZone): List<CalendarDay> {
        val zone = if (event.isAllDay) UTC else timeZone
        val first = CalendarDay.of(event.begin, zone)
        val last = CalendarDay.of(maxOf(event.begin, event.end - 1), zone)

        return generateSequence(first) { it.plusDays(1) }
            .takeWhile { it <= last }
            .take(MAX_EVENT_DAYS)
            .toList()
    }

    /**
     * Groups [events] by the days they cover from [firstDay] to [lastDay] (both included). Days without events are
     * left out. Within a day, all-day events come first, then by start time, then by title.
     */
    fun groupByDay(
        events: List<CalendarEvent>,
        timeZone: TimeZone,
        firstDay: CalendarDay,
        lastDay: CalendarDay,
    ): List<AgendaDay> {
        val eventsByDay = sortedMapOf<CalendarDay, MutableList<CalendarEvent>>()
        for (event in events) {
            for (day in daysOf(event, timeZone)) {
                if (day in firstDay..lastDay) {
                    eventsByDay.getOrPut(day) { mutableListOf() }.add(event)
                }
            }
        }

        return eventsByDay.map { (day, dayEvents) ->
            AgendaDay(day = day, events = dayEvents.sortedWith(DISPLAY_ORDER))
        }
    }

    /**
     * Cells of a month grid, row by row (7 per row), starting on [firstDayOfWeek] (`Calendar.SUNDAY` to
     * `Calendar.SATURDAY`). Cells before the first and after the last day of the month are `null`.
     */
    fun monthGrid(month: CalendarMonth, firstDayOfWeek: Int): List<CalendarDay?> {
        val weekdayOfFirst = Calendar.getInstance(UTC).apply {
            clear()
            set(month.year, month.month - 1, 1)
        }.get(Calendar.DAY_OF_WEEK)
        val leadingCells = (weekdayOfFirst - firstDayOfWeek + DAYS_PER_WEEK) % DAYS_PER_WEEK

        val cells = MutableList<CalendarDay?>(leadingCells) { null }
        for (day in 1..month.dayCount) {
            cells += CalendarDay(month.year, month.month, day)
        }
        while (cells.size % DAYS_PER_WEEK != 0) {
            cells += null
        }

        return cells
    }

    /**
     * The weekdays (`Calendar.SUNDAY` to `Calendar.SATURDAY`) in the order of a week starting on [firstDayOfWeek].
     */
    fun weekdays(firstDayOfWeek: Int): List<Int> {
        return List(DAYS_PER_WEEK) { index -> (firstDayOfWeek - 1 + index) % DAYS_PER_WEEK + 1 }
    }

    /**
     * Start of a new event: the next full hour, or 09:00 on [selectedDay] if one is selected and it is not today.
     */
    fun newEventBegin(nowMillis: Long, timeZone: TimeZone, selectedDay: CalendarDay?): Long {
        val today = CalendarDay.of(nowMillis, timeZone)
        if (selectedDay != null && selectedDay != today) {
            return selectedDay.startMillis(timeZone) + DEFAULT_START_HOUR * MILLIS_PER_HOUR
        }

        return Calendar.getInstance(timeZone).apply {
            timeInMillis = nowMillis
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            add(Calendar.HOUR_OF_DAY, 1)
        }.timeInMillis
    }

    const val MILLIS_PER_HOUR = 60L * 60L * 1000L
    private const val DEFAULT_START_HOUR = 9
    private const val DAYS_PER_WEEK = 7

    private val DISPLAY_ORDER = compareByDescending<CalendarEvent> { it.isAllDay }
        .thenBy { it.begin }
        .thenBy { it.title.lowercase() }
}
