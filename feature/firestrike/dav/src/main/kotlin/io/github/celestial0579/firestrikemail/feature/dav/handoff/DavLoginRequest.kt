package io.github.celestial0579.firestrikemail.feature.dav.handoff

import io.github.celestial0579.firestrikemail.feature.dav.discovery.DavDiscoveryResult

/**
 * What is handed to the DAVx5 login screen: the server URL (or none, then DAVx5 starts with its "login with
 * email address" page) and the user name. A password is never part of it; the user types it in DAVx5.
 */
data class DavLoginRequest(
    val url: String?,
    val username: String,
)

/**
 * Builds the DAVx5 login requests for a discovery result.
 *
 * DAVx5 finds both services from one base URL when they are on the same server, so usually one request is
 * enough. When CalDAV and CardDAV are on different hosts, one request per service is returned.
 */
object DavLoginRequests {
    fun from(result: DavDiscoveryResult?, username: String): List<DavLoginRequest> {
        val calDavUrl = result?.calDavUrl
        val cardDavUrl = result?.cardDavUrl

        return when {
            calDavUrl == null && cardDavUrl == null -> listOf(DavLoginRequest(url = null, username = username))
            calDavUrl == null -> listOf(DavLoginRequest(url = cardDavUrl, username = username))
            cardDavUrl == null || hostOf(calDavUrl) == hostOf(cardDavUrl) ->
                listOf(DavLoginRequest(url = calDavUrl, username = username))
            else -> listOf(
                DavLoginRequest(url = calDavUrl, username = username),
                DavLoginRequest(url = cardDavUrl, username = username),
            )
        }
    }

    private fun hostOf(url: String): String {
        return url.substringAfter("://").substringBefore('/').lowercase()
    }
}
