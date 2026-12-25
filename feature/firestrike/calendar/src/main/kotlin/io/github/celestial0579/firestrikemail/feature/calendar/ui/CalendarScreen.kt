package io.github.celestial0579.firestrikemail.feature.calendar.ui

import android.Manifest
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import io.github.celestial0579.firestrikemail.feature.calendar.R
import io.github.celestial0579.firestrikemail.feature.calendar.domain.AgendaGrouping
import io.github.celestial0579.firestrikemail.feature.calendar.ui.CalendarTabContract.Event
import io.github.celestial0579.firestrikemail.feature.calendar.ui.CalendarTabContract.Mode
import io.github.celestial0579.firestrikemail.feature.calendar.ui.CalendarTabContract.State
import io.github.celestial0579.firestrikemail.feature.common.permission.PermissionGate
import io.github.celestial0579.firestrikemail.feature.common.ui.FirestrikeIconButton
import io.github.celestial0579.firestrikemail.feature.common.ui.startActivityOrShowMessage
import net.thunderbird.components.ui.bolt.atom.CircularProgressIndicator
import net.thunderbird.components.ui.bolt.atom.icon.Icons
import net.thunderbird.components.ui.bolt.organism.TopAppBar
import net.thunderbird.components.ui.bolt.template.Scaffold
import net.thunderbird.core.ui.contract.mvi.observeWithoutEffect
import org.koin.compose.viewmodel.koinViewModel

/**
 * The calendar tab: agenda and month view of the calendars on the device.
 *
 * @param onSetupSyncClick Opens the setup of calendar and contact sync (DAVx5 hand-off).
 */
@Composable
fun CalendarScreen(
    onSetupSyncClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val viewModel: CalendarTabContract.ViewModel = koinViewModel<CalendarViewModel>()
    val (state, dispatch) = viewModel.observeWithoutEffect()
    val context = LocalContext.current

    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = stringResource(R.string.firestrike_calendar_title),
                actions = {
                    FirestrikeIconButton(
                        imageVector = Icons.Outlined.Add,
                        contentDescription = stringResource(R.string.firestrike_calendar_new_event),
                        onClick = {
                            val current = state.value
                            val begin = AgendaGrouping.newEventBegin(
                                nowMillis = System.currentTimeMillis(),
                                timeZone = current.timeZone,
                                selectedDay = current.selectedDay.takeIf { current.mode == Mode.Month },
                            )
                            context.startActivityOrShowMessage(
                                CalendarIntents.insert(begin, begin + AgendaGrouping.MILLIS_PER_HOUR),
                            )
                        },
                    )
                },
            )
        },
    ) { contentPadding ->
        PermissionGate(
            permission = Manifest.permission.READ_CALENDAR,
            deniedTitle = stringResource(R.string.firestrike_calendar_permission_title),
            deniedText = stringResource(R.string.firestrike_calendar_permission_text),
            modifier = Modifier.padding(contentPadding),
        ) {
            LaunchedEffect(Unit) {
                dispatch(Event.Load)
            }

            CalendarContent(
                state = state.value,
                onEvent = dispatch,
                onSetupSyncClick = onSetupSyncClick,
                modifier = Modifier.padding(contentPadding),
            )
        }
    }
}

@Composable
private fun CalendarContent(
    state: State,
    onEvent: (Event) -> Unit,
    onSetupSyncClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxSize()) {
        CalendarModeSwitch(
            mode = state.mode,
            onAgendaClick = { onEvent(Event.ShowAgenda) },
            onMonthClick = { onEvent(Event.ShowMonth) },
        )

        if (state.isLoading) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        } else {
            when (state.mode) {
                Mode.Agenda -> AgendaList(
                    state = state,
                    onSetupSyncClick = onSetupSyncClick,
                )

                Mode.Month -> MonthView(
                    state = state,
                    onEvent = onEvent,
                )
            }
        }
    }
}
