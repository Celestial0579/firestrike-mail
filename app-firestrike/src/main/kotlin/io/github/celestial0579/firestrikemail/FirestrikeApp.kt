package io.github.celestial0579.firestrikemail

import io.github.celestial0579.firestrikemail.inbox.FirestrikeInboxDefaultsInitializer
import io.github.celestial0579.firestrikemail.shell.FirestrikeShellHooks
import net.thunderbird.app.common.FeatureFlagApplication
import net.thunderbird.core.preference.display.inboxSettings.DisplayInboxSettingsPreferenceManager
import net.thunderbird.core.preference.interaction.InteractionSettingsPreferenceManager
import net.thunderbird.core.preference.storage.StorageProvider
import org.koin.android.ext.android.get
import org.koin.android.ext.android.inject
import org.koin.core.module.Module

class FirestrikeApp : FeatureFlagApplication() {
    private val storageProvider: StorageProvider by inject()
    private val inboxSettingsManager: DisplayInboxSettingsPreferenceManager by inject()
    private val interactionSettingsManager: InteractionSettingsPreferenceManager by inject()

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

        FirestrikeInboxDefaultsInitializer(
            storageProvider = storageProvider,
            inboxSettingsManager = inboxSettingsManager,
            interactionSettingsManager = interactionSettingsManager,
        ).applyToUnsavedSettings()

        // Bottom bar, account settings entry and setup offer for new accounts (see FIRESTRIKE.md).
        get<FirestrikeShellHooks>().register(this)
    }
}
