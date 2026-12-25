package io.github.celestial0579.firestrikemail.feature.calendar.ui

import io.github.celestial0579.firestrikemail.feature.calendar.data.CalendarEvent
import io.github.celestial0579.firestrikemail.feature.calendar.domain.AgendaDay
import io.github.celestial0579.firestrikemail.feature.calendar.domain.CalendarDay
import io.github.celestial0579.firestrikemail.feature.calendar.domain.CalendarMonth
import java.util.TimeZone
import net.thunderbird.core.ui.contract.mvi.UnidirectionalViewModel

internal interface CalendarTabContract {

    interface ViewModel : UnidirectionalViewModel<State, Event, Nothing>

    data class State(
        val isLoading: Boolean = true,
        val mode: Mode = Mode.Agenda,
        val timeZone: TimeZone = TimeZone.getDefault(),
        val today: CalendarDay? = null,
        val agendaDays: List<AgendaDay> = emptyList(),
        val month: CalendarMonth? = null,
        val monthCells: List<CalendarDay?> = emptyList(),
        val weekdays: List<Int> = emptyList(),
        val daysWithEvents: Set<CalendarDay> = emptySet(),
        val selectedDay: CalendarDay? = null,
        val selectedDayEvents: List<CalendarEvent> = emptyList(),
    )

    enum class Mode {
        Agenda,
        Month,
    }

    sealed interface Event {
        data object Load : Event
        data object ShowAgenda : Event
        data object ShowMonth : Event
        data object PreviousMonth : Event
        data object NextMonth : Event
        data class SelectDay(val day: CalendarDay) : Event
    }
}
