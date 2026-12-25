package io.github.celestial0579.firestrikemail.feature.contacts.ui

import io.github.celestial0579.firestrikemail.feature.contacts.data.ContactDetail
import io.github.celestial0579.firestrikemail.feature.contacts.data.ContactSummary
import io.github.celestial0579.firestrikemail.feature.contacts.domain.ContactSection
import net.thunderbird.core.ui.contract.mvi.UnidirectionalViewModel

internal interface ContactsTabContract {

    interface ViewModel : UnidirectionalViewModel<State, Event, Nothing>

    data class State(
        val isLoading: Boolean = true,
        val hasContacts: Boolean = false,
        val query: String = "",
        val sections: List<ContactSection> = emptyList(),
        val selectedContactId: Long? = null,
        val isDetailLoading: Boolean = false,
        val detail: ContactDetail? = null,
    )

    sealed interface Event {
        data object Load : Event
        data class QueryChanged(val query: String) : Event
        data class ContactClicked(val contact: ContactSummary) : Event
        data object CloseDetail : Event
    }
}
