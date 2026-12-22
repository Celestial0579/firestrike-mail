package io.github.celestial0579.firestrikemail.provider

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.colorResource
import io.github.celestial0579.firestrikemail.R
import net.thunderbird.components.ui.bolt.theme.ThemeColorScheme
import net.thunderbird.components.ui.bolt.theme.ThemeColorSchemeVariants

/**
 * Brand roles of one theme, named as in the branding repository (`res/values/firestrike.xml`).
 */
internal data class BrandRoles(
    val grund: Color,
    val flaeche: Color,
    val flaecheTief: Color,
    val linie: Color,
    val text: Color,
    val textLeise: Color,
    val stahl: Color,
    val stahlTief: Color,
    val funke: Color,
    val glut: Color,
)

@Composable
internal fun lightBrandRoles() = BrandRoles(
    grund = colorResource(R.color.fs_hell_grund),
    flaeche = colorResource(R.color.fs_hell_flaeche),
    flaecheTief = colorResource(R.color.fs_hell_flaeche_tief),
    linie = colorResource(R.color.fs_hell_linie),
    text = colorResource(R.color.fs_hell_text),
    textLeise = colorResource(R.color.fs_hell_text_leise),
    stahl = colorResource(R.color.fs_hell_stahl),
    stahlTief = colorResource(R.color.fs_hell_stahl_tief),
    funke = colorResource(R.color.fs_hell_funke),
    glut = colorResource(R.color.fs_hell_glut),
)

@Composable
internal fun darkBrandRoles() = BrandRoles(
    grund = colorResource(R.color.fs_dunkel_grund),
    flaeche = colorResource(R.color.fs_dunkel_flaeche),
    flaecheTief = colorResource(R.color.fs_dunkel_flaeche_tief),
    linie = colorResource(R.color.fs_dunkel_linie),
    text = colorResource(R.color.fs_dunkel_text),
    textLeise = colorResource(R.color.fs_dunkel_text_leise),
    stahl = colorResource(R.color.fs_dunkel_stahl),
    stahlTief = colorResource(R.color.fs_dunkel_stahl_tief),
    funke = colorResource(R.color.fs_dunkel_funke),
    glut = colorResource(R.color.fs_dunkel_glut),
)

/**
 * Light and dark Compose color schemes built from the brand roles.
 */
@Composable
internal fun firestrikeColorSchemes(): ThemeColorSchemeVariants {
    val light = lightBrandRoles()
    val dark = darkBrandRoles()
    return ThemeColorSchemeVariants(
        // Inverse surfaces (snackbars) take the accent of the other theme, so it stays readable.
        light = light.toColorScheme(inversePrimary = dark.funke),
        dark = dark.toColorScheme(inversePrimary = light.glut),
    )
}

/**
 * Maps brand roles to Material roles, the same way in both themes and in the XML theme
 * (`res/values/themes.xml`):
 *
 * - Buttons and primary actions: Stahl with text in Flaeche.
 * - The one warm accent (Glut) for secondary and tertiary accents.
 * - The brand has no signal red, so errors and warnings use Glut; info and success use Stahl.
 * - Surfaces: Grund at the bottom, Flaeche for cards and fields, Flaeche tief for raised or set-off areas.
 * - Outlines that bound a control use Text leise, because Linie must never be the only border of a control.
 */
internal fun BrandRoles.toColorScheme(inversePrimary: Color) = ThemeColorScheme(
    primary = stahl,
    onPrimary = flaeche,
    primaryContainer = flaecheTief,
    onPrimaryContainer = stahlTief,

    secondary = glut,
    onSecondary = flaeche,
    secondaryContainer = flaecheTief,
    onSecondaryContainer = text,

    tertiary = glut,
    onTertiary = flaeche,
    tertiaryContainer = flaecheTief,
    onTertiaryContainer = text,

    error = glut,
    onError = flaeche,
    errorContainer = flaecheTief,
    onErrorContainer = glut,

    surfaceDim = flaecheTief,
    surface = grund,
    surfaceBright = flaeche,
    onSurface = text,
    onSurfaceVariant = textLeise,

    surfaceContainerLowest = flaeche,
    surfaceContainerLow = flaeche,
    surfaceContainer = flaeche,
    surfaceContainerHigh = flaecheTief,
    surfaceContainerHighest = flaecheTief,

    inverseSurface = stahlTief,
    inverseOnSurface = flaeche,
    inversePrimary = inversePrimary,

    outline = textLeise,
    outlineVariant = linie,

    scrim = Color.Black,

    info = stahl,
    onInfo = flaeche,
    infoContainer = flaecheTief,
    onInfoContainer = stahlTief,

    success = stahl,
    onSuccess = flaeche,
    successContainer = flaecheTief,
    onSuccessContainer = stahlTief,

    warning = glut,
    onWarning = flaeche,
    warningContainer = flaecheTief,
    onWarningContainer = glut,
)
