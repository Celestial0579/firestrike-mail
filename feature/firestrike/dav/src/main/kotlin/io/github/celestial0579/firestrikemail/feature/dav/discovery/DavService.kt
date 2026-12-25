package io.github.celestial0579.firestrikemail.feature.dav.discovery

/**
 * The two DAV services of RFC 6764, with their DNS SRV name (TLS only) and well-known path.
 */
enum class DavService(
    val srvPrefix: String,
    val wellKnownPath: String,
) {
    CalDav(srvPrefix = "_caldavs._tcp.", wellKnownPath = "/.well-known/caldav"),
    CardDav(srvPrefix = "_carddavs._tcp.", wellKnownPath = "/.well-known/carddav"),
}
