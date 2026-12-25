package io.github.celestial0579.firestrikemail.feature.contacts.ui

import android.content.Intent
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import io.github.celestial0579.firestrikemail.feature.common.ui.FirestrikeIcons
import io.github.celestial0579.firestrikemail.feature.common.ui.StatusMessage
import io.github.celestial0579.firestrikemail.feature.common.ui.startActivityOrShowMessage
import io.github.celestial0579.firestrikemail.feature.contacts.R
import io.github.celestial0579.firestrikemail.feature.contacts.data.ContactDetail
import io.github.celestial0579.firestrikemail.feature.contacts.data.ContactValue
import net.thunderbird.components.ui.bolt.atom.CircularProgressIndicator
import net.thunderbird.components.ui.bolt.atom.DividerHorizontal
import net.thunderbird.components.ui.bolt.atom.icon.Icon
import net.thunderbird.components.ui.bolt.atom.text.TextBodyLarge
import net.thunderbird.components.ui.bolt.atom.text.TextBodyMedium
import net.thunderbird.components.ui.bolt.atom.text.TextBodySmall
import net.thunderbird.components.ui.bolt.atom.text.TextTitleLarge
import net.thunderbird.components.ui.bolt.theme.BoltTheme

@Composable
internal fun ContactDetailView(
    isLoading: Boolean,
    detail: ContactDetail?,
    modifier: Modifier = Modifier,
) {
    when {
        detail != null -> ContactDetailContent(detail = detail, modifier = modifier)

        isLoading -> Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }

        else -> StatusMessage(
            title = stringResource(R.string.firestrike_contacts_gone_title),
            text = stringResource(R.string.firestrike_contacts_gone_text),
            modifier = modifier,
        )
    }
}

@Composable
private fun ContactDetailContent(
    detail: ContactDetail,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(BoltTheme.spacings.double),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(BoltTheme.spacings.default),
        ) {
            NameBadge(name = detail.displayName, size = 72.dp)
            TextTitleLarge(text = detail.displayName, textAlign = TextAlign.Center)
            detail.organization?.let { organization ->
                TextBodyMedium(
                    text = organization,
                    textAlign = TextAlign.Center,
                    color = BoltTheme.colors.onSurfaceVariant,
                )
            }
        }

        val hasValues = detail.phones.isNotEmpty() || detail.emails.isNotEmpty() || detail.addresses.isNotEmpty()
        if (!hasValues) {
            TextBodyMedium(
                text = stringResource(R.string.firestrike_contacts_no_details),
                color = BoltTheme.colors.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(BoltTheme.spacings.double),
            )
        }

        ValueSection(
            values = detail.phones,
            icon = FirestrikeIcons.Phone,
            actionLabel = stringResource(R.string.firestrike_contacts_call),
            intentFor = ContactIntents::dial,
            onOpen = context::startActivityOrShowMessage,
        )
        ValueSection(
            values = detail.emails,
            icon = FirestrikeIcons.Mail,
            actionLabel = stringResource(R.string.firestrike_contacts_write_email),
            intentFor = ContactIntents::email,
            onOpen = context::startActivityOrShowMessage,
        )
        ValueSection(
            values = detail.addresses,
            icon = FirestrikeIcons.Place,
            actionLabel = stringResource(R.string.firestrike_contacts_show_map),
            intentFor = ContactIntents::map,
            onOpen = context::startActivityOrShowMessage,
        )
    }
}

@Composable
private fun ValueSection(
    values: List<ContactValue>,
    icon: ImageVector,
    actionLabel: String,
    intentFor: (String) -> Intent,
    onOpen: (Intent) -> Unit,
) {
    if (values.isEmpty()) return

    DividerHorizontal(modifier = Modifier.fillMaxWidth())
    values.forEach { value ->
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClickLabel = actionLabel) { onOpen(intentFor(value.value)) }
                .padding(horizontal = BoltTheme.spacings.double, vertical = BoltTheme.spacings.oneHalf),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(BoltTheme.spacings.double),
        ) {
            Icon(imageVector = icon, tint = BoltTheme.colors.primary)
            Column(modifier = Modifier.weight(1f)) {
                TextBodyLarge(text = value.value)
                value.label?.let { label ->
                    TextBodySmall(text = label, color = BoltTheme.colors.onSurfaceVariant)
                }
            }
        }
    }
}
