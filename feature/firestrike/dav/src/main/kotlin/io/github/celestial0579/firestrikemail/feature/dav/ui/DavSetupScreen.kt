package io.github.celestial0579.firestrikemail.feature.dav.ui

import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import io.github.celestial0579.firestrikemail.feature.common.ui.FirestrikeFilledButton
import io.github.celestial0579.firestrikemail.feature.common.ui.FirestrikeIconButton
import io.github.celestial0579.firestrikemail.feature.common.ui.FirestrikeOutlinedButton
import io.github.celestial0579.firestrikemail.feature.dav.R
import io.github.celestial0579.firestrikemail.feature.dav.discovery.DavDiscoveryResult
import io.github.celestial0579.firestrikemail.feature.dav.handoff.DavLoginRequest
import io.github.celestial0579.firestrikemail.feature.dav.handoff.Davx5
import io.github.celestial0579.firestrikemail.feature.dav.ui.DavSetupContract.Event
import io.github.celestial0579.firestrikemail.feature.dav.ui.DavSetupContract.State
import io.github.celestial0579.firestrikemail.feature.dav.ui.DavSetupContract.Step
import net.thunderbird.components.ui.bolt.atom.CircularProgressIndicator
import net.thunderbird.components.ui.bolt.atom.card.CardOutlined
import net.thunderbird.components.ui.bolt.atom.icon.Icons
import net.thunderbird.components.ui.bolt.atom.text.TextBodyMedium
import net.thunderbird.components.ui.bolt.atom.text.TextBodySmall
import net.thunderbird.components.ui.bolt.atom.text.TextTitleMedium
import net.thunderbird.components.ui.bolt.organism.TopAppBar
import net.thunderbird.components.ui.bolt.template.Scaffold
import net.thunderbird.components.ui.bolt.theme.BoltTheme
import net.thunderbird.core.ui.contract.mvi.observeWithoutEffect
import org.koin.compose.viewmodel.koinViewModel

