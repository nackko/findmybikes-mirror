/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 12, 2025 by nackko.
 */

package city.ludos.findmybikes.core.design.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import city.ludos.findmybikes.core.annotation.KoverExclude
import city.ludos.findmybikes.core.design.layout.Shapes
import city.ludos.findmybikes.core.design.theme.Colors.backgroundDark
import city.ludos.findmybikes.core.design.theme.Colors.backgroundLight
import city.ludos.findmybikes.core.design.theme.Colors.errorContainerDark
import city.ludos.findmybikes.core.design.theme.Colors.errorContainerLight
import city.ludos.findmybikes.core.design.theme.Colors.errorDark
import city.ludos.findmybikes.core.design.theme.Colors.errorLight
import city.ludos.findmybikes.core.design.theme.Colors.inverseOnSurfaceDark
import city.ludos.findmybikes.core.design.theme.Colors.inverseOnSurfaceLight
import city.ludos.findmybikes.core.design.theme.Colors.inversePrimaryDark
import city.ludos.findmybikes.core.design.theme.Colors.inversePrimaryLight
import city.ludos.findmybikes.core.design.theme.Colors.inverseSurfaceDark
import city.ludos.findmybikes.core.design.theme.Colors.inverseSurfaceLight
import city.ludos.findmybikes.core.design.theme.Colors.onBackgroundDark
import city.ludos.findmybikes.core.design.theme.Colors.onBackgroundLight
import city.ludos.findmybikes.core.design.theme.Colors.onErrorContainerDark
import city.ludos.findmybikes.core.design.theme.Colors.onErrorContainerLight
import city.ludos.findmybikes.core.design.theme.Colors.onErrorDark
import city.ludos.findmybikes.core.design.theme.Colors.onErrorLight
import city.ludos.findmybikes.core.design.theme.Colors.onPrimaryContainerDark
import city.ludos.findmybikes.core.design.theme.Colors.onPrimaryContainerLight
import city.ludos.findmybikes.core.design.theme.Colors.onPrimaryDark
import city.ludos.findmybikes.core.design.theme.Colors.onPrimaryLight
import city.ludos.findmybikes.core.design.theme.Colors.onSecondaryContainerDark
import city.ludos.findmybikes.core.design.theme.Colors.onSecondaryContainerLight
import city.ludos.findmybikes.core.design.theme.Colors.onSecondaryDark
import city.ludos.findmybikes.core.design.theme.Colors.onSecondaryLight
import city.ludos.findmybikes.core.design.theme.Colors.onSurfaceDark
import city.ludos.findmybikes.core.design.theme.Colors.onSurfaceLight
import city.ludos.findmybikes.core.design.theme.Colors.onSurfaceVariantDark
import city.ludos.findmybikes.core.design.theme.Colors.onSurfaceVariantLight
import city.ludos.findmybikes.core.design.theme.Colors.onTertiaryContainerDark
import city.ludos.findmybikes.core.design.theme.Colors.onTertiaryContainerLight
import city.ludos.findmybikes.core.design.theme.Colors.onTertiaryDark
import city.ludos.findmybikes.core.design.theme.Colors.onTertiaryLight
import city.ludos.findmybikes.core.design.theme.Colors.outlineDark
import city.ludos.findmybikes.core.design.theme.Colors.outlineLight
import city.ludos.findmybikes.core.design.theme.Colors.outlineVariantDark
import city.ludos.findmybikes.core.design.theme.Colors.outlineVariantLight
import city.ludos.findmybikes.core.design.theme.Colors.primaryContainerDark
import city.ludos.findmybikes.core.design.theme.Colors.primaryContainerLight
import city.ludos.findmybikes.core.design.theme.Colors.primaryDark
import city.ludos.findmybikes.core.design.theme.Colors.primaryLight
import city.ludos.findmybikes.core.design.theme.Colors.scrimDark
import city.ludos.findmybikes.core.design.theme.Colors.scrimLight
import city.ludos.findmybikes.core.design.theme.Colors.secondaryContainerDark
import city.ludos.findmybikes.core.design.theme.Colors.secondaryContainerLight
import city.ludos.findmybikes.core.design.theme.Colors.secondaryDark
import city.ludos.findmybikes.core.design.theme.Colors.secondaryLight
import city.ludos.findmybikes.core.design.theme.Colors.surfaceBrightDark
import city.ludos.findmybikes.core.design.theme.Colors.surfaceBrightLight
import city.ludos.findmybikes.core.design.theme.Colors.surfaceContainerDark
import city.ludos.findmybikes.core.design.theme.Colors.surfaceContainerHighDark
import city.ludos.findmybikes.core.design.theme.Colors.surfaceContainerHighLight
import city.ludos.findmybikes.core.design.theme.Colors.surfaceContainerHighestDark
import city.ludos.findmybikes.core.design.theme.Colors.surfaceContainerHighestLight
import city.ludos.findmybikes.core.design.theme.Colors.surfaceContainerLight
import city.ludos.findmybikes.core.design.theme.Colors.surfaceContainerLowDark
import city.ludos.findmybikes.core.design.theme.Colors.surfaceContainerLowLight
import city.ludos.findmybikes.core.design.theme.Colors.surfaceContainerLowestDark
import city.ludos.findmybikes.core.design.theme.Colors.surfaceContainerLowestLight
import city.ludos.findmybikes.core.design.theme.Colors.surfaceDark
import city.ludos.findmybikes.core.design.theme.Colors.surfaceDimDark
import city.ludos.findmybikes.core.design.theme.Colors.surfaceDimLight
import city.ludos.findmybikes.core.design.theme.Colors.surfaceLight
import city.ludos.findmybikes.core.design.theme.Colors.surfaceVariantDark
import city.ludos.findmybikes.core.design.theme.Colors.surfaceVariantLight
import city.ludos.findmybikes.core.design.theme.Colors.tertiaryContainerDark
import city.ludos.findmybikes.core.design.theme.Colors.tertiaryContainerLight
import city.ludos.findmybikes.core.design.theme.Colors.tertiaryDark
import city.ludos.findmybikes.core.design.theme.Colors.tertiaryLight

