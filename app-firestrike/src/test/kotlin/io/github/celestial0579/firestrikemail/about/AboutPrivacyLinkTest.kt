package io.github.celestial0579.firestrikemail.about

import assertk.assertThat
import assertk.assertions.contains
import assertk.assertions.isEqualTo
import assertk.assertions.isTrue
import java.io.File
import javax.xml.parsers.DocumentBuilderFactory
import kotlin.test.Test
import org.w3c.dom.Element

/**
 * Google Play wants the privacy policy linked in the app. The shared About screen shows the entry only when
 * `app_privacy_policy_url` is set (see FIRESTRIKE.md, "Changes to shared modules").
 *
 * Unit tests run in the module directory, so the files are read from the source tree.
 */
class AboutPrivacyLinkTest {
    private val firestrikeConstants = File("src/main/res/values/constants.xml")
    private val aboutScreen = File("../legacy/ui/legacy/src/main/java/com/fsck/k9/ui/settings/AboutFragment.kt")

    @Test
    fun `Firestrike sets the privacy policy address`() {
        assertThat(string(firestrikeConstants, "app_privacy_policy_url")).isEqualTo(PRIVACY_URL)
        assertThat(File("../PRIVACY-FIRESTRIKE.md").isFile).isTrue()
    }

    @Test
    fun `About screen still shows the privacy policy entry`() {
        val source = aboutScreen.readText()
        assertThat(source).contains("R.string.app_privacy_policy_url")
        assertThat(source).contains("R.string.about_privacy_policy_title")
    }

    @Test
    fun `entry title exists in English and German`() {
        val legacy = "../legacy/ui/legacy/src/main/res"
        assertThat(string(File("$legacy/values/strings.xml"), "about_privacy_policy_title")).isEqualTo("Privacy policy")
        assertThat(string(File("$legacy/values-de/strings.xml"), "about_privacy_policy_title"))
            .isEqualTo("Datenschutzerklärung")
    }

    private fun string(file: File, name: String): String? {
        val elements = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(file)
            .documentElement.getElementsByTagName("string")
        return (0 until elements.length)
            .map { index -> elements.item(index) as Element }
            .firstOrNull { it.getAttribute("name") == name }
            ?.textContent
    }

    private companion object {
        const val PRIVACY_URL = "https://github.com/Celestial0579/firestrike-mail/blob/firestrike/PRIVACY-FIRESTRIKE.md"
    }
}
