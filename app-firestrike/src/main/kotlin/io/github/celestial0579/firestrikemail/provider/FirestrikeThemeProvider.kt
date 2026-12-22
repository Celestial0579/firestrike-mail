package io.github.celestial0579.firestrikemail.provider

import io.github.celestial0579.firestrikemail.R
import net.thunderbird.core.ui.theme.api.ThemeProvider

internal class FirestrikeThemeProvider : ThemeProvider {
    override val appThemeResourceId = R.style.Theme_Firestrike_DayNight
    override val appLightThemeResourceId = R.style.Theme_Firestrike_Light
    override val appDarkThemeResourceId = R.style.Theme_Firestrike_Dark
    override val dialogThemeResourceId = R.style.Theme_Firestrike_DayNight_Dialog
    override val translucentDialogThemeResourceId = R.style.Theme_Firestrike_DayNight_Dialog_Translucent
}
