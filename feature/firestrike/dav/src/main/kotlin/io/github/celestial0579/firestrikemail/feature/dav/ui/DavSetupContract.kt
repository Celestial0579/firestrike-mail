package io.github.celestial0579.firestrikemail.feature.dav.ui

import io.github.celestial0579.firestrikemail.feature.dav.DavAccount
import io.github.celestial0579.firestrikemail.feature.dav.discovery.DavDiscoveryResult
import io.github.celestial0579.firestrikemail.feature.dav.handoff.DavLoginRequest
import net.thunderbird.core.ui.contract.mvi.UnidirectionalViewModel

interface DavSetupContract {

    interface ViewModel : UnidirectionalViewModel<State, Event, Nothing>

    data class State(
        val step: Step = Step.Loading,
        val accounts: List<DavAccount> = emptyList(),
        val selectedAccount: DavAccount? = null,
        val result: DavDiscoveryResult? = null,
        val loginRequests: List<DavLoginRequest> = emptyList(),
    )

    enum class Step {
        Loading,
        NoAccount,
        ChooseAccount,
        Intro,
        Searching,
        Found,
        NotFound,
    }

    sealed interface Event {
        data class Start(val accountUuid: String?) : Event
        data class AccountSelected(val account: DavAccount) : Event
        data object SearchClicked : Event
    }
}
