package io.github.celestial0579.firestrikemail.feature.dav

import io.github.celestial0579.firestrikemail.feature.dav.discovery.DavDiscovery
import io.github.celestial0579.firestrikemail.feature.dav.discovery.MiniDnsSrvLookup
import io.github.celestial0579.firestrikemail.feature.dav.discovery.OkHttpWellKnownResolver
import io.github.celestial0579.firestrikemail.feature.dav.discovery.RealDavDiscovery
import io.github.celestial0579.firestrikemail.feature.dav.discovery.SrvLookup
import io.github.celestial0579.firestrikemail.feature.dav.discovery.WellKnownResolver
import io.github.celestial0579.firestrikemail.feature.dav.ui.DavSetupViewModel
import org.koin.core.module.Module
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

/**
 * Needs an `OkHttpClient` and a [DavAccountSource] from the app.
 */
val featureFirestrikeDavModule: Module = module {
    factory<SrvLookup> { MiniDnsSrvLookup() }
    factory<WellKnownResolver> { OkHttpWellKnownResolver(baseClient = get()) }
    factory<DavDiscovery> { RealDavDiscovery(srvLookup = get(), wellKnownResolver = get()) }

    viewModel {
        DavSetupViewModel(
            accountSource = get(),
            discovery = get(),
        )
    }
}
