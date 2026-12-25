package io.github.celestial0579.firestrikemail.shell

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import io.github.celestial0579.firestrikemail.R
import io.github.celestial0579.firestrikemail.feature.common.ui.FirestrikeIcons
import net.thunderbird.components.ui.bolt.atom.DividerHorizontal
import net.thunderbird.components.ui.bolt.atom.Surface
import net.thunderbird.components.ui.bolt.atom.icon.Icon
import net.thunderbird.components.ui.bolt.atom.icon.Icons
import net.thunderbird.components.ui.bolt.atom.text.TextLabelMedium
import net.thunderbird.components.ui.bolt.theme.BoltTheme

/**
 * The three main areas of the app.
 */
enum class FirestrikeTab {
    Mail,
    Calendar,
    Contacts,
}

/**
 * Bottom bar Mail / Calendar / Contacts. Square like the rest of the brand: the selected tab has a square marker
 * behind its icon and a line in the accent color at the top.
 *
 * @param windowInsets Insets to keep free below the bar, for example the navigation bar.
 */
@Composable
internal fun FirestrikeBottomBar(
    selected: FirestrikeTab,
    onSelect: (FirestrikeTab) -> Unit,
    modifier: Modifier = Modifier,
    windowInsets: WindowInsets = WindowInsets(0, 0, 0, 0),
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = BoltTheme.colors.surfaceContainer,
    ) {
        Box(
            modifier = Modifier
                .windowInsetsPadding(windowInsets)
                .height(dimensionResource(R.dimen.firestrike_shell_bottom_bar_height)),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .selectableGroup(),
            ) {
                FirestrikeTab.entries.forEach { tab ->
                    BottomBarItem(
                        icon = tab.icon(),
                        label = tab.label(),
                        isSelected = tab == selected,
                        onClick = { onSelect(tab) },
                        modifier = Modifier.weight(1f),
                    )
                }
            }
            DividerHorizontal(modifier = Modifier.align(Alignment.TopCenter))
        }
    }
}

@Composable
private fun BottomBarItem(
    icon: ImageVector,
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val accent = if (isSelected) BoltTheme.colors.secondary else Color.Transparent

    Column(
        modifier = modifier
            .fillMaxHeight()
            .selectable(selected = isSelected, role = Role.Tab, onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(3.dp)
                .background(accent),
        )
        Column(
            modifier = Modifier.weight(1f),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Box(
                modifier = Modifier
                    .width(48.dp)
                    .height(28.dp)
                    .background(if (isSelected) BoltTheme.colors.secondaryContainer else Color.Transparent),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = icon,
                    tint = if (isSelected) BoltTheme.colors.onSurface else BoltTheme.colors.onSurfaceVariant,
                )
            }
            TextLabelMedium(
                text = label,
                color = if (isSelected) BoltTheme.colors.onSurface else BoltTheme.colors.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(top = BoltTheme.spacings.half),
            )
        }
    }
}

@Composable
private fun FirestrikeTab.icon(): ImageVector = when (this) {
    FirestrikeTab.Mail -> FirestrikeIcons.Mail
    FirestrikeTab.Calendar -> FirestrikeIcons.Calendar
    FirestrikeTab.Contacts -> Icons.Outlined.Person
}

@Composable
private fun FirestrikeTab.label(): String = when (this) {
    FirestrikeTab.Mail -> stringResource(R.string.firestrike_shell_tab_mail)
    FirestrikeTab.Calendar -> stringResource(R.string.firestrike_shell_tab_calendar)
    FirestrikeTab.Contacts -> stringResource(R.string.firestrike_shell_tab_contacts)
}
