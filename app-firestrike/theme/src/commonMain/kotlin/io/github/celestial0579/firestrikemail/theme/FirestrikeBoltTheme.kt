package io.github.celestial0579.firestrikemail.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.Dp
import io.github.celestial0579.firestrikemail.theme.resources.Res
import io.github.celestial0579.firestrikemail.theme.resources.firestrike_symbol
import net.thunderbird.components.ui.bolt.theme.BoltTheme
import net.thunderbird.components.ui.bolt.theme.ThemeColorSchemeVariants
import net.thunderbird.components.ui.bolt.theme.ThemeConfig
import net.thunderbird.components.ui.bolt.theme.ThemeImageVariants
import net.thunderbird.components.ui.bolt.theme.ThemeImages
import net.thunderbird.components.ui.bolt.theme.ThemeShapes
import net.thunderbird.components.ui.bolt.theme.default.defaultThemeElevations
import net.thunderbird.components.ui.bolt.theme.default.defaultThemeSizes
import net.thunderbird.components.ui.bolt.theme.default.defaultThemeSpacings
import net.thunderbird.components.ui.bolt.theme.default.defaultTypography

/**
 * Firestrike theme for the shared Compose screens (onboarding, account setup, settings).
 *
 * The colors are passed in by the app module, which builds them from the brand resources
 * (`res/values/firestrike.xml`, copied unchanged from the branding repository). This module only adds
 * the brand symbol and the brand corner radius, so no color value is written down twice.
 *
 * @param colors The light and dark color schemes built from the brand roles.
 * @param cornerRadius The brand corner radius (`fs_radius`, 0dp: edges stay edges).
 */
@Composable
fun FirestrikeBoltTheme(
    colors: ThemeColorSchemeVariants,
    cornerRadius: Dp,
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val images = ThemeImages(
        logo = Res.drawable.firestrike_symbol,
    )

    val corner = RoundedCornerShape(cornerRadius)
    val shapes = ThemeShapes(
        extraSmall = corner,
        small = corner,
        medium = corner,
        large = corner,
        extraLarge = corner,
    )

    val themeConfig = ThemeConfig(
        colors = colors,
        elevations = defaultThemeElevations,
        images = ThemeImageVariants(
            light = images,
            dark = images,
        ),
        sizes = defaultThemeSizes,
        spacings = defaultThemeSpacings,
        shapes = shapes,
        typography = defaultTypography,
    )

    BoltTheme(
        themeConfig = themeConfig,
        darkTheme = darkTheme,
        content = content,
    )
}
