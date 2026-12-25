package io.github.celestial0579.firestrikemail.feature.calendar.ui

import androidx.lifecycle.viewModelScope
import io.github.celestial0579.firestrikemail.feature.calendar.data.CalendarEvent
import io.github.celestial0579.firestrikemail.feature.calendar.data.CalendarRepository
import io.github.celestial0579.firestrikemail.feature.calendar.domain.AgendaDay
import io.github.celestial0579.firestrikemail.feature.calendar.domain.AgendaGrouping
import io.github.celestial0579.firestrikemail.feature.calendar.domain.CalendarClock
import io.github.celestial0579.firestrikemail.feature.calendar.domain.CalendarDay
import io.github.celestial0579.firestrikemail.feature.calendar.domain.CalendarMonth
import io.github.celestial0579.firestrikemail.feature.calendar.ui.CalendarTabContract.Event
import io.github.celestial0579.firestrikemail.feature.calendar.ui.CalendarTabContract.Mode
import io.github.celestial0579.firestrikemail.feature.calendar.ui.CalendarTabContract.State
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import net.thunderbird.core.ui.contract.mvi.BaseViewModel

internal class CalendarViewModel(
    private val repository: CalendarRepository,
    private val clock: CalendarClock,
) : BaseViewModel<State, Event, Nothing>(initialState = State()),
    CalendarTabContract.ViewModel {

    private var monthEvents: List<CalendarEvent> = emptyList()
    private var loadJob: Job? = null

    override fun event(event: Event) {
        when (event) {
            Event.Load -> handleOneTimeEvent(event, ::start)
            Event.ShowAgenda -> updateState { it.copy(mode = Mode.Agenda) }
            Event.ShowMonth -> updateState { it.copy(mode = Mode.Month) }
            Event.PreviousMonth -> showMonth(state.value.month?.plusMonths(-1))
            Event.NextMonth -> showMonth(state.value.month?.plusMonths(1))
            is Event.SelectDay -> selectDay(event.day)
        }
    }

    private fun start() {
        val timeZone = clock.timeZone()
        val today = CalendarDay.of(clock.nowMillis(), timeZone)
        val firstDayOfWeek = clock.firstDayOfWeek()

        updateState {
            it.copy(
                timeZone = timeZone,
                today = today,
                month = today.calendarMonth,
                monthCells = AgendaGrouping.monthGrid(today.calendarMonth, firstDayOfWeek),
                weekdays = AgendaGrouping.weekdays(firstDayOfWeek),
                selectedDay = today,
            )
        }
        reload()

        viewModelScope.launch {
            repository.observeChanges().collect { reload() }
        }
    }

    private fun showMonth(month: CalendarMonth?) {
        if (month == null) return
        val today = state.value.today

        updateState {
            it.copy(
                month = month,
                monthCells = AgendaGrouping.monthGrid(month, clock.firstDayOfWeek()),
                selectedDay = if (today?.calendarMonth == month) today else month.firstDay,
            )
        }
        reload()
    }

    private fun selectDay(day: CalendarDay) {
        updateState { it.copy(selectedDay = day, selectedDayEvents = eventsOn(day)) }
    }

    private fun reload() {
        val current = state.value
        val today = current.today ?: return
        val month = current.month ?: return
        val timeZone = current.timeZone

        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            val agendaFirstDay = today
            val agendaLastDay = today.plusDays(AGENDA_DAYS - 1)
            val agendaEvents = repository.loadEvents(
                rangeStart = agendaFirstDay.startMillis(timeZone),
                rangeEnd = agendaLastDay.plusDays(1).startMillis(timeZone),
            )
            val agendaDays: List<AgendaDay> = AgendaGrouping.groupByDay(
                events = agendaEvents,
                timeZone = timeZone,
                firstDay = agendaFirstDay,
                lastDay = agendaLastDay,
            )

            val monthLastDay = month.firstDay.plusDays(month.dayCount - 1)
            monthEvents = repository.loadEvents(
                rangeStart = month.firstDay.startMillis(timeZone),
                rangeEnd = monthLastDay.plusDays(1).startMillis(timeZone),
            )
            val daysWithEvents = AgendaGrouping.groupByDay(monthEvents, timeZone, month.firstDay, monthLastDay)
                .map { it.day }
                .toSet()

            updateState {
                it.copy(
                    isLoading = false,
                    agendaDays = agendaDays,
                    daysWithEvents = daysWithEvents,
                    selectedDayEvents = it.selectedDay?.let(::eventsOn).orEmpty(),
                )
            }
        }
    }

    private fun eventsOn(day: CalendarDay): List<CalendarEvent> {
        return AgendaGrouping.groupByDay(monthEvents, state.value.timeZone, day, day)
            .firstOrNull()
            ?.events
            .orEmpty()
    }

    companion object {
        /** The agenda shows this many days, starting today. */
        const val AGENDA_DAYS = 56
    }
}
