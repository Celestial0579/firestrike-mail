package io.github.celestial0579.firestrikemail.feature.common.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.vectorResource
import io.github.celestial0579.firestrikemail.feature.common.R

/**
 * Icons the Bolt icon set does not have (Material Symbols, Apache License 2.0).
 */
object FirestrikeIcons {
    val Calendar: ImageVector
        @Composable get() = ImageVector.vectorResource(R.drawable.firestrike_common_ic_calendar)

    val ChevronLeft: ImageVector
        @Composable get() = ImageVector.vectorResource(R.drawable.firestrike_common_ic_chevron_left)

    val ChevronRight: ImageVector
        @Composable get() = ImageVector.vectorResource(R.drawable.firestrike_common_ic_chevron_right)

    val Edit: ImageVector
        @Composable get() = ImageVector.vectorResource(R.drawable.firestrike_common_ic_edit)

    val Mail: ImageVector
        @Composable get() = ImageVector.vectorResource(R.drawable.firestrike_common_ic_mail)

    val Phone: ImageVector
        @Composable get() = ImageVector.vectorResource(R.drawable.firestrike_common_ic_phone)

    val Place: ImageVector
        @Composable get() = ImageVector.vectorResource(R.drawable.firestrike_common_ic_place)

    val Search: ImageVector
        @Composable get() = ImageVector.vectorResource(R.drawable.firestrike_common_ic_search)
}
