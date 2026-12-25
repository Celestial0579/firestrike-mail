package io.github.celestial0579.firestrikemail.feature.dav.handoff

import assertk.assertThat
import assertk.assertions.containsExactly
import io.github.celestial0579.firestrikemail.feature.dav.discovery.DavDiscoveryResult
import kotlin.test.Test

class DavLoginRequestsTest {

    @Test
    fun `one request when both services are on the same server`() {
        val result = DavDiscoveryResult(
            domain = "example.org",
            calDavUrl = "https://dav.example.org/caldav/",
            cardDavUrl = "https://DAV.example.org/carddav/",
        )

        assertThat(DavLoginRequests.from(result, "user")).containsExactly(
            DavLoginRequest(url = "https://dav.example.org/caldav/", username = "user"),
        )
    }

    @Test
    fun `one request per service when they are on different servers`() {
        val result = DavDiscoveryResult(
            domain = "example.org",
            calDavUrl = "https://calendar.example.org/",
            cardDavUrl = "https://contacts.example.org/",
        )

        assertThat(DavLoginRequests.from(result, "user")).containsExactly(
            DavLoginRequest(url = "https://calendar.example.org/", username = "user"),
            DavLoginRequest(url = "https://contacts.example.org/", username = "user"),
        )
    }

    @Test
    fun `only the service that was found`() {
        val result = DavDiscoveryResult(domain = "example.org", calDavUrl = null, cardDavUrl = "https://example.org/")

        assertThat(DavLoginRequests.from(result, "user")).containsExactly(
            DavLoginRequest(url = "https://example.org/", username = "user"),
        )
    }

    @Test
    fun `nothing found hands over the user name only`() {
        val result = DavDiscoveryResult(domain = "example.org", calDavUrl = null, cardDavUrl = null)

        assertThat(DavLoginRequests.from(result, "user@example.org")).containsExactly(
            DavLoginRequest(url = null, username = "user@example.org"),
        )
        assertThat(DavLoginRequests.from(null, "user@example.org")).containsExactly(
            DavLoginRequest(url = null, username = "user@example.org"),
        )
    }
}
