package io.github.celestial0579.firestrikemail.widget

import app.k9mail.feature.widget.message.list.MessageListWidgetConfig
import io.github.celestial0579.firestrikemail.widget.provider.MessageListWidgetProvider

class FirestrikeMessageListWidgetConfig : MessageListWidgetConfig {
    override val providerClass = MessageListWidgetProvider::class.java
}
