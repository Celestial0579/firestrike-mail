package io.github.celestial0579.firestrikemail.feature.dav.discovery

import assertk.assertThat
import assertk.assertions.containsExactly
import assertk.assertions.isEqualTo
import assertk.assertions.isNull
import kotlin.test.Test
import kotlinx.coroutines.test.runTest

class RealDavDiscoveryTest {

    @Test
    fun `SRV record with TXT path gives the URL without any HTTP request`() = runTest {
        val srvLookup = FakeSrvLookup(
            srv = mapOf("_caldavs._tcp.example.org" to listOf(SrvRecord("dav.example.org.", 8443, 0, 1))),
            txt = mapOf("_caldavs._tcp.example.org" to listOf("path=/caldav/")),
        )
        val wellKnown = FakeWellKnownResolver()
        val discovery = RealDavDiscovery(srvLookup, wellKnown)

        val result = discovery.discover("user@example.org")

        assertThat(result?.calDavUrl).isEqualTo("https://dav.example.org:8443/caldav/")
        assertThat(wellKnown.requests).containsExactly(
            WellKnownRequest("example.org", 443, DavService.CardDav),
        )
    }

    @Test
    fun `SRV record without TXT path asks the well-known URI on the SRV target`() = runTest {
        val srvLookup = FakeSrvLookup(
            srv = mapOf("_carddavs._tcp.example.org" to listOf(SrvRecord("dav.example.org", 443, 0, 1))),
        )
        val wellKnown = FakeWellKnownResolver(
            answers = mapOf(
                WellKnownRequest("dav.example.org", 443, DavService.CardDav) to "https://dav.example.org/card/",
            ),
        )
        val discovery = RealDavDiscovery(srvLookup, wellKnown)

        val result = discovery.discover("user@example.org")

        assertThat(result?.cardDavUrl).isEqualTo("https://dav.example.org/card/")
    }

    @Test
    fun `without SRV record the well-known URI of the mail domain is asked`() = runTest {
        val wellKnown = FakeWellKnownResolver(
            answers = mapOf(
                WellKnownRequest("example.org", 443, DavService.CalDav) to "https://example.org/dav/",
                WellKnownRequest("example.org", 443, DavService.CardDav) to "https://example.org/dav/",
            ),
        )
        val discovery = RealDavDiscovery(FakeSrvLookup(), wellKnown)

        val result = discovery.discover("User@Example.ORG")

        assertThat(result).isEqualTo(
            DavDiscoveryResult(
                domain = "example.org",
                calDavUrl = "https://example.org/dav/",
                cardDavUrl = "https://example.org/dav/",
            ),
        )
    }

    @Test
    fun `SRV target without DAV service falls back to the mail domain`() = runTest {
        val srvLookup = FakeSrvLookup(
            srv = mapOf("_caldavs._tcp.example.org" to listOf(SrvRecord("old.example.org", 443, 0, 1))),
        )
        val wellKnown = FakeWellKnownResolver(
            answers = mapOf(WellKnownRequest("example.org", 443, DavService.CalDav) to "https://example.org/dav/"),
        )
        val discovery = RealDavDiscovery(srvLookup, wellKnown)

        val result = discovery.discover("user@example.org")

        assertThat(result?.calDavUrl).isEqualTo("https://example.org/dav/")
    }

    @Test
    fun `nothing found gives an empty result`() = runTest {
        val discovery = RealDavDiscovery(FakeSrvLookup(), FakeWellKnownResolver())

        val result = discovery.discover("user@example.org")

        assertThat(result?.isEmpty).isEqualTo(true)
    }

    @Test
    fun `address without usable domain gives no result and no lookup`() = runTest {
        val wellKnown = FakeWellKnownResolver()
        val discovery = RealDavDiscovery(FakeSrvLookup(), wellKnown)

        assertThat(discovery.discover("user")).isNull()
        assertThat(discovery.discover("user@localhost")).isNull()
        assertThat(discovery.discover("user@")).isNull()
        assertThat(wellKnown.requests.size).isEqualTo(0)
    }

    @Test
    fun `mail domain is the part after the last at sign`() {
        assertThat(RealDavDiscovery.mailDomainOf(" \"a@b\"@Mail.Example.org ")).isEqualTo("mail.example.org")
        assertThat(RealDavDiscovery.mailDomainOf("user@example.org.")).isEqualTo("example.org")
        assertThat(RealDavDiscovery.mailDomainOf("user@exa mple.org")).isNull()
    }

    @Test
    fun `SRV record selection follows priority, then weight, and skips the dot target`() {
        val records = listOf(
            SrvRecord(".", 443, 0, 100),
            SrvRecord("b.example.org", 443, 10, 1),
            SrvRecord("c.example.org", 443, 5, 1),
            SrvRecord("d.example.org", 443, 5, 50),
            SrvRecord("e.example.org", 0, 1, 1),
        )

        assertThat(RealDavDiscovery.selectSrvRecord(records)).isEqualTo(SrvRecord("d.example.org", 443, 5, 50))
        assertThat(RealDavDiscovery.selectSrvRecord(listOf(SrvRecord(".", 443, 0, 0)))).isNull()
    }

    @Test
    fun `context path from TXT record`() {
        assertThat(RealDavDiscovery.contextPathOf("path=/dav/")).isEqualTo("/dav/")
        assertThat(RealDavDiscovery.contextPathOf("Path=/remote.php/dav")).isEqualTo("/remote.php/dav")
        assertThat(RealDavDiscovery.contextPathOf("txtvers=1 path=/cal/")).isEqualTo("/cal/")
        assertThat(RealDavDiscovery.contextPathOf("path=relative")).isNull()
        assertThat(RealDavDiscovery.contextPathOf("v=spf1 -all")).isNull()
    }

    @Test
    fun `https URL leaves out the default port`() {
        assertThat(RealDavDiscovery.httpsUrl("dav.example.org", 443, "/dav/")).isEqualTo("https://dav.example.org/dav/")
        assertThat(RealDavDiscovery.httpsUrl("dav.example.org", 8443, "/")).isEqualTo("https://dav.example.org:8443/")
    }

    private class FakeSrvLookup(
        private val srv: Map<String, List<SrvRecord>> = emptyMap(),
        private val txt: Map<String, List<String>> = emptyMap(),
    ) : SrvLookup {
        override fun lookupSrv(name: String): List<SrvRecord> = srv[name].orEmpty()

        override fun lookupTxt(name: String): List<String> = txt[name].orEmpty()
    }

    private data class WellKnownRequest(val host: String, val port: Int, val service: DavService)

    private class FakeWellKnownResolver(
        private val answers: Map<WellKnownRequest, String> = emptyMap(),
    ) : WellKnownResolver {
        val requests = mutableListOf<WellKnownRequest>()

        override fun resolve(host: String, port: Int, service: DavService): String? {
            val request = WellKnownRequest(host, port, service)
            requests += request
            return answers[request]
        }
    }
}
