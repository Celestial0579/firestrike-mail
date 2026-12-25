package io.github.celestial0579.firestrikemail.feature.calendar.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.selection.selectable
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import io.github.celestial0579.firestrikemail.feature.calendar.R
import io.github.celestial0579.firestrikemail.feature.calendar.domain.CalendarDay
import io.github.celestial0579.firestrikemail.feature.calendar.ui.CalendarTabContract.Event
import io.github.celestial0579.firestrikemail.feature.calendar.ui.CalendarTabContract.State
import io.github.celestial0579.firestrikemail.feature.common.ui.FirestrikeIconButton
import io.github.celestial0579.firestrikemail.feature.common.ui.FirestrikeIcons
import net.thunderbird.components.ui.bolt.atom.text.TextBodyMedium
import net.thunderbird.components.ui.bolt.atom.text.TextLabelSmall
import net.thunderbird.components.ui.bolt.atom.text.TextTitleMedium
import net.thunderbird.components.ui.bolt.theme.BoltTheme

private const val DAYS_PER_WEEK = 7
private val DayCellHeight = 48.dp
private val EventMarkSize = 6.dp

/**
 * Month grid (days with events carry a square mark) and the events of the selected day below it.
 */
@Composable
internal fun MonthView(
    state: State,
    onEvent: (Event) -> Unit,
    modifier: Modifier = Modifier,
) {
    val month = state.month ?: return
    val formats = rememberCalendarFormats(state.timeZone)

    Column(modifier = modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = BoltTheme.spacings.default),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            FirestrikeIconButton(
                imageVector = FirestrikeIcons.ChevronLeft,
                contentDescription = stringResource(R.string.firestrike_calendar_previous_month),
                onClick = { onEvent(Event.PreviousMonth) },
            )
            TextTitleMedium(
                text = formats.month(month),
                textAlign = TextAlign.Center,
                modifier = Modifier.weight(1f),
            )
            FirestrikeIconButton(
                imageVector = FirestrikeIcons.ChevronRight,
                contentDescription = stringResource(R.string.firestrike_calendar_next_month),
                onClick = { onEvent(Event.NextMonth) },
            )
        }

        Row(modifier = Modifier.fillMaxWidth().padding(horizontal = BoltTheme.spacings.default)) {
            state.weekdays.forEach { weekday ->
                TextLabelSmall(
                    text = formats.weekday(weekday),
                    textAlign = TextAlign.Center,
                    color = BoltTheme.colors.onSurfaceVariant,
                    modifier = Modifier.weight(1f),
                )
            }
        }

        state.monthCells.chunked(DAYS_PER_WEEK).forEach { week ->
            Row(modifier = Modifier.fillMaxWidth().padding(horizontal = BoltTheme.spacings.default)) {
                week.forEach { day ->
                    DayCell(
                        day = day,
                        isToday = day != null && day == state.today,
                        isSelected = day != null && day == state.selectedDay,
                        hasEvents = day != null && day in state.daysWithEvents,
                        onClick = { if (day != null) onEvent(Event.SelectDay(day)) },
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }

        SelectedDayEvents(state = state, formats = formats, modifier = Modifier.weight(1f))
    }
}

@Composable
private fun DayCell(
    day: CalendarDay?,
    isToday: Boolean,
    isSelected: Boolean,
    hasEvents: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    if (day == null) {
        Box(modifier = modifier.height(DayCellHeight))
        return
    }

    val borderColor = if (isSelected) BoltTheme.colors.primary else Color.Transparent
    Column(
        modifier = modifier
            .height(DayCellHeight)
            .border(width = 2.dp, color = borderColor)
            .selectable(selected = isSelected, role = Role.Tab, onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        TextBodyMedium(
            text = day.day.toString(),
            color = if (isToday) BoltTheme.colors.secondary else BoltTheme.colors.onSurface,
        )
        Box(
            modifier = Modifier
                .padding(top = 2.dp)
                .size(EventMarkSize)
                .background(if (hasEvents) BoltTheme.colors.secondary else Color.Transparent),
        )
    }
}

@Composable
private fun SelectedDayEvents(
    state: State,
    formats: CalendarFormats,
    modifier: Modifier = Modifier,
) {
    val selectedDay = state.selectedDay ?: return

    LazyColumn(modifier = modifier.fillMaxWidth()) {
        item(key = "header") {
            DayHeader(day = selectedDay, isToday = selectedDay == state.today, formats = formats)
        }
        if (state.selectedDayEvents.isEmpty()) {
            item(key = "empty") {
                TextBodyMedium(
                    text = stringResource(R.string.firestrike_calendar_no_events_on_day),
                    color = BoltTheme.colors.onSurfaceVariant,
                    modifier = Modifier.padding(BoltTheme.spacings.double),
                )
            }
        }
        itemsIndexed(
            items = state.selectedDayEvents,
            key = { index, _ -> "event-$index" },
        ) { _, event ->
            EventRow(event = event, formats = formats)
        }
    }
}
