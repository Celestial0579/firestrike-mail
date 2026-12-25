package io.github.celestial0579.firestrikemail.feature.dav

/**
 * A mail account as the DAVx5 hand-off needs it.
 *
 * @param username The user name for the DAV server: the user name of the incoming mail server, which on most
 * servers is also the DAV user name.
 */
data class DavAccount(
    val uuid: String,
    val email: String,
    val username: String,
)

/**
 * Provides the mail accounts. Implemented by the app module, so this module does not depend on the mail code.
 */
fun interface DavAccountSource {
    fun accounts(): List<DavAccount>
}
