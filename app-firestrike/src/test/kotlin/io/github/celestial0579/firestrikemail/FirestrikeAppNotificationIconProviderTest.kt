package io.github.celestial0579.firestrikemail

import assertk.assertThat
import assertk.assertions.isEqualTo
import io.github.celestial0579.firestrikemail.provider.FirestrikeAppNotificationIconProvider
import kotlin.test.Test

class FirestrikeAppNotificationIconProviderTest {
    @Test
    fun `provides the single-color brand symbol as notification icon`() {
        val provider = FirestrikeAppNotificationIconProvider()
        val icon = provider.pushNotificationIcon

        assertThat(icon).isEqualTo(R.drawable.fs_symbol_einfarbig)
    }
}
