package io.github.celestial0579.firestrikemail.feature.dav.discovery

import java.io.IOException
import org.minidns.hla.DnssecResolverApi
import org.minidns.record.SRV
import org.minidns.record.TXT

/**
 * One DNS SRV record.
 */
data class SrvRecord(
    val host: String,
    val port: Int,
    val priority: Int,
    val weight: Int,
)

/**
 * DNS lookups needed for RFC 6764 (SRV and TXT records). Implementations return an empty list when the
 * lookup fails or finds nothing.
 */
interface SrvLookup {
    fun lookupSrv(name: String): List<SrvRecord>

    fun lookupTxt(name: String): List<String>
}

/**
 * [SrvLookup] with the DNS library the mail server setup already uses (MiniDNS). It asks the device's DNS servers.
 */
internal class MiniDnsSrvLookup : SrvLookup {
    override fun lookupSrv(name: String): List<SrvRecord> {
        return try {
            DnssecResolverApi.INSTANCE.resolve(name, SRV::class.java)
                .answersOrEmptySet
                .map { record ->
                    SrvRecord(
                        host = record.target.toString(),
                        port = record.port,
                        priority = record.priority,
                        weight = record.weight,
                    )
                }
        } catch (_: IOException) {
            emptyList()
        } catch (_: IllegalStateException) {
            // MiniDNS throws this for names it cannot encode.
            emptyList()
        }
    }

    override fun lookupTxt(name: String): List<String> {
        return try {
            DnssecResolverApi.INSTANCE.resolve(name, TXT::class.java)
                .answersOrEmptySet
                .map { record -> record.text }
        } catch (_: IOException) {
            emptyList()
        } catch (_: IllegalStateException) {
            // MiniDNS throws this for names it cannot encode.
            emptyList()
        }
    }
}
