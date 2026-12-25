package io.github.celestial0579.firestrikemail.shell

import io.github.celestial0579.firestrikemail.feature.calendar.featureFirestrikeCalendarModule
import io.github.celestial0579.firestrikemail.feature.common.featureFirestrikeCommonModule
import io.github.celestial0579.firestrikemail.feature.contacts.featureFirestrikeContactsModule
import io.github.celestial0579.firestrikemail.feature.dav.DavAccountSource
import io.github.celestial0579.firestrikemail.feature.dav.featureFirestrikeDavModule
import org.koin.android.ext.koin.androidContext
import org.koin.dsl.module

/**
 * Calendar, contacts and the DAVx5 hand-off, and the hooks that connect them to the mail screens.
 */
internal val shellModule = module {
    includes(
        featureFirestrikeCommonModule,
        featureFirestrikeDavModule,
        featureFirestrikeCalendarModule,
        featureFirestrikeContactsModule,
    )

    single<DavAccountSource> { LegacyDavAccountSource(accountManager = get()) }
    single<KnownAccountsStore> { SharedPreferencesKnownAccountsStore(context = androidContext()) }
    single { NewAccountTracker(store = get()) }
    single {
        FirestrikeShellHooks(
            accountManager = get(),
            newAccountTracker = get(),
            themeProvider = get(),
        )
    }
}
