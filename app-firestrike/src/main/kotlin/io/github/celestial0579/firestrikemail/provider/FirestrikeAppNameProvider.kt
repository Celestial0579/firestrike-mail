package io.github.celestial0579.firestrikemail.provider

import android.content.Context
import com.fsck.k9.preferences.FilePrefixProvider
import io.github.celestial0579.firestrikemail.R
import net.thunderbird.core.common.provider.AppNameProvider
import net.thunderbird.core.common.provider.BrandNameProvider

internal class FirestrikeAppNameProvider(
    context: Context,
) : AppNameProvider, BrandNameProvider, FilePrefixProvider {
    override val appName: String by lazy {
        context.getString(R.string.app_name)
    }

    override val brandName: String by lazy {
        context.getString(R.string.app_name)
    }

    override val filePrefix: String = "firestrike"
}
