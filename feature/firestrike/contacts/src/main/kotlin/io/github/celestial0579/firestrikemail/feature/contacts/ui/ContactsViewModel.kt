package io.github.celestial0579.firestrikemail.feature.contacts.ui

import androidx.lifecycle.viewModelScope
import io.github.celestial0579.firestrikemail.feature.contacts.data.ContactSummary
import io.github.celestial0579.firestrikemail.feature.contacts.data.ContactsRepository
import io.github.celestial0579.firestrikemail.feature.contacts.domain.ContactGrouping
import io.github.celestial0579.firestrikemail.feature.contacts.ui.ContactsTabContract.Event
import io.github.celestial0579.firestrikemail.feature.contacts.ui.ContactsTabContract.State
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import net.thunderbird.core.ui.contract.mvi.BaseViewModel

internal class ContactsViewModel(
    private val repository: ContactsRepository,
) : BaseViewModel<State, Event, Nothing>(initialState = State()),
    ContactsTabContract.ViewModel {

    private var allContacts: List<ContactSummary> = emptyList()
    private var loadJob: Job? = null
    private var detailJob: Job? = null

    override fun event(event: Event) {
        when (event) {
            Event.Load -> handleOneTimeEvent(event, ::start)
            is Event.QueryChanged -> {
                updateState { it.copy(query = event.query, sections = sectionsFor(event.query)) }
            }

            is Event.ContactClicked -> openDetail(event.contact.id)
            Event.CloseDetail -> {
                detailJob?.cancel()
                updateState { it.copy(selectedContactId = null, detail = null, isDetailLoading = false) }
            }
        }
    }

    private fun start() {
        reload()
        viewModelScope.launch {
            repository.observeChanges().collect {
                reload()
                state.value.selectedContactId?.let(::openDetail)
            }
        }
    }

    private fun reload() {
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            allContacts = repository.loadContacts()
            updateState {
                it.copy(
                    isLoading = false,
                    hasContacts = allContacts.isNotEmpty(),
                    sections = sectionsFor(it.query),
                )
            }
        }
    }

    private fun openDetail(contactId: Long) {
        detailJob?.cancel()
        updateState { it.copy(selectedContactId = contactId, isDetailLoading = true) }
        detailJob = viewModelScope.launch {
            val detail = repository.loadContact(contactId)
            updateState { it.copy(detail = detail, isDetailLoading = false) }
        }
    }

    private fun sectionsFor(query: String) = ContactGrouping.sections(ContactGrouping.filter(allContacts, query))
}
