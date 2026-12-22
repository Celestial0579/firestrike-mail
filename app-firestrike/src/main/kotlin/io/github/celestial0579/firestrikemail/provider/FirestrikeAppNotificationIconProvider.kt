package io.github.celestial0579.firestrikemail.provider

import app.k9mail.core.android.common.provider.NotificationIconResourceProvider
import io.github.celestial0579.firestrikemail.R

/**
 * Status bar icon for push notifications: the single-color brand symbol (white, as Android expects).
 */
class FirestrikeAppNotificationIconProvider : NotificationIconResourceProvider {
    override val pushNotificationIcon: Int
        get() = R.drawable.fs_symbol_einfarbig
}
