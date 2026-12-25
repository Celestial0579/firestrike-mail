package io.github.celestial0579.firestrikemail.feature.dav.discovery

import assertk.assertThat
import assertk.assertions.isEqualTo
import assertk.assertions.isNull
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import okhttp3.OkHttpClient
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer

class OkHttpWellKnownResolverTest {
    private val server = MockWebServer()
    private val resolver = OkHttpWellKnownResolver(OkHttpClient())

    @BeforeTest
    fun setUp() {
        server.start()
    }

    @AfterTest
    fun tearDown() {
        server.shutdown()
    }

    @Test
    fun `follows a relative redirect to the context path`() {
        server.enqueue(MockResponse().setResponseCode(301).addHeader("Location", "/dav/"))
        server.enqueue(MockResponse().setResponseCode(401))

        val result = resolver.resolveUrl(server.url("/.well-known/caldav"))

        assertThat(result).isEqualTo(server.url("/dav/"))
    }

    @Test
    fun `follows several redirects`() {
        server.enqueue(MockResponse().setResponseCode(302).addHeader("Location", "/remote/"))
        val absoluteLocation = server.url("/remote/dav/").toString()
        server.enqueue(MockResponse().setResponseCode(308).addHeader("Location", absoluteLocation))
        server.enqueue(MockResponse().setResponseCode(207))

        val result = resolver.resolveUrl(server.url("/.well-known/carddav"))

        assertThat(result).isEqualTo(server.url("/remote/dav/"))
    }

    @Test
    fun `sends PROPFIND with depth 0 and no credentials`() {
        server.enqueue(MockResponse().setResponseCode(207))

        resolver.resolveUrl(server.url("/.well-known/caldav"))

        val request = server.takeRequest()
        assertThat(request.method).isEqualTo("PROPFIND")
        assertThat(request.getHeader("Depth")).isEqualTo("0")
        assertThat(request.getHeader("Authorization")).isNull()
    }

    @Test
    fun `DAV answer at the well-known URI itself is a result`() {
        server.enqueue(MockResponse().setResponseCode(401))

        val result = resolver.resolveUrl(server.url("/.well-known/caldav"))

        assertThat(result).isEqualTo(server.url("/.well-known/caldav"))
    }

    @Test
    fun `missing well-known URI is no result`() {
        server.enqueue(MockResponse().setResponseCode(404))

        val result = resolver.resolveUrl(server.url("/.well-known/caldav"))

        assertThat(result).isNull()
    }

    @Test
    fun `a web page that answers every path is no result`() {
        server.enqueue(MockResponse().setResponseCode(301).addHeader("Location", "/"))
        server.enqueue(MockResponse().setResponseCode(200).setBody("<html></html>"))

        val result = resolver.resolveUrl(server.url("/.well-known/caldav"))

        assertThat(result).isNull()
    }

    @Test
    fun `redirect without location is no result`() {
        server.enqueue(MockResponse().setResponseCode(301))

        val result = resolver.resolveUrl(server.url("/.well-known/caldav"))

        assertThat(result).isNull()
    }

    @Test
    fun `stops after too many redirects`() {
        repeat(OkHttpWellKnownResolver.MAX_REDIRECTS + 1) {
            server.enqueue(MockResponse().setResponseCode(302).addHeader("Location", "/loop/"))
        }
        server.enqueue(MockResponse().setResponseCode(207))

        val result = resolver.resolveUrl(server.url("/.well-known/caldav"))

        assertThat(result).isNull()
        assertThat(server.requestCount).isEqualTo(OkHttpWellKnownResolver.MAX_REDIRECTS + 1)
    }

    @Test
    fun `unreachable server is no result`() {
        val stoppedServer = MockWebServer().apply { start() }
        val url = stoppedServer.url("/.well-known/caldav")
        stoppedServer.shutdown()

        val result = resolver.resolveUrl(url)

        assertThat(result).isNull()
    }
}
