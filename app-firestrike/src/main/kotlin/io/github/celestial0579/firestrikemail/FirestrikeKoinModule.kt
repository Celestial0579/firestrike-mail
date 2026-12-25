package io.github.celestial0579.firestrikemail

import app.k9mail.feature.widget.shortcut.LauncherShortcutActivity
import com.fsck.k9.AppConfig
import com.fsck.k9.DefaultAppConfig
import com.fsck.k9.activity.MessageCompose
import io.github.celestial0579.firestrikemail.auth.FirestrikeOAuthConfigurationFactory
import io.github.celestial0579.firestrikemail.dev.developmentModuleAdditions
import io.github.celestial0579.firestrikemail.feature.featureModule
import io.github.celestial0579.firestrikemail.featureflag.firestrikeFeatureFlagModule
import io.github.celestial0579.firestrikemail.provider.providerModule
import io.github.celestial0579.firestrikemail.shell.shellModule
import io.github.celestial0579.firestrikemail.widget.provider.MessageListWidgetProvider
import io.github.celestial0579.firestrikemail.widget.provider.UnreadWidgetProvider
import io.github.celestial0579.firestrikemail.widget.widgetModule
import net.thunderbird.app.common.appCommonModule
import net.thunderbird.core.common.oauth.OAuthConfigurationFactory
import org.koin.core.qualifier.named
import org.koin.dsl.module

val appModule = module {
    includes(firestrikeFeatureFlagModule)
    includes(appCommonModule)

    includes(widgetModule)
    includes(featureModule)
    includes(providerModule)
    includes(shellModule)

    single(named("ClientInfoAppName")) { BuildConfig.CLIENT_INFO_APP_NAME }
    single(named("ClientInfoAppVersion")) { BuildConfig.VERSION_NAME }
    single<AppConfig> { appConfig }
    single<OAuthConfigurationFactory> { FirestrikeOAuthConfigurationFactory() }

    developmentModuleAdditions()
}

val appConfig = DefaultAppConfig(
    componentsToDisable = listOf(
        MessageCompose::class.java,
        LauncherShortcutActivity::class.java,
        UnreadWidgetProvider::class.java,
        MessageListWidgetProvider::class.java,
    ),
)
