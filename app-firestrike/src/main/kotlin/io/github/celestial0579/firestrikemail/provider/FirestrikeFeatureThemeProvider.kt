package io.github.celestial0579.firestrikemail.provider

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.dimensionResource
import io.github.celestial0579.firestrikemail.R
import io.github.celestial0579.firestrikemail.theme.FirestrikeBoltTheme
import net.thunderbird.core.ui.theme.api.FeatureThemeProvider

internal class FirestrikeFeatureThemeProvider : FeatureThemeProvider {
    @Composable
    override fun WithTheme(content: @Composable () -> Unit) {
        WithTheme(darkTheme = isSystemInDarkTheme(), content = content)
    }

    @Composable
    override fun WithTheme(darkTheme: Boolean, content: @Composable () -> Unit) {
        FirestrikeBoltTheme(
            colors = firestrikeColorSchemes(),
            cornerRadius = dimensionResource(R.dimen.fs_radius),
            darkTheme = darkTheme,
        ) {
            content()
        }
    }
}
