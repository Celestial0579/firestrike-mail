package io.github.celestial0579.firestrikemail.widget

import app.k9mail.feature.widget.unread.UnreadWidgetConfig
import io.github.celestial0579.firestrikemail.widget.provider.UnreadWidgetProvider

class FirestrikeUnreadWidgetConfig : UnreadWidgetConfig {
    override val providerClass = UnreadWidgetProvider::class.java
}
