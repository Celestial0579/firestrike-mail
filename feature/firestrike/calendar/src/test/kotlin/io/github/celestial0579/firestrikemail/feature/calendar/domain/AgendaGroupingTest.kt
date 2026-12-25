package io.github.celestial0579.firestrikemail.feature.calendar.domain

import assertk.assertThat
import assertk.assertions.containsExactly
import assertk.assertions.isEmpty
import assertk.assertions.isEqualTo
import assertk.assertions.isNull
import io.github.celestial0579.firestrikemail.feature.calendar.data.CalendarEvent
import java.util.Calendar
import java.util.TimeZone
import kotlin.test.Test

class AgendaGroupingTest {
    private val berlin = TimeZone.getTimeZone("Europe/Berlin")
    private val utc = TimeZone.getTimeZone("UTC")

    @Test
    fun `all-day event stays on its date in any time zone`() {
        val event = allDayEvent(id = 1, first = CalendarDay(2026, 12, 24), days = 1)

        assertThat(AgendaGrouping.daysOf(event, berlin)).containsExactly(CalendarDay(2026, 12, 24))
        assertThat(AgendaGrouping.daysOf(event, TimeZone.getTimeZone("America/Los_Angeles")))
            .containsExactly(CalendarDay(2026, 12, 24))
    }

    @Test
    fun `multi-day all-day event covers each day, end is exclusive`() {
        val event = allDayEvent(id = 1, first = CalendarDay(2026, 12, 30), days = 3)

        assertThat(AgendaGrouping.daysOf(event, berlin)).containsExactly(
            CalendarDay(2026, 12, 30),
            CalendarDay(2026, 12, 31),
            CalendarDay(2027, 1, 1),
        )
    }

    @Test
    fun `timed event over midnight covers both days in the local time zone`() {
        val event = timedEvent(id = 1, start = at(2026, 12, 31, 22), hours = 4)

        assertThat(AgendaGrouping.daysOf(event, berlin)).containsExactly(
            CalendarDay(2026, 12, 31),
            CalendarDay(2027, 1, 1),
        )
    }

    @Test
    fun `timed event ending at midnight does not cover the next day`() {
        val event = timedEvent(id = 1, start = at(2026, 12, 25, 22), hours = 2)

        assertThat(AgendaGrouping.daysOf(event, berlin)).containsExactly(CalendarDay(2026, 12, 25))
    }

    @Test
    fun `event without duration covers its start day`() {
        val event = timedEvent(id = 1, start = at(2026, 12, 25, 10), hours = 0)

        assertThat(AgendaGrouping.daysOf(event, berlin)).containsExactly(CalendarDay(2026, 12, 25))
    }

    @Test
    fun `very long event is cut off`() {
        val event = allDayEvent(id = 1, first = CalendarDay(2026, 1, 1), days = 2000)

        assertThat(AgendaGrouping.daysOf(event, utc).size).isEqualTo(AgendaGrouping.MAX_EVENT_DAYS)
    }

    @Test
    fun `groups by day in date order, all-day first, then by time and title`() {
        val lunch = timedEvent(id = 1, start = at(2026, 12, 25, 12), hours = 1, title = "Lunch")
        val breakfast = timedEvent(id = 2, start = at(2026, 12, 25, 8), hours = 1, title = "breakfast")
        val alsoBreakfast = timedEvent(id = 3, start = at(2026, 12, 25, 8), hours = 1, title = "Alpha")
        val holiday = allDayEvent(id = 4, first = CalendarDay(2026, 12, 25), days = 2, title = "Holiday")
        val nextWeek = timedEvent(id = 5, start = at(2027, 1, 2, 9), hours = 1)

        val days = AgendaGrouping.groupByDay(
            events = listOf(nextWeek, lunch, breakfast, holiday, alsoBreakfast),
            timeZone = berlin,
            firstDay = CalendarDay(2026, 12, 25),
            lastDay = CalendarDay(2027, 1, 31),
        )

        assertThat(days.map { it.day }).containsExactly(
            CalendarDay(2026, 12, 25),
            CalendarDay(2026, 12, 26),
            CalendarDay(2027, 1, 2),
        )
        assertThat(days[0].events.map { it.eventId }).containsExactly(4L, 3L, 2L, 1L)
        assertThat(days[1].events.map { it.eventId }).containsExactly(4L)
        assertThat(days[2].events.map { it.eventId }).containsExactly(5L)
    }

    @Test
    fun `days outside the range are left out`() {
        val started = allDayEvent(id = 1, first = CalendarDay(2026, 12, 20), days = 7)

        val days = AgendaGrouping.groupByDay(
            events = listOf(started),
            timeZone = berlin,
            firstDay = CalendarDay(2026, 12, 25),
            lastDay = CalendarDay(2026, 12, 25),
        )

        assertThat(days.map { it.day }).containsExactly(CalendarDay(2026, 12, 25))
        assertThat(AgendaGrouping.groupByDay(emptyList(), berlin, CalendarDay(2026, 1, 1), CalendarDay(2026, 12, 31)))
            .isEmpty()
    }

