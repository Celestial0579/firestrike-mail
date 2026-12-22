package io.github.celestial0579.firestrikemail.featureflag

import net.thunderbird.core.featureflag.model.AppVariantOverrides
import net.thunderbird.core.featureflag.model.BaseAppVariantOverrides
import net.thunderbird.core.featureflag.model.FlagOverrides

/**
 * Feature flag overrides per build variant, read from the "k9" section of the bundled catalog
 * (see [io.github.celestial0579.firestrikemail.FirestrikeApp.appName]).
 *
 * @param wrapper Map containing variant names as keys and their corresponding FlagOverrides.
 */
class FirestrikeOverrides(wrapper: Map<String, FlagOverrides>) : BaseAppVariantOverrides(wrapper) {
    companion object {
        val Factory = AppVariantOverrides.Factory { wrapper -> FirestrikeOverrides(wrapper) }
    }
}
