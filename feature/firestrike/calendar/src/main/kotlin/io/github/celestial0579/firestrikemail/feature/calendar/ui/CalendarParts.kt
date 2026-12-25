package io.github.celestial0579.firestrikemail.feature.calendar.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import io.github.celestial0579.firestrikemail.feature.calendar.R
import io.github.celestial0579.firestrikemail.feature.calendar.data.CalendarEvent
import io.github.celestial0579.firestrikemail.feature.calendar.ui.CalendarTabContract.Mode
import io.github.celestial0579.firestrikemail.feature.common.ui.FirestrikeFilledButton
import io.github.celestial0579.firestrikemail.feature.common.ui.FirestrikeIconButton
import io.github.celestial0579.firestrikemail.feature.common.ui.FirestrikeIcons
import io.github.celestial0579.firestrikemail.feature.common.ui.FirestrikeOutlinedButton
import io.github.celestial0579.firestrikemail.feature.common.ui.startActivityOrShowMessage
import net.thunderbird.components.ui.bolt.atom.text.TextBodyLarge
import net.thunderbird.components.ui.bolt.atom.text.TextBodySmall
import net.thunderbird.components.ui.bolt.theme.BoltTheme

private const val OPAQUE = 0xFF000000.toInt()

/**
 * Two square buttons to switch between agenda and month view; the active one is filled.
 */
@Composable
internal fun CalendarModeSwitch(
    mode: Mode,
    onAgendaClick: () -> Unit,
    onMonthClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = BoltTheme.spacings.double, vertical = BoltTheme.spacings.default),
        horizontalArrangement = Arrangement.spacedBy(BoltTheme.spacings.default),
    ) {
        ModeButton(
            text = stringResource(R.string.firestrike_calendar_mode_agenda),
            isSelected = mode == Mode.Agenda,
            onClick = onAgendaClick,
            modifier = Modifier.weight(1f),
        )
        ModeButton(
            text = stringResource(R.string.firestrike_calendar_mode_month),
            isSelected = mode == Mode.Month,
            onClick = onMonthClick,
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
private fun ModeButton(
    text: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    if (isSelected) {
        FirestrikeFilledButton(text = text, onClick = onClick, modifier = modifier)
    } else {
        FirestrikeOutlinedButton(text = text, onClick = onClick, modifier = modifier)
    }
}

/**
 * One event: color mark, title, time and place. A tap opens it in the calendar app, the pencil edits it there.
 */
@Composable
internal fun EventRow(
    event: CalendarEvent,
    formats: CalendarFormats,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val title = event.title.ifBlank { stringResource(R.string.firestrike_calendar_no_title) }
    val time = if (event.isAllDay) stringResource(R.string.firestrike_calendar_all_day) else formats.timeRange(event)
    val details = listOfNotNull(time, event.location).joinToString(separator = " · ")
    val markColor = event.color?.let { Color(it or OPAQUE) } ?: BoltTheme.colors.primary

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clickable { context.startActivityOrShowMessage(CalendarIntents.view(event)) }
            .padding(
                start = BoltTheme.spacings.double,
                top = BoltTheme.spacings.default,
                bottom = BoltTheme.spacings.default,
            ),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .width(4.dp)
                .height(40.dp)
                .background(markColor),
        )
        Spacer(modifier = Modifier.width(BoltTheme.spacings.oneHalf))
        Column(modifier = Modifier.weight(1f)) {
            TextBodyLarge(text = title, maxLines = 2, overflow = TextOverflow.Ellipsis)
            TextBodySmall(
                text = details,
                color = BoltTheme.colors.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
        FirestrikeIconButton(
            imageVector = FirestrikeIcons.Edit,
            contentDescription = stringResource(R.string.firestrike_calendar_edit_event),
            onClick = { context.startActivityOrShowMessage(CalendarIntents.edit(event)) },
        )
    }
}
