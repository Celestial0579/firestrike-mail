package io.github.celestial0579.firestrikemail.feature.dav.discovery

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.HttpUrl

/**
 * Result of [DavDiscovery.discover]. A URL is `null` when that service was not found.
 */
data class DavDiscoveryResult(
    val domain: String,
    val calDavUrl: String?,
    val cardDavUrl: String?,
) {
    val isEmpty: Boolean
        get() = calDavUrl == null && cardDavUrl == null
}

/**
 * Finds the CalDAV and CardDAV servers of a mail domain as RFC 6764 describes it.
 */
interface DavDiscovery {
    /**
     * @return `null` if [emailAddress] has no usable domain.
     */
    suspend fun discover(emailAddress: String): DavDiscoveryResult?
}

/**
 * For each service:
 *
 * 1. DNS SRV record `_caldavs._tcp.<domain>` (or `_carddavs`). If a TXT record at the same name has a `path=`, the
 *    URL is `https://<target>:<port><path>`. Without a path, the well-known URI on the SRV target is asked.
 * 2. Otherwise the well-known URI `https://<domain>/.well-known/caldav` (or `carddav`).
 *
 * Only HTTPS URLs are returned. The lookups contain the mail domain, never the full address or a password.
 */
internal class RealDavDiscovery(
    private val srvLookup: SrvLookup,
    private val wellKnownResolver: WellKnownResolver,
) : DavDiscovery {

    override suspend fun discover(emailAddress: String): DavDiscoveryResult? {
        val domain = mailDomainOf(emailAddress) ?: return null

        return withContext(Dispatchers.IO) {
            DavDiscoveryResult(
                domain = domain,
                calDavUrl = discoverService(domain, DavService.CalDav),
                cardDavUrl = discoverService(domain, DavService.CardDav),
            )
        }
    }

    internal fun discoverService(domain: String, service: DavService): String? {
        val srvName = service.srvPrefix + domain
        val srvRecord = selectSrvRecord(srvLookup.lookupSrv(srvName))

        if (srvRecord != null) {
            val path = srvLookup.lookupTxt(srvName).firstNotNullOfOrNull(::contextPathOf)
            if (path != null) {
                httpsUrl(srvRecord.host, srvRecord.port, path)?.let { return it }
            }

            wellKnownResolver.resolve(srvRecord.host, srvRecord.port, service)?.let { return it }
        }

        return wellKnownResolver.resolve(domain, HTTPS_PORT, service)
    }

    internal companion object {
        const val HTTPS_PORT = 443

        /**
         * The domain part of [emailAddress] in lower case, or `null` if it is not a usable host name.
         */
        fun mailDomainOf(emailAddress: String): String? {
            val domain = emailAddress.trim().substringAfterLast('@', missingDelimiterValue = "")
                .trimEnd('.')
                .lowercase()
            if (domain.isEmpty() || '.' !in domain) return null

            return try {
                HttpUrl.Builder().scheme("https").host(domain).build().host
            } catch (_: IllegalArgumentException) {
                null
            }
        }

        /**
         * The SRV record to use (RFC 2782): lowest priority first, then highest weight. A target of "." means
         * the service is not offered.
         */
        fun selectSrvRecord(records: List<SrvRecord>): SrvRecord? {
            return records
                .map { it.copy(host = it.host.trimEnd('.')) }
                .filter { it.host.isNotEmpty() && it.port in 1..MAX_PORT }
                .sortedWith(compareBy<SrvRecord> { it.priority }.thenByDescending { it.weight })
                .firstOrNull()
        }

        /**
         * The context path from a TXT record text like `path=/dav/` (RFC 6764, section 4).
         */
        fun contextPathOf(txt: String): String? {
            return txt.split(' ', ';')
                .map { it.trim() }
                .firstOrNull { it.startsWith("path=", ignoreCase = true) }
                ?.substringAfter('=')
                ?.trim()
                ?.takeIf { it.startsWith("/") }
        }

        fun httpsUrl(host: String, port: Int, path: String): String? {
            return try {
                HttpUrl.Builder()
                    .scheme("https")
                    .host(host)
                    .port(port)
                    .encodedPath(path)
                    .build()
                    .toString()
            } catch (_: IllegalArgumentException) {
                null
            }
        }

        private const val MAX_PORT = 65535
    }
}
