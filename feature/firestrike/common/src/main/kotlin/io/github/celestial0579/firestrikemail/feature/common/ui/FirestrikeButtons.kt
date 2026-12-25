package io.github.celestial0579.firestrikemail.feature.common.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import net.thunderbird.components.ui.bolt.atom.button.ButtonDefaults
import net.thunderbird.components.ui.bolt.atom.button.ButtonFilled
import net.thunderbird.components.ui.bolt.atom.button.ButtonOutlined
import net.thunderbird.components.ui.bolt.atom.icon.Icon
import net.thunderbird.components.ui.bolt.theme.BoltTheme

/**
 * Filled button with the Firestrike corner radius (square edges). Bolt buttons default to the fully rounded
 * Material shape, so every Firestrike button passes the theme shape explicitly.
 */
@Composable
fun FirestrikeFilledButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    ButtonFilled(
        text = text,
        onClick = onClick,
        modifier = modifier,
        enabled = enabled,
        shape = ButtonDefaults.filledShape(shape = BoltTheme.shapes.extraSmall),
    )
}

/**
 * Outlined button with the Firestrike corner radius (square edges).
 */
@Composable
fun FirestrikeOutlinedButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    ButtonOutlined(
        text = text,
        onClick = onClick,
        modifier = modifier,
        enabled = enabled,
        shape = ButtonDefaults.outlinedShape(enabled = enabled, shape = BoltTheme.shapes.extraSmall),
    )
}

/**
 * Icon button with a square touch area and a square press highlight (the Material icon button is round).
 */
@Composable
fun FirestrikeIconButton(
    imageVector: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    tint: Color? = null,
) {
    Box(
        modifier = modifier
            .size(48.dp)
            .clickable(
                role = Role.Button,
                onClickLabel = contentDescription,
                onClick = onClick,
            ),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = imageVector,
            contentDescription = contentDescription,
            tint = tint,
        )
    }
}