    @Test
    fun `month grid starting on Monday`() {
        val cells = AgendaGrouping.monthGrid(CalendarMonth(2026, 12), Calendar.MONDAY)

        // 1 December 2026 is a Tuesday.
        assertThat(cells.size).isEqualTo(35)
        assertThat(cells[0]).isNull()
        assertThat(cells[1]).isEqualTo(CalendarDay(2026, 12, 1))
        assertThat(cells[31]).isEqualTo(CalendarDay(2026, 12, 31))
        assertThat(cells.drop(32).filterNotNull()).isEmpty()
    }

    @Test
    fun `month grid starting on Sunday`() {
        val cells = AgendaGrouping.monthGrid(CalendarMonth(2026, 12), Calendar.SUNDAY)

        assertThat(cells.take(2).filterNotNull()).isEmpty()
        assertThat(cells[2]).isEqualTo(CalendarDay(2026, 12, 1))
        assertThat(cells.size % 7).isEqualTo(0)
    }

    @Test
    fun `month grid of a leap-year February that starts on the first weekday`() {
        // 1 February 2027 is a Monday; February 2028 has 29 days and starts on a Tuesday.
        assertThat(AgendaGrouping.monthGrid(CalendarMonth(2027, 2), Calendar.MONDAY).size).isEqualTo(28)
        assertThat(AgendaGrouping.monthGrid(CalendarMonth(2028, 2), Calendar.MONDAY).filterNotNull().size)
            .isEqualTo(29)
    }

    @Test
    fun `weekday order follows the first day of the week`() {
        assertThat(AgendaGrouping.weekdays(Calendar.MONDAY)).containsExactly(
            Calendar.MONDAY,
            Calendar.TUESDAY,
            Calendar.WEDNESDAY,
            Calendar.THURSDAY,
            Calendar.FRIDAY,
            Calendar.SATURDAY,
            Calendar.SUNDAY,
        )
        assertThat(AgendaGrouping.weekdays(Calendar.SUNDAY).first()).isEqualTo(Calendar.SUNDAY)
        assertThat(AgendaGrouping.weekdays(Calendar.SATURDAY).last()).isEqualTo(Calendar.FRIDAY)
    }

    @Test
    fun `new event starts at the next full hour, or at 9 on another selected day`() {
        val now = at(2026, 12, 25, 10) + 25 * 60 * 1000L

        assertThat(AgendaGrouping.newEventBegin(now, berlin, selectedDay = null)).isEqualTo(at(2026, 12, 25, 11))
        assertThat(AgendaGrouping.newEventBegin(now, berlin, CalendarDay(2026, 12, 25)))
            .isEqualTo(at(2026, 12, 25, 11))
        assertThat(AgendaGrouping.newEventBegin(now, berlin, CalendarDay(2026, 12, 28)))
            .isEqualTo(at(2026, 12, 28, 9))
    }

    @Test
    fun `day and month arithmetic`() {
        assertThat(CalendarDay(2026, 12, 31).plusDays(1)).isEqualTo(CalendarDay(2027, 1, 1))
        assertThat(CalendarDay(2028, 3, 1).plusDays(-1)).isEqualTo(CalendarDay(2028, 2, 29))
        assertThat(CalendarMonth(2026, 12).plusMonths(1)).isEqualTo(CalendarMonth(2027, 1))
        assertThat(CalendarMonth(2027, 1).plusMonths(-1)).isEqualTo(CalendarMonth(2026, 12))
        assertThat(CalendarMonth(2026, 5).plusMonths(-17)).isEqualTo(CalendarMonth(2024, 12))
        assertThat(CalendarDay.of(at(2026, 12, 25, 0), berlin)).isEqualTo(CalendarDay(2026, 12, 25))
    }

    private fun at(year: Int, month: Int, day: Int, hour: Int): Long {
        return CalendarDay(year, month, day).startMillis(berlin) + hour * AgendaGrouping.MILLIS_PER_HOUR
    }

    private fun timedEvent(id: Long, start: Long, hours: Int, title: String = "Event $id"): CalendarEvent {
        return CalendarEvent(
            eventId = id,
            title = title,
            begin = start,
            end = start + hours * AgendaGrouping.MILLIS_PER_HOUR,
            isAllDay = false,
        )
    }

    private fun allDayEvent(id: Long, first: CalendarDay, days: Int, title: String = "Event $id"): CalendarEvent {
        return CalendarEvent(
            eventId = id,
            title = title,
            begin = first.startMillis(utc),
            end = first.plusDays(days).startMillis(utc),
            isAllDay = true,
        )
    }
}
