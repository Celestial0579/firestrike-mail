package io.github.celestial0579.firestrikemail.feature.calendar.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import io.github.celestial0579.firestrikemail.feature.calendar.R
import io.github.celestial0579.firestrikemail.feature.calendar.domain.CalendarDay
import io.github.celestial0579.firestrikemail.feature.calendar.ui.CalendarTabContract.State
import io.github.celestial0579.firestrikemail.feature.common.ui.FirestrikeOutlinedButton
import io.github.celestial0579.firestrikemail.feature.common.ui.StatusMessage
import net.thunderbird.components.ui.bolt.atom.DividerHorizontal
import net.thunderbird.components.ui.bolt.atom.text.TextTitleSmall
import net.thunderbird.components.ui.bolt.theme.BoltTheme

@Composable
internal fun AgendaList(
    state: State,
    onSetupSyncClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    if (state.agendaDays.isEmpty()) {
        StatusMessage(
            title = stringResource(R.string.firestrike_calendar_empty_title),
            text = stringResource(R.string.firestrike_calendar_empty_text),
            modifier = modifier,
        ) {
            FirestrikeOutlinedButton(
                text = stringResource(R.string.firestrike_calendar_setup_sync),
                onClick = onSetupSyncClick,
                modifier = Modifier.fillMaxWidth(),
            )
        }
        return
    }

    val formats = rememberCalendarFormats(state.timeZone)
    LazyColumn(modifier = modifier.fillMaxSize()) {
        state.agendaDays.forEach { agendaDay ->
            item(key = "day-${agendaDay.day}") {
                DayHeader(day = agendaDay.day, isToday = agendaDay.day == state.today, formats = formats)
            }
            itemsIndexed(
                items = agendaDay.events,
                key = { index, _ -> "event-${agendaDay.day}-$index" },
            ) { _, event ->
                EventRow(event = event, formats = formats)
            }
        }
    }
}

@Composable
internal fun DayHeader(
    day: CalendarDay,
    isToday: Boolean,
    formats: CalendarFormats,
    modifier: Modifier = Modifier,
) {
    val dayText = formats.day(day)
    val text = if (isToday) stringResource(R.string.firestrike_calendar_today_header, dayText) else dayText

    Column(modifier = modifier.fillMaxWidth()) {
        DividerHorizontal(modifier = Modifier.fillMaxWidth())
        TextTitleSmall(
            text = text,
            color = if (isToday) BoltTheme.colors.secondary else BoltTheme.colors.onSurface,
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    start = BoltTheme.spacings.double,
                    end = BoltTheme.spacings.double,
                    top = BoltTheme.spacings.oneHalf,
                    bottom = BoltTheme.spacings.half,
                ),
        )
    }
}
