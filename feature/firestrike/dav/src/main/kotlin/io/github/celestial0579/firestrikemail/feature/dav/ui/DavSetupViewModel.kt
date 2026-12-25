package io.github.celestial0579.firestrikemail.feature.dav.ui

import androidx.lifecycle.viewModelScope
import io.github.celestial0579.firestrikemail.feature.dav.DavAccount
import io.github.celestial0579.firestrikemail.feature.dav.DavAccountSource
import io.github.celestial0579.firestrikemail.feature.dav.discovery.DavDiscovery
import io.github.celestial0579.firestrikemail.feature.dav.handoff.DavLoginRequests
import io.github.celestial0579.firestrikemail.feature.dav.ui.DavSetupContract.Event
import io.github.celestial0579.firestrikemail.feature.dav.ui.DavSetupContract.State
import io.github.celestial0579.firestrikemail.feature.dav.ui.DavSetupContract.Step
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import net.thunderbird.core.ui.contract.mvi.BaseViewModel

internal class DavSetupViewModel(
    private val accountSource: DavAccountSource,
    private val discovery: DavDiscovery,
) : BaseViewModel<State, Event, Nothing>(initialState = State()),
    DavSetupContract.ViewModel {

    override fun event(event: Event) {
        when (event) {
            is Event.Start -> handleOneTimeEvent(event) { start(event.accountUuid) }
            is Event.AccountSelected -> selectAccount(event.account)
            Event.SearchClicked -> search()
        }
    }

    private fun start(accountUuid: String?) {
        viewModelScope.launch {
            val accounts = withContext(Dispatchers.IO) { accountSource.accounts() }
            val preselected = accounts.firstOrNull { it.uuid == accountUuid } ?: accounts.singleOrNull()

            updateState {
                it.copy(
                    accounts = accounts,
                    selectedAccount = preselected,
                    step = when {
                        preselected != null -> Step.Intro
                        accounts.isEmpty() -> Step.NoAccount
                        else -> Step.ChooseAccount
                    },
                )
            }
        }
    }

    private fun selectAccount(account: DavAccount) {
        updateState {
            it.copy(selectedAccount = account, step = Step.Intro, result = null, loginRequests = emptyList())
        }
    }

    private fun search() {
        val account = state.value.selectedAccount ?: return
        if (state.value.step == Step.Searching) return

        updateState { it.copy(step = Step.Searching) }
        viewModelScope.launch {
            val result = discovery.discover(account.email)
            val loginRequests = DavLoginRequests.from(result, account.username)

            updateState {
                it.copy(
                    step = if (result == null || result.isEmpty) Step.NotFound else Step.Found,
                    result = result,
                    loginRequests = loginRequests,
                )
            }
        }
    }
}
