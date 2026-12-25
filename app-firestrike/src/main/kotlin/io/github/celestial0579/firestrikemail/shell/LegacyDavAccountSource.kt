package io.github.celestial0579.firestrikemail.shell

import io.github.celestial0579.firestrikemail.feature.dav.DavAccount
import io.github.celestial0579.firestrikemail.feature.dav.DavAccountSource
import net.thunderbird.core.android.account.LegacyAccountManager

/**
 * The mail accounts for the calendar and contacts setup. The user name of the incoming server is the best guess
 * for the DAV user name; the password is never read here, it is typed in DAVx5.
 */
internal class LegacyDavAccountSource(
    private val accountManager: LegacyAccountManager,
) : DavAccountSource {
    override fun accounts(): List<DavAccount> {
        return accountManager.findAll().map { account ->
            DavAccount(
                uuid = account.id.toString(),
                email = account.email,
                username = account.incomingServerSettings.username.ifBlank { account.email },
            )
        }
    }
}
