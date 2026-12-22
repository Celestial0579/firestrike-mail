package io.github.celestial0579.firestrikemail.provider

import io.github.celestial0579.firestrikemail.R
import net.thunderbird.feature.navigation.changelog.api.ChangelogConfigProvider

class FirestrikeChangelogConfigProvider : ChangelogConfigProvider {
    override val changelogIndexResId: Int = R.raw.changelog_index
}
