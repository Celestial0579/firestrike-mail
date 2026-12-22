package io.github.celestial0579.firestrikemail

import assertk.assertThat
import assertk.assertions.isEmpty
import io.github.celestial0579.firestrikemail.auth.FirestrikeOAuthConfigurationFactory
import kotlin.test.Test

class FirestrikeOAuthConfigurationFactoryTest {
    @Test
    fun `ships no OAuth client registrations`() {
        assertThat(FirestrikeOAuthConfigurationFactory().createConfigurations()).isEmpty()
    }
}
