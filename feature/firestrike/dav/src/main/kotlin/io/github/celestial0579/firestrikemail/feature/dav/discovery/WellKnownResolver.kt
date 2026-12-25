package io.github.celestial0579.firestrikemail.feature.dav.discovery

import java.io.IOException
import java.util.concurrent.TimeUnit
import okhttp3.HttpUrl
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody

/**
 * Finds the DAV context path behind a well-known URI (RFC 6764, section 5).
 */
interface WellKnownResolver {
    /**
     * @return the URL of the [service] on `https://host:port`, or `null` if the server has none.
     */
    fun resolve(host: String, port: Int, service: DavService): String?
}

/**
 * [WellKnownResolver] over HTTPS with OkHttp.
 *
 * It sends `PROPFIND` (depth 0) to the well-known URI and follows redirects itself, at most [MAX_REDIRECTS] times
 * and never from HTTPS to plain HTTP. The URL where the redirects end is the result if the server answers there
 * like a DAV server (207 Multi-Status or 401 Unauthorized); any other answer means "no service". No credentials
 * are sent.
 */
internal class OkHttpWellKnownResolver(
    baseClient: OkHttpClient,
) : WellKnownResolver {
    private val client = baseClient.newBuilder()
        .followRedirects(false)
        .followSslRedirects(false)
        .connectTimeout(TIMEOUT_SECONDS, TimeUnit.SECONDS)
        .readTimeout(TIMEOUT_SECONDS, TimeUnit.SECONDS)
        .callTimeout(CALL_TIMEOUT_SECONDS, TimeUnit.SECONDS)
        .build()

    override fun resolve(host: String, port: Int, service: DavService): String? {
        val start = try {
            HttpUrl.Builder()
                .scheme("https")
                .host(host)
                .port(port)
                .encodedPath(service.wellKnownPath)
                .build()
        } catch (_: IllegalArgumentException) {
            return null
        }

        return resolveUrl(start)?.toString()
    }

    /**
     * Follows the redirects from [start]. Visible for tests, which use a plain HTTP test server.
     */
    internal fun resolveUrl(start: HttpUrl): HttpUrl? {
        var url = start
        repeat(MAX_REDIRECTS + 1) {
            val request = Request.Builder()
                .url(url)
                .header("Depth", "0")
                .method("PROPFIND", PROPFIND_BODY.toRequestBody(XML_MEDIA_TYPE))
                .build()

            try {
                client.newCall(request).execute().use { response ->
                    when {
                        response.isRedirect -> {
                            val next = response.header("Location")?.let { url.resolve(it) } ?: return null
                            if (start.isHttps && !next.isHttps) return null
                            url = next
                        }

                        response.code in DAV_RESPONSE_CODES -> return url

                        else -> return null
                    }
                }
            } catch (_: IOException) {
                return null
            }
        }

        return null
    }

    internal companion object {
        const val MAX_REDIRECTS = 5
        private const val TIMEOUT_SECONDS = 10L
        private const val CALL_TIMEOUT_SECONDS = 20L

        private const val HTTP_MULTI_STATUS = 207
        private const val HTTP_UNAUTHORIZED = 401
        private val DAV_RESPONSE_CODES = setOf(HTTP_MULTI_STATUS, HTTP_UNAUTHORIZED)

        private val XML_MEDIA_TYPE = "application/xml; charset=utf-8".toMediaType()
        private const val PROPFIND_BODY =
            "<?xml version=\"1.0\" encoding=\"utf-8\"?>" +
                "<propfind xmlns=\"DAV:\"><prop><current-user-principal/></prop></propfind>"
    }
}
