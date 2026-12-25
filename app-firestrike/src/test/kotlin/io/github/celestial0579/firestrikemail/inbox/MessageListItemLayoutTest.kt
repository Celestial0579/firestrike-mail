package io.github.celestial0579.firestrikemail.inbox

import assertk.assertThat
import assertk.assertions.isEqualTo
import assertk.assertions.isTrue
import java.io.File
import javax.xml.parsers.DocumentBuilderFactory
import kotlin.test.Test
import org.w3c.dom.Element

/**
 * The Firestrike message list row (`res/layout/message_list_item.xml`) replaces the upstream layout of the same
 * name, which the shared MessageViewHolder inflates and reads by view id. After an upstream release changed that
 * layout, this test fails until the Firestrike copy is updated (see FIRESTRIKE.md, "Moving to a new upstream
 * release").
 *
 * Unit tests run in the module directory, so both files are read from the source tree.
 */
class MessageListItemLayoutTest {
    private val firestrikeLayout = File("src/main/res/layout/message_list_item.xml")
    private val upstreamLayout = File("../legacy/ui/legacy/src/main/res/layout/message_list_item.xml")

    @Test
    fun `both layouts are found`() {
        assertThat(firestrikeLayout.isFile).isTrue()
        assertThat(upstreamLayout.isFile).isTrue()
    }

    @Test
    fun `Firestrike row has every view id of the upstream row`() {
        assertThat(viewTypesById(firestrikeLayout).keys).isEqualTo(viewTypesById(upstreamLayout).keys)
    }

    @Test
    fun `Firestrike row keeps the upstream view types except the sender tile`() {
        val firestrike = viewTypesById(firestrikeLayout) - SENDER_TILE_ID
        val upstream = viewTypesById(upstreamLayout) - SENDER_TILE_ID

        assertThat(firestrike).isEqualTo(upstream)
        assertThat(rootType(firestrikeLayout)).isEqualTo(rootType(upstreamLayout))
    }

    @Test
    fun `sender tile is a square ImageView`() {
        assertThat(viewTypesById(firestrikeLayout)[SENDER_TILE_ID]).isEqualTo("ImageView")
    }

    private fun rootType(file: File): String = parse(file).tagName

    private fun viewTypesById(file: File): Map<String, String> {
        val elements = parse(file).getElementsByTagName("*")
        return (0 until elements.length)
            .map { index -> elements.item(index) as Element }
            .filter { element -> element.hasAttribute(ANDROID_ID) }
            .associate { element ->
                element.getAttribute(ANDROID_ID).substringAfter("/") to element.tagName
            }
    }

    private fun parse(file: File): Element {
        return DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(file).documentElement
    }

    private companion object {
        const val ANDROID_ID = "android:id"
        const val SENDER_TILE_ID = "contact_picture"
    }
}
