package io.github.celestial0579.firestrikemail.feature.contacts.ui

import android.Manifest
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import io.github.celestial0579.firestrikemail.feature.common.permission.PermissionGate
import io.github.celestial0579.firestrikemail.feature.common.ui.FirestrikeIconButton
import io.github.celestial0579.firestrikemail.feature.common.ui.FirestrikeIcons
import io.github.celestial0579.firestrikemail.feature.common.ui.FirestrikeOutlinedButton
import io.github.celestial0579.firestrikemail.feature.common.ui.StatusMessage
import io.github.celestial0579.firestrikemail.feature.common.ui.startActivityOrShowMessage
import io.github.celestial0579.firestrikemail.feature.contacts.R
import io.github.celestial0579.firestrikemail.feature.contacts.ui.ContactsTabContract.Event
import io.github.celestial0579.firestrikemail.feature.contacts.ui.ContactsTabContract.State
import net.thunderbird.components.ui.bolt.atom.CircularProgressIndicator
import net.thunderbird.components.ui.bolt.atom.icon.Icon
import net.thunderbird.components.ui.bolt.atom.icon.Icons
import net.thunderbird.components.ui.bolt.atom.textfield.TextFieldOutlined
import net.thunderbird.components.ui.bolt.organism.TopAppBar
import net.thunderbird.components.ui.bolt.template.Scaffold
import net.thunderbird.components.ui.bolt.theme.BoltTheme
import net.thunderbird.core.ui.contract.mvi.observeWithoutEffect
import org.koin.compose.viewmodel.koinViewModel

/**
 * The contacts tab: list with search and a detail view of the contacts on the device.
 *
 * @param onSetupSyncClick Opens the setup of calendar and contact sync (DAVx5 hand-off).
 */
@Composable
fun ContactsScreen(
    onSetupSyncClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val viewModel: ContactsTabContract.ViewModel = koinViewModel<ContactsViewModel>()
    val (state, dispatch) = viewModel.observeWithoutEffect()
    val context = LocalContext.current
    val current = state.value
    val isDetailOpen = current.selectedContactId != null

    BackHandler(enabled = isDetailOpen) {
        dispatch(Event.CloseDetail)
    }

    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = if (isDetailOpen) {
                    current.detail?.displayName.orEmpty()
                } else {
                    stringResource(R.string.firestrike_contacts_title)
                },
                navigationIcon = {
                    if (isDetailOpen) {
                        FirestrikeIconButton(
                            imageVector = Icons.Outlined.ArrowBack,
                            contentDescription = stringResource(R.string.firestrike_contacts_back),
                            onClick = { dispatch(Event.CloseDetail) },
                        )
                    }
                },
                actions = {
                    val detail = current.detail
                    if (isDetailOpen && detail != null) {
                        FirestrikeIconButton(
                            imageVector = FirestrikeIcons.Edit,
                            contentDescription = stringResource(R.string.firestrike_contacts_edit),
                            onClick = { context.startActivityOrShowMessage(ContactIntents.edit(detail)) },
                        )
                    } else if (!isDetailOpen) {
                        FirestrikeIconButton(
                            imageVector = Icons.Outlined.Add,
                            contentDescription = stringResource(R.string.firestrike_contacts_new),
                            onClick = { context.startActivityOrShowMessage(ContactIntents.insert()) },
                        )
                    }
                },
            )
        },
    ) { contentPadding ->
        PermissionGate(
            permission = Manifest.permission.READ_CONTACTS,
            deniedTitle = stringResource(R.string.firestrike_contacts_permission_title),
            deniedText = stringResource(R.string.firestrike_contacts_permission_text),
            modifier = Modifier.padding(contentPadding),
        ) {
            LaunchedEffect(Unit) {
                dispatch(Event.Load)
            }

            val contentModifier = Modifier.padding(contentPadding)
            when {
                isDetailOpen -> ContactDetailView(
                    isLoading = current.isDetailLoading,
                    detail = current.detail,
                    modifier = contentModifier,
                )

                else -> ContactListContent(
                    state = current,
                    onEvent = dispatch,
                    onSetupSyncClick = onSetupSyncClick,
                    modifier = contentModifier,
                )
            }
        }
    }
}

@Composable
private fun ContactListContent(
    state: State,
    onEvent: (Event) -> Unit,
    onSetupSyncClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    if (state.isLoading) {
        Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        return
    }

    if (!state.hasContacts) {
        StatusMessage(
            title = stringResource(R.string.firestrike_contacts_empty_title),
            text = stringResource(R.string.firestrike_contacts_empty_text),
            modifier = modifier,
        ) {
            FirestrikeOutlinedButton(
                text = stringResource(R.string.firestrike_contacts_setup_sync),
                onClick = onSetupSyncClick,
                modifier = Modifier.fillMaxWidth(),
            )
        }
        return
    }

    Column(modifier = modifier.fillMaxSize()) {
        TextFieldOutlined(
            value = state.query,
            onValueChange = { onEvent(Event.QueryChanged(it)) },
            label = stringResource(R.string.firestrike_contacts_search),
            trailingIcon = {
                Icon(imageVector = FirestrikeIcons.Search)
            },
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = BoltTheme.spacings.double, vertical = BoltTheme.spacings.default),
        )

        if (state.sections.isEmpty()) {
            StatusMessage(
                title = stringResource(R.string.firestrike_contacts_no_match_title),
                text = stringResource(R.string.firestrike_contacts_no_match_text, state.query.trim()),
            )
        } else {
            ContactList(
                sections = state.sections,
                onContactClick = { onEvent(Event.ContactClicked(it)) },
            )
        }
    }
}
