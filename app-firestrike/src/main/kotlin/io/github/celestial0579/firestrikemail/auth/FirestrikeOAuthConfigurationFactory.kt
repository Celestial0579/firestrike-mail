package io.github.celestial0579.firestrikemail.auth

import net.thunderbird.core.common.oauth.OAuthConfiguration
import net.thunderbird.core.common.oauth.OAuthConfigurationFactory

/**
 * Firestrike Mail ships no OAuth client registrations (no Google, Microsoft or other provider client ids).
 *
 * Accounts sign in with the user name and password of their own mail server. If OAuth providers are added
 * later, each needs its own client registration and a redirect URI using the scheme of the application id
 * (`io.github.celestial0579.firestrikemail`), which the app already receives (see legacy/common manifest).
 */
class FirestrikeOAuthConfigurationFactory : OAuthConfigurationFactory {
    override fun createConfigurations(): Map<List<String>, OAuthConfiguration> = emptyMap()
}
