package io.github.celestial0579.firestrikemail.feature.contacts.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.github.celestial0579.firestrikemail.feature.contacts.data.ContactSummary
import io.github.celestial0579.firestrikemail.feature.contacts.domain.ContactGrouping
import io.github.celestial0579.firestrikemail.feature.contacts.domain.ContactSection
import net.thunderbird.components.ui.bolt.atom.text.TextBodyLarge
import net.thunderbird.components.ui.bolt.atom.text.TextLabelLarge
import net.thunderbird.components.ui.bolt.atom.text.TextTitleSmall
import net.thunderbird.components.ui.bolt.theme.BoltTheme

@Composable
internal fun ContactList(
    sections: List<ContactSection>,
    onContactClick: (ContactSummary) -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyColumn(modifier = modifier.fillMaxSize()) {
        sections.forEach { section ->
            item(key = "section-${section.key}") {
                TextTitleSmall(
                    text = section.key,
                    color = BoltTheme.colors.secondary,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(
                            start = BoltTheme.spacings.double,
                            end = BoltTheme.spacings.double,
                            top = BoltTheme.spacings.oneHalf,
                            bottom = BoltTheme.spacings.half,
                        ),
                )
            }
            items(items = section.contacts, key = { contact -> "contact-${contact.id}" }) { contact ->
                ContactRow(contact = contact, onClick = { onContactClick(contact) })
            }
        }
    }
}

@Composable
private fun ContactRow(
    contact: ContactSummary,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = BoltTheme.spacings.double, vertical = BoltTheme.spacings.default),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        NameBadge(name = contact.displayName, size = 40.dp)
        Spacer(modifier = Modifier.width(BoltTheme.spacings.double))
        TextBodyLarge(
            text = contact.displayName,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
        )
    }
}

/**
 * Square badge with the initials of a name (the app shows no contact photos).
 */
@Composable
internal fun NameBadge(
    name: String,
    size: Dp,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .size(size)
            .background(BoltTheme.colors.primaryContainer),
        contentAlignment = Alignment.Center,
    ) {
        TextLabelLarge(
            text = ContactGrouping.initials(name),
            color = BoltTheme.colors.onPrimaryContainer,
        )
    }
}
