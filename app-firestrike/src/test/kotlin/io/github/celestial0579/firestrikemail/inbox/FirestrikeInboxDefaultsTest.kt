package io.github.celestial0579.firestrikemail.inbox

import assertk.assertThat
import assertk.assertions.isEqualTo
import assertk.assertions.isNull
import kotlin.test.Test
import net.thunderbird.core.common.action.SwipeAction
import net.thunderbird.core.common.action.SwipeActions
import net.thunderbird.core.preference.display.inboxSettings.DisplayInboxSettingKey
import net.thunderbird.core.preference.display.inboxSettings.DisplayInboxSettings
import net.thunderbird.core.preference.interaction.InteractionSettingKey
import net.thunderbird.core.preference.interaction.InteractionSettings

class FirestrikeInboxDefaultsTest {
    private val nothingSaved: (String) -> Boolean = { false }
    private val everythingSaved: (String) -> Boolean = { true }

    @Test
    fun `fresh install shows the sender above the subject`() {
        val result = FirestrikeInboxDefaults.inboxSettings(DisplayInboxSettings(), nothingSaved)

        assertThat(result).isEqualTo(DisplayInboxSettings(isMessageListSenderAboveSubject = true))
    }

    @Test
    fun `saved sender position is kept`() {
        val current = DisplayInboxSettings(isMessageListSenderAboveSubject = false)

        val result = FirestrikeInboxDefaults.inboxSettings(current, everythingSaved)

        assertThat(result).isNull()
    }

    @Test
    fun `unsaved sender position that already matches needs no write`() {
        val current = DisplayInboxSettings(isMessageListSenderAboveSubject = true)

        val result = FirestrikeInboxDefaults.inboxSettings(current, nothingSaved)

        assertThat(result).isNull()
    }

    @Test
    fun `other inbox settings are kept`() {
        val current = DisplayInboxSettings(isShowUnifiedInbox = true, isThreadedViewEnabled = false)

        val result = FirestrikeInboxDefaults.inboxSettings(current, nothingSaved)

        assertThat(result).isEqualTo(current.copy(isMessageListSenderAboveSubject = true))
    }

    @Test
    fun `fresh install swipes right to archive and left to delete`() {
        val result = FirestrikeInboxDefaults.interactionSettings(InteractionSettings(), nothingSaved)

        assertThat(result?.swipeActions).isEqualTo(
            SwipeActions(leftAction = SwipeAction.Delete, rightAction = SwipeAction.Archive),
        )
    }

    @Test
    fun `saved swipe actions are kept`() {
        val current = InteractionSettings(
            swipeActions = SwipeActions(leftAction = SwipeAction.ToggleRead, rightAction = SwipeAction.ToggleStar),
        )

        val result = FirestrikeInboxDefaults.interactionSettings(current, everythingSaved)

        assertThat(result).isNull()
    }

    @Test
    fun `only the unsaved swipe direction gets the Firestrike action`() {
        val current = InteractionSettings(
            swipeActions = SwipeActions(leftAction = SwipeAction.ToggleRead, rightAction = SwipeAction.ToggleSelection),
        )
        val leftSaved: (String) -> Boolean = { key -> key == InteractionSettingKey.SwipeActionLeft.value }

        val result = FirestrikeInboxDefaults.interactionSettings(current, leftSaved)

        assertThat(result?.swipeActions).isEqualTo(
            SwipeActions(leftAction = SwipeAction.ToggleRead, rightAction = SwipeAction.Archive),
        )
    }

    @Test
    fun `other interaction settings are kept`() {
        val current = InteractionSettings(isConfirmDelete = true, useVolumeKeysForNavigation = true)

        val result = FirestrikeInboxDefaults.interactionSettings(current, nothingSaved)

        assertThat(result).isEqualTo(current.copy(swipeActions = FirestrikeInboxDefaults.swipeActions))
    }

    @Test
    fun `defaults are checked under the upstream preference keys`() {
        val asked = mutableListOf<String>()
        val recordingIsSaved: (String) -> Boolean = { key ->
            asked += key
            false
        }

        FirestrikeInboxDefaults.inboxSettings(DisplayInboxSettings(), recordingIsSaved)
        FirestrikeInboxDefaults.interactionSettings(InteractionSettings(), recordingIsSaved)

        assertThat(asked).isEqualTo(
            listOf(
                DisplayInboxSettingKey.MessageListSenderAboveSubject.value,
                InteractionSettingKey.SwipeActionLeft.value,
                InteractionSettingKey.SwipeActionRight.value,
            ),
        )
    }
}