@Composable
internal fun DavSetupScreen(
    accountUuid: String?,
    onClose: () -> Unit,
    viewModel: DavSetupContract.ViewModel = koinViewModel<DavSetupViewModel>(),
) {
    val (state, dispatch) = viewModel.observeWithoutEffect()

    LaunchedEffect(accountUuid) {
        dispatch(Event.Start(accountUuid))
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = stringResource(R.string.firestrike_dav_title),
                navigationIcon = {
                    FirestrikeIconButton(
                        imageVector = Icons.Outlined.ArrowBack,
                        contentDescription = stringResource(R.string.firestrike_dav_back),
                        onClick = onClose,
                    )
                },
            )
        },
    ) { contentPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(contentPadding)
                .verticalScroll(rememberScrollState())
                .padding(BoltTheme.spacings.double),
            verticalArrangement = Arrangement.spacedBy(BoltTheme.spacings.double),
        ) {
            CardOutlined(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(BoltTheme.spacings.double),
                    verticalArrangement = Arrangement.spacedBy(BoltTheme.spacings.oneHalf),
                ) {
                    TextTitleMedium(text = stringResource(R.string.firestrike_dav_card_title))
                    TextBodyMedium(text = stringResource(R.string.firestrike_dav_card_text))
                    DavSetupStepContent(state = state.value, onEvent = dispatch)
                }
            }

            FirestrikeOutlinedButton(
                text = stringResource(R.string.firestrike_dav_not_now),
                onClick = onClose,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

@Composable
private fun ColumnScope.DavSetupStepContent(
    state: State,
    onEvent: (Event) -> Unit,
) {
    when (state.step) {
        Step.Loading -> CircularProgressIndicator(modifier = Modifier.align(Alignment.CenterHorizontally))

        Step.NoAccount -> TextBodyMedium(text = stringResource(R.string.firestrike_dav_no_account))

        Step.ChooseAccount -> {
            TextBodyMedium(text = stringResource(R.string.firestrike_dav_choose_account))
            state.accounts.forEach { account ->
                FirestrikeOutlinedButton(
                    text = account.email,
                    onClick = { onEvent(Event.AccountSelected(account)) },
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }

        Step.Intro -> {
            AccountLine(email = state.selectedAccount?.email.orEmpty())
            TextBodySmall(
                text = stringResource(R.string.firestrike_dav_lookup_note),
                color = BoltTheme.colors.onSurfaceVariant,
            )
            FirestrikeFilledButton(
                text = stringResource(R.string.firestrike_dav_find_server),
                onClick = { onEvent(Event.SearchClicked) },
                modifier = Modifier.fillMaxWidth(),
            )
        }

        Step.Searching -> {
            AccountLine(email = state.selectedAccount?.email.orEmpty())
            TextBodyMedium(
                text = stringResource(R.string.firestrike_dav_searching, domainOf(state)),
            )
            CircularProgressIndicator(modifier = Modifier.align(Alignment.CenterHorizontally))
        }

        Step.Found -> {
            AccountLine(email = state.selectedAccount?.email.orEmpty())
            state.result?.let { FoundServers(result = it) }
            Davx5Handoff(loginRequests = state.loginRequests)
        }

        Step.NotFound -> {
            AccountLine(email = state.selectedAccount?.email.orEmpty())
            TextBodyMedium(text = stringResource(R.string.firestrike_dav_not_found, domainOf(state)))
            Davx5Handoff(loginRequests = state.loginRequests)
        }
    }
}

@Composable
private fun AccountLine(email: String) {
    TextBodyMedium(
        text = stringResource(R.string.firestrike_dav_account, email),
        color = BoltTheme.colors.onSurfaceVariant,
    )
}

@Composable
private fun FoundServers(result: DavDiscoveryResult) {
    val notFound = stringResource(R.string.firestrike_dav_service_not_found)
    TextBodyMedium(text = stringResource(R.string.firestrike_dav_found_caldav, result.calDavUrl ?: notFound))
    TextBodyMedium(text = stringResource(R.string.firestrike_dav_found_carddav, result.cardDavUrl ?: notFound))
}

@Composable
private fun Davx5Handoff(loginRequests: List<DavLoginRequest>) {
    val context = LocalContext.current
    var isInstalled by remember { mutableStateOf(Davx5.isInstalled(context)) }

    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        isInstalled = Davx5.isInstalled(context)
    }

    if (isInstalled) {
        val openFailed = stringResource(R.string.firestrike_dav_open_failed)
        loginRequests.forEachIndexed { index, request ->
            FirestrikeFilledButton(
                text = stringResource(buttonTextFor(index = index, count = loginRequests.size)),
                onClick = {
                    if (!Davx5.openLogin(context, request)) {
                        Toast.makeText(context, openFailed, Toast.LENGTH_SHORT).show()
                    }
                },
                modifier = Modifier.fillMaxWidth(),
            )
        }
        TextBodySmall(
            text = stringResource(R.string.firestrike_dav_password_note),
            color = BoltTheme.colors.onSurfaceVariant,
        )
    } else {
        TextBodyMedium(text = stringResource(R.string.firestrike_dav_not_installed))
        val openFailed = stringResource(R.string.firestrike_dav_store_failed)
        FirestrikeFilledButton(
            text = stringResource(R.string.firestrike_dav_get_f_droid),
            onClick = {
                if (!Davx5.openStorePage(context, Davx5.F_DROID_URL)) {
                    Toast.makeText(context, openFailed, Toast.LENGTH_SHORT).show()
                }
            },
            modifier = Modifier.fillMaxWidth(),
        )
        FirestrikeOutlinedButton(
            text = stringResource(R.string.firestrike_dav_get_google_play),
            onClick = {
                if (!Davx5.openStorePage(context, Davx5.GOOGLE_PLAY_URL)) {
                    Toast.makeText(context, openFailed, Toast.LENGTH_SHORT).show()
                }
            },
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

private fun buttonTextFor(index: Int, count: Int): Int = when {
    count <= 1 -> R.string.firestrike_dav_continue
    index == 0 -> R.string.firestrike_dav_continue_calendar
    else -> R.string.firestrike_dav_continue_contacts
}

private fun domainOf(state: State): String {
    return state.result?.domain ?: state.selectedAccount?.email?.substringAfterLast('@').orEmpty()
}
