package io.github.celestial0579.firestrikemail.shell

import assertk.assertThat
import assertk.assertions.containsExactly
import assertk.assertions.isEmpty
import assertk.assertions.isEqualTo
import assertk.assertions.isNull
import kotlin.test.Test

class NewAccountTrackerTest {
    private val store = FakeKnownAccountsStore()
    private val tracker = NewAccountTracker(store)

    @Test
    fun `nothing is new before the tracker is initialized`() {
        assertThat(tracker.takeNewAccounts(listOf("a"))).isEmpty()
        assertThat(store.saved).isNull()
    }

    @Test
    fun `accounts that exist when the tracker starts are not new`() {
        tracker.initializeIfNeeded(listOf("a", "b"))

        assertThat(tracker.takeNewAccounts(listOf("a", "b"))).isEmpty()
    }

    @Test
    fun `first account of a new installation is new once`() {
        tracker.initializeIfNeeded(emptyList())

        assertThat(tracker.takeNewAccounts(listOf("a"))).containsExactly("a")
        assertThat(tracker.takeNewAccounts(listOf("a"))).isEmpty()
    }

    @Test
    fun `initializing again keeps what is known`() {
        tracker.initializeIfNeeded(emptyList())
        tracker.initializeIfNeeded(listOf("a"))

        assertThat(tracker.takeNewAccounts(listOf("a"))).containsExactly("a")
    }

    @Test
    fun `several new accounts keep their order, removed accounts are forgotten`() {
        tracker.initializeIfNeeded(listOf("a", "b"))

        assertThat(tracker.takeNewAccounts(listOf("a", "d", "c"))).containsExactly("d", "c")
        assertThat(store.saved).isEqualTo(setOf("a", "c", "d"))

        assertThat(tracker.takeNewAccounts(listOf("c"))).isEmpty()
        assertThat(store.saved).isEqualTo(setOf("c"))

        assertThat(tracker.takeNewAccounts(listOf("c", "a"))).containsExactly("a")
    }

    @Test
    fun `new accounts are listed once`() {
        assertThat(NewAccountTracker.newAccounts(known = setOf("a"), current = listOf("b", "a", "b")))
            .containsExactly("b")
    }

    private class FakeKnownAccountsStore : KnownAccountsStore {
        var saved: Set<String>? = null

        override fun load(): Set<String>? = saved

        override fun save(accountUuids: Set<String>) {
            saved = accountUuids
        }
    }
}
