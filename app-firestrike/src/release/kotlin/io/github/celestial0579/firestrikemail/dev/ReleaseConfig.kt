package io.github.celestial0579.firestrikemail.dev

import app.k9mail.autodiscovery.api.AutoDiscovery
import io.github.celestial0579.firestrikemail.featureflag.FirestrikeFeatureFlagProvider
import net.thunderbird.backend.api.BackendFactory
import net.thunderbird.core.featureflag.inject.qualifier.InjectQualifier
import net.thunderbird.core.featureflag.provider.CatalogFeatureFlagProvider
import org.koin.core.module.Module
import org.koin.core.qualifier.named

fun Module.developmentModuleAdditions() {
    single<Map<String, BackendFactory>>(named("developmentBackends")) {
        emptyMap()
    }
    single<List<AutoDiscovery>>(named("extraAutoDiscoveries")) {
        emptyList()
    }
    // Pinned Firestrike flags; every other flag comes from the bundled catalog.
    single<CatalogFeatureFlagProvider>(named(InjectQualifier.InMemory)) {
        FirestrikeFeatureFlagProvider()
    }
}
