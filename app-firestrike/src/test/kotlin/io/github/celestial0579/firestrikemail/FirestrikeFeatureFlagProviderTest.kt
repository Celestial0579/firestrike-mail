package io.github.celestial0579.firestrikemail

import assertk.assertThat
import assertk.assertions.isEqualTo
import io.github.celestial0579.firestrikemail.featureflag.FirestrikeFeatureFlagProvider
import kotlin.test.Test
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import net.thunderbird.core.featureflag.FeatureFlagKey
import net.thunderbird.core.featureflag.FeatureFlagResult
import net.thunderbird.core.featureflag.keys.GeneratedFeatureFlagKey
import net.thunderbird.core.featureflag.provider.CatalogFeatureFlagProvider
import net.thunderbird.core.featureflag.provider.ProviderMetadata

class FirestrikeFeatureFlagProviderTest {
    private val otherKey = object : FeatureFlagKey {
        override val key: String = "some_other_flag"
    }

    @Test
    fun `thundermail onboarding is always disabled`() {
        val provider = FirestrikeFeatureFlagProvider(delegate = AlwaysEnabledProvider())

        val result = provider.provide(GeneratedFeatureFlagKey.THUNDERMAIL_ONBOARDING_ENABLED)

        assertThat(result).isEqualTo(FeatureFlagResult.Disabled)
    }

    @Test
    fun `compose message list rows are always disabled`() {
        val provider = FirestrikeFeatureFlagProvider(delegate = AlwaysEnabledProvider())

        val result = provider.provide(GeneratedFeatureFlagKey.USE_COMPOSE_FOR_MESSAGE_LIST_ITEMS)

        assertThat(result).isEqualTo(FeatureFlagResult.Disabled)
    }

    @Test
    fun `new message list state is always disabled`() {
        val provider = FirestrikeFeatureFlagProvider(delegate = AlwaysEnabledProvider())

        val result = provider.provide(GeneratedFeatureFlagKey.ENABLE_MESSAGE_LIST_NEW_STATE)

        assertThat(result).isEqualTo(FeatureFlagResult.Disabled)
    }

    @Test
    fun `other flags are passed to the delegate`() {
        val provider = FirestrikeFeatureFlagProvider(delegate = AlwaysEnabledProvider())

        assertThat(provider.provide(otherKey)).isEqualTo(FeatureFlagResult.Enabled)
    }

    @Test
    fun `other flags are unavailable without delegate so the bundled catalog decides`() {
        val provider = FirestrikeFeatureFlagProvider()

        assertThat(provider.provide(otherKey)).isEqualTo(FeatureFlagResult.Unavailable)
    }

    @Test
    fun `provider is resolved immediately`() {
        val provider = FirestrikeFeatureFlagProvider()

        assertThat(provider.state.value).isEqualTo(CatalogFeatureFlagProvider.State.Resolved)
    }

    private class AlwaysEnabledProvider : CatalogFeatureFlagProvider {
        override val state: StateFlow<CatalogFeatureFlagProvider.State> =
            MutableStateFlow(CatalogFeatureFlagProvider.State.Resolved)
        override val metadata: ProviderMetadata = object : ProviderMetadata {
            override val name: String = "test"
        }

        override fun provide(key: FeatureFlagKey): FeatureFlagResult = FeatureFlagResult.Enabled

        override fun toString(): String = "test provider"
    }
}
