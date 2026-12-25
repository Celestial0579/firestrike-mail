package io.github.celestial0579.firestrikemail

import io.github.celestial0579.firestrikemail.shell.FirestrikeShellHooks
import net.thunderbird.app.common.FeatureFlagApplication
import org.koin.android.ext.android.get
import org.koin.core.module.Module

class FirestrikeApp : FeatureFlagApplication() {
    /**
     * App name used only for feature flag targeting in the bundled catalog. Firestrike Mail uses the
     * flag set of the "k9" app variant, the closest upstream variant (no Thunderbird services).
     */
    override val appName: String = "k9"
    override val appVersion: String = BuildConfig.VERSION_NAME
    override val buildType: String = BuildConfig.BUILD_TYPE

    override fun provideAppModule(): Module = appModule

    override fun onCreate() {
        super.onCreate()

        // Bottom bar, account settings entry and setup offer for new accounts (see FIRESTRIKE.md).
        get<FirestrikeShellHooks>().register(this)
    }
}
