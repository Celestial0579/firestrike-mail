package io.github.celestial0579.firestrikemail.inbox

import net.thunderbird.core.common.action.SwipeAction
import net.thunderbird.core.common.action.SwipeActions
import net.thunderbird.core.preference.display.inboxSettings.DisplayInboxSettingKey
import net.thunderbird.core.preference.display.inboxSettings.DisplayInboxSettings
import net.thunderbird.core.preference.display.inboxSettings.DisplayInboxSettingsPreferenceManager
import net.thunderbird.core.preference.interaction.InteractionSettingKey
import net.thunderbird.core.preference.interaction.InteractionSettings
import net.thunderbird.core.preference.interaction.InteractionSettingsPreferenceManager
import net.thunderbird.core.preference.storage.StorageProvider

/**
 * Message list defaults of Firestrike Mail: the sender on the first line (bold while unread), subject and
 * preview below it, swipe right to archive and swipe left to delete.
 *
 * Upstream keeps its defaults as constants in shared code. Firestrike Mail therefore writes its own value for
 * each of these settings that was never saved (a fresh install). A setting the user changed or imported is never
 * touched, and all of them stay changeable in the upstream settings screens.
 *
 * Archive needs an archive folder: without one, upstream asks to set one up on the first swipe, and turns the
 * action off for POP3 accounts.
 */
internal object FirestrikeInboxDefaults {
    const val SENDER_ABOVE_SUBJECT = true

    val swipeActions = SwipeActions(
        leftAction = SwipeAction.Delete,
        rightAction = SwipeAction.Archive,
    )

    /**
     * Returns [current] with the Firestrike default for every setting that was never saved, or `null` if there is
     * nothing to change.
     *
     * @param isSaved Whether the storage holds a value for the given preference key.
     */
    fun inboxSettings(current: DisplayInboxSettings, isSaved: (String) -> Boolean): DisplayInboxSettings? {
        val senderAboveSubject = if (isSaved(DisplayInboxSettingKey.MessageListSenderAboveSubject.value)) {
            current.isMessageListSenderAboveSubject
        } else {
            SENDER_ABOVE_SUBJECT
        }

        return current.copy(isMessageListSenderAboveSubject = senderAboveSubject).takeIf { it != current }
    }

    /**
     * Returns [current] with the Firestrike swipe action for every swipe direction that was never saved, or `null`
     * if there is nothing to change.
     *
     * @param isSaved Whether the storage holds a value for the given preference key.
     */
    fun interactionSettings(current: InteractionSettings, isSaved: (String) -> Boolean): InteractionSettings? {
        val leftAction = if (isSaved(InteractionSettingKey.SwipeActionLeft.value)) {
            current.swipeActions.leftAction
        } else {
            swipeActions.leftAction
        }
        val rightAction = if (isSaved(InteractionSettingKey.SwipeActionRight.value)) {
            current.swipeActions.rightAction
        } else {
            swipeActions.rightAction
        }

        return current.copy(swipeActions = SwipeActions(leftAction = leftAction, rightAction = rightAction))
            .takeIf { it != current }
    }
}

/**
 * Writes [FirestrikeInboxDefaults] for the settings that were never saved. Runs at every app start; once a value
 * is stored, it does nothing for that setting.
 */
internal class FirestrikeInboxDefaultsInitializer(
    private val storageProvider: StorageProvider,
    private val inboxSettingsManager: DisplayInboxSettingsPreferenceManager,
    private val interactionSettingsManager: InteractionSettingsPreferenceManager,
) {
    fun applyToUnsavedSettings() {
        val storage = storageProvider.storage

        FirestrikeInboxDefaults.inboxSettings(inboxSettingsManager.getConfig(), storage::contains)
            ?.let(inboxSettingsManager::save)

        FirestrikeInboxDefaults.interactionSettings(interactionSettingsManager.getConfig(), storage::contains)
            ?.let(interactionSettingsManager::save)
    }
}
