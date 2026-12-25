package io.github.celestial0579.firestrikemail.featureflag

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import net.thunderbird.core.featureflag.FeatureFlagKey
import net.thunderbird.core.featureflag.FeatureFlagResult
import net.thunderbird.core.featureflag.keys.GeneratedFeatureFlagKey
import net.thunderbird.core.featureflag.provider.CatalogFeatureFlagProvider
import net.thunderbird.core.featureflag.provider.ProviderMetadata

/**
 * Highest-priority feature flag provider of Firestrike Mail (bound as the in-memory provider).
 *
 * It pins flags that must never be on in Firestrike Mail, whatever the bundled catalog says, and
 * passes every other flag to [delegate] (the debug override provider in debug builds) or reports it
 * as unavailable, so the evaluator falls through to the bundled catalog.
 *
 * Pinned flags:
 * - Thundermail onboarding: it offers sign-in to an upstream mail service and needs the upstream
 *   OAuth client, which Firestrike Mail does not ship.
 * - The unfinished Compose message lists (Compose rows in the message list, new message list state):
 *   the Firestrike message list styles the classic rows (`res/layout/message_list_item.xml`), and the
 *   Compose rows show the sender address instead of the sender name. Turn them on only together with
 *   a Firestrike style for them, see FIRESTRIKE.md.
 *
 * If a pinned flag is removed upstream, this file stops compiling; that is intended, see FIRESTRIKE.md.
 */
internal class FirestrikeFeatureFlagProvider(
    private val delegate: CatalogFeatureFlagProvider? = null,
) : CatalogFeatureFlagProvider {

    override val state: StateFlow<CatalogFeatureFlagProvider.State> =
        MutableStateFlow(CatalogFeatureFlagProvider.State.Resolved)

    override val metadata: ProviderMetadata = object : ProviderMetadata {
        override val name: String = PROVIDER_NAME
    }

    override fun provide(key: FeatureFlagKey): FeatureFlagResult {
        val pinned = PINNED_FLAGS[key.key]
        return when {
            pinned == true -> FeatureFlagResult.Enabled
            pinned == false -> FeatureFlagResult.Disabled
            delegate != null -> delegate.provide(key)
            else -> FeatureFlagResult.Unavailable
        }
    }

    override fun toString(): String = "feature-flag provider '$PROVIDER_NAME': pinned = $PINNED_FLAGS"

    companion object {
        private const val PROVIDER_NAME = "firestrike"

        val PINNED_FLAGS: Map<String, Boolean> = mapOf(
            GeneratedFeatureFlagKey.THUNDERMAIL_ONBOARDING_ENABLED.key to false,
            GeneratedFeatureFlagKey.USE_COMPOSE_FOR_MESSAGE_LIST_ITEMS.key to false,
            GeneratedFeatureFlagKey.ENABLE_MESSAGE_LIST_NEW_STATE.key to false,
        )
    }
}