@KoverExclude
object LightColorScheme {
    val lightScheme =
        lightColorScheme(
            primary = primaryLight,
            onPrimary = onPrimaryLight,
            primaryContainer = primaryContainerLight,
            onPrimaryContainer = onPrimaryContainerLight,
            secondary = secondaryLight,
            onSecondary = onSecondaryLight,
            secondaryContainer = secondaryContainerLight,
            onSecondaryContainer = onSecondaryContainerLight,
            tertiary = tertiaryLight,
            onTertiary = onTertiaryLight,
            tertiaryContainer = tertiaryContainerLight,
            onTertiaryContainer = onTertiaryContainerLight,
            error = errorLight,
            onError = onErrorLight,
            errorContainer = errorContainerLight,
            onErrorContainer = onErrorContainerLight,
            background = backgroundLight,
            onBackground = onBackgroundLight,
            surface = surfaceLight,
            onSurface = onSurfaceLight,
            surfaceVariant = surfaceVariantLight,
            onSurfaceVariant = onSurfaceVariantLight,
            outline = outlineLight,
            outlineVariant = outlineVariantLight,
            scrim = scrimLight,
            inverseSurface = inverseSurfaceLight,
            inverseOnSurface = inverseOnSurfaceLight,
            inversePrimary = inversePrimaryLight,
            surfaceDim = surfaceDimLight,
            surfaceBright = surfaceBrightLight,
            surfaceContainerLowest = surfaceContainerLowestLight,
            surfaceContainerLow = surfaceContainerLowLight,
            surfaceContainer = surfaceContainerLight,
            surfaceContainerHigh = surfaceContainerHighLight,
            surfaceContainerHighest = surfaceContainerHighestLight,
        )
}

@KoverExclude
object DarkColorScheme {
    val darkScheme =
        darkColorScheme(
            primary = primaryDark,
            onPrimary = onPrimaryDark,
            primaryContainer = primaryContainerDark,
            onPrimaryContainer = onPrimaryContainerDark,
            secondary = secondaryDark,
            onSecondary = onSecondaryDark,
            secondaryContainer = secondaryContainerDark,
            onSecondaryContainer = onSecondaryContainerDark,
            tertiary = tertiaryDark,
            onTertiary = onTertiaryDark,
            tertiaryContainer = tertiaryContainerDark,
            onTertiaryContainer = onTertiaryContainerDark,
            error = errorDark,
            onError = onErrorDark,
            errorContainer = errorContainerDark,
            onErrorContainer = onErrorContainerDark,
            background = backgroundDark,
            onBackground = onBackgroundDark,
            surface = surfaceDark,
            onSurface = onSurfaceDark,
            surfaceVariant = surfaceVariantDark,
            onSurfaceVariant = onSurfaceVariantDark,
            outline = outlineDark,
            outlineVariant = outlineVariantDark,
            scrim = scrimDark,
            inverseSurface = inverseSurfaceDark,
            inverseOnSurface = inverseOnSurfaceDark,
            inversePrimary = inversePrimaryDark,
            surfaceDim = surfaceDimDark,
            surfaceBright = surfaceBrightDark,
            surfaceContainerLowest = surfaceContainerLowestDark,
            surfaceContainerLow = surfaceContainerLowDark,
            surfaceContainer = surfaceContainerDark,
            surfaceContainerHigh = surfaceContainerHighDark,
            surfaceContainerHighest = surfaceContainerHighestDark,
        )
}

@KoverExclude
@Composable
fun FindMyBikesTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colors = if (darkTheme) DarkColorScheme.darkScheme else LightColorScheme.lightScheme

    Surface(
        color = colors.background,
        contentColor = colors.onBackground,
        modifier =
            Modifier
                .fillMaxSize(),
    ) {
        MaterialTheme(
            colorScheme = colors,
            shapes = Shapes.Shapes,
            content = content,
        )
    }
}
