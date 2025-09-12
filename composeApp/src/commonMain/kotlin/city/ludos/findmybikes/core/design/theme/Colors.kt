/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 12, 2025 by nackko.
 */

package city.ludos.findmybikes.core.design.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Color.Companion.Black
import androidx.compose.ui.graphics.Color.Companion.White
import city.ludos.findmybikes.core.annotation.KoverExclude

@KoverExclude
object Colors {
    // Primary
    val primaryLight = Color(0xFF2196F3)
    val onPrimaryLight = Color(0xFFFFFFFF)
    val primaryContainerLight = Color(0xFFE3F2FD) // navdrawer background
    val onPrimaryContainerLight = Color(0xDE000000)

    val primaryDark = Color(0xFF1976D2)
    val onPrimaryDark = Color(0xFFFFFFFF)
    val primaryContainerDark = primaryDark // fallback when no XML value
    val onPrimaryContainerDark = onPrimaryDark

    // Secondary (accent)
    val secondaryLight = Color(0xFFFF4081)
    val onSecondaryLight = Color(0xFFFFFFFF)
    val secondaryContainerLight = secondaryLight // fallback
    val onSecondaryContainerLight = onSecondaryLight

    val secondaryDark = secondaryLight
    val onSecondaryDark = onSecondaryLight
    val secondaryContainerDark = secondaryDark // fallback
    val onSecondaryContainerDark = onSecondaryDark

    // Tertiary (using spinner yellow)
    val tertiaryLight = Color(0xFFFFEB3B)
    val onTertiaryLight = Color(0xFF000000)
    val tertiaryContainerLight = Color(0xFFFDFDE7) // stationtable_item_background_yellow
    val onTertiaryContainerLight = Color(0xFF000000)

    val tertiaryDark = tertiaryLight // fallback
    val onTertiaryDark = onTertiaryLight
    val tertiaryContainerDark = tertiaryContainerLight
    val onTertiaryContainerDark = onTertiaryContainerLight

    // Error
    val errorLight = Color(0xFFFF5252)
    val onErrorLight = Color(0xFFFFFFFF)
    val errorContainerLight = Color(0xFFFFEBEE) // stationtable_item_background_red
    val onErrorContainerLight = Color(0xFF000000)

    val errorDark = errorLight // fallback
    val onErrorDark = onErrorLight
    val errorContainerDark = errorContainerLight
    val onErrorContainerDark = onErrorContainerLight

    // Background & surface
    val backgroundLight = Color(0xFFFFFFFF)
    val onBackgroundLight = Color(0xDE000000) // body_text_1
    val surfaceLight = Color(0xFFFFFFFF)
    val onSurfaceLight = onBackgroundLight

    val backgroundDark = Color(0xFF212121)
    val onBackgroundDark = Color(0xFFFFFFFF)
    val surfaceDark = backgroundDark // reuse
    val onSurfaceDark = onBackgroundDark

    // Surface variants
    val surfaceVariantLight = Color(0xFFE3F2FD) // navdrawer background as variant
    val onSurfaceVariantLight = onBackgroundLight
    val surfaceVariantDark = Color(0xFFBBDEFB) // navdrawer_icon_tint
    val onSurfaceVariantDark = onBackgroundLight

    // Outlines and dividers
    val outlineLight = Color(0xFFCCCCCC) // light_gray
    val outlineVariantLight = Color(0xFFE0E0E0) // stationtable_item_selected_background_grey
    val outlineDark = outlineLight // fallback
    val outlineVariantDark = outlineVariantLight

    // Scrim
    val scrimLight = Color(0xFF000000)
    val scrimDark = scrimLight

    // Inverse surfaces
    val inverseSurfaceLight = backgroundDark
    val inverseOnSurfaceLight = onBackgroundDark
    val inverseSurfaceDark = backgroundLight
    val inverseOnSurfaceDark = onBackgroundLight

    // Inverse primary (for accents)
    val inversePrimaryLight = primaryDark
    val inversePrimaryDark = primaryLight

    // Extended fallback tokens
    val surfaceDimLight = surfaceVariantLight
    val surfaceBrightLight = surfaceLight
    val surfaceContainerLowestLight = surfaceLight
    val surfaceContainerLowLight = surfaceLight
    val surfaceContainerLight = surfaceLight
    val surfaceContainerHighLight = surfaceLight
    val surfaceContainerHighestLight = surfaceLight

    val surfaceDimDark = surfaceVariantDark
    val surfaceBrightDark = surfaceDark
    val surfaceContainerLowestDark = surfaceDark
    val surfaceContainerLowDark = surfaceDark
    val surfaceContainerDark = surfaceDark
    val surfaceContainerHighDark = surfaceDark
    val surfaceContainerHighestDark = surfaceDark

    // list backgrounds
    val selectedRowBackgroundGreen = Color(0xFF81C784)
    val selectedRowBackgroundYellow = Color(0xFFFFF176)
    val selectedRowBackgroundRed = Color(0xFFE57373)
    val unselectedRowBackgroundYellow = Color(0xFFFFFDE7)
    val unselectedRowBackgroundRed = Color(0xFFFFEBEE)

    // markers
    val markerFillGreen = Color(0xFF81C784)
    val markerFillYellowLight = Color(0xFFFFF176)
    val markerFillYellowDark = Color(0xFFFFCC02)
    val markerFillRed = Color(0xFFE57373)

    val markerStrokeDarkCriticalAvailabilityDark = Color.DarkGray
    val markerStrokeDarkCriticalAvailabilityLight = White
    val markerStrokeLowAvailabilityDark = Black
    val markerStrokeLowAvailabilityLight = Black
    val markerStrokeHighAvailabilityDark = Black
    val markerStrokeHighAvailabilityLight = Black

    // trip origin recap
    val tripOriginRecapAvailabilityHigh = Color(0xFF00C853)
    val tripOriginRecapAvailabilityLow = Color(0xFFFFD600)
    val tripOriginRecapAvailabilityCritical = Color(0xFFD50000)

    // actions
    val negativeAction = Color(0xFFFF5252)
}
