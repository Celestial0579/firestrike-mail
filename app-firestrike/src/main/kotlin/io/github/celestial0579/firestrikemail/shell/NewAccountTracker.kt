package io.github.celestial0579.firestrikemail.shell

import android.content.Context
import androidx.core.content.edit

/**
 * Remembers which mail accounts the app has seen, to offer the calendar and contacts setup once for each account
 * added after this version was installed.
 */
internal class NewAccountTracker(
    private val store: KnownAccountsStore,
) {
    /**
     * Records the current accounts the first time it is called. Accounts that existed before (after an update of
     * the app) do not count as new.
     */
    fun initializeIfNeeded(currentAccountUuids: List<String>) {
        if (store.load() == null) {
            store.save(currentAccountUuids.toSet())
        }
    }

    /**
     * Returns the accounts that are new since the last call, in the given order, and records the current accounts.
     * Returns nothing while [initializeIfNeeded] has not been called.
     */
    fun takeNewAccounts(currentAccountUuids: List<String>): List<String> {
        val known = store.load() ?: return emptyList()
        val newAccounts = newAccounts(known = known, current = currentAccountUuids)

        if (newAccounts.isNotEmpty() || known != currentAccountUuids.toSet()) {
            store.save(currentAccountUuids.toSet())
        }
        return newAccounts
    }

    companion object {
        fun newAccounts(known: Set<String>, current: List<String>): List<String> {
            return current.filter { it !in known }.distinct()
        }
    }
}

/**
 * Storage of the account UUIDs [NewAccountTracker] has seen; `null` before the first save.
 */
internal interface KnownAccountsStore {
    fun load(): Set<String>?

    fun save(accountUuids: Set<String>)
}

internal class SharedPreferencesKnownAccountsStore(context: Context) : KnownAccountsStore {
    private val preferences = context.getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE)

    override fun load(): Set<String>? {
        // The returned set must not be changed, so copy it.
        return preferences.getStringSet(KEY_KNOWN_ACCOUNTS, null)?.toSet()
    }

    override fun save(accountUuids: Set<String>) {
        preferences.edit {
            putStringSet(KEY_KNOWN_ACCOUNTS, accountUuids.toSet())
        }
    }

    private companion object {
        const val PREFERENCES_NAME = "firestrike_shell"
        const val KEY_KNOWN_ACCOUNTS = "known_accounts"
    }
}
