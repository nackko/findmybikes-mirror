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

@KoverExclude
object LightColorScheme {
    val lightScheme =
        lightColorScheme(
            primary = Colors.primaryLight,
            onPrimary = Colors.onPrimaryLight,
            primaryContainer = Colors.primaryContainerLight,
            onPrimaryContainer = Colors.onPrimaryContainerLight,
            secondary = Colors.secondaryLight,
            onSecondary = Colors.onSecondaryLight,
            secondaryContainer = Colors.secondaryContainerLight,
            onSecondaryContainer = Colors.onSecondaryContainerLight,
            tertiary = Colors.tertiaryLight,
            onTertiary = Colors.onTertiaryLight,
            tertiaryContainer = Colors.tertiaryContainerLight,
            onTertiaryContainer = Colors.onTertiaryContainerLight,
            error = Colors.errorLight,
            onError = Colors.onErrorLight,
            errorContainer = Colors.errorContainerLight,
            onErrorContainer = Colors.onErrorContainerLight,
            background = Colors.backgroundLight,
            onBackground = Colors.onBackgroundLight,
            surface = Colors.surfaceLight,
            onSurface = Colors.onSurfaceLight,
            surfaceVariant = Colors.surfaceVariantLight,
            onSurfaceVariant = Colors.onSurfaceVariantLight,
            outline = Colors.outlineLight,
            outlineVariant = Colors.outlineVariantLight,
            scrim = Colors.scrimLight,
            inverseSurface = Colors.inverseSurfaceLight,
            inverseOnSurface = Colors.inverseOnSurfaceLight,
            inversePrimary = Colors.inversePrimaryLight,
            surfaceDim = Colors.surfaceDimLight,
            surfaceBright = Colors.surfaceBrightLight,
            surfaceContainerLowest = Colors.surfaceContainerLowestLight,
            surfaceContainerLow = Colors.surfaceContainerLowLight,
            surfaceContainer = Colors.surfaceContainerLight,
            surfaceContainerHigh = Colors.surfaceContainerHighLight,
            surfaceContainerHighest = Colors.surfaceContainerHighestLight,
        )
}

@KoverExclude
object DarkColorScheme {
    val darkScheme =
        darkColorScheme(
            primary = Colors.primaryDark,
            onPrimary = Colors.onPrimaryDark,
            primaryContainer = Colors.primaryContainerDark,
            onPrimaryContainer = Colors.onPrimaryContainerDark,
            secondary = Colors.secondaryDark,
            onSecondary = Colors.onSecondaryDark,
            secondaryContainer = Colors.secondaryContainerDark,
            onSecondaryContainer = Colors.onSecondaryContainerDark,
            tertiary = Colors.tertiaryDark,
            onTertiary = Colors.onTertiaryDark,
            tertiaryContainer = Colors.tertiaryContainerDark,
            onTertiaryContainer = Colors.onTertiaryContainerDark,
            error = Colors.errorDark,
            onError = Colors.onErrorDark,
            errorContainer = Colors.errorContainerDark,
            onErrorContainer = Colors.onErrorContainerDark,
            background = Colors.backgroundDark,
            onBackground = Colors.onBackgroundDark,
            surface = Colors.surfaceDark,
            onSurface = Colors.onSurfaceDark,
            surfaceVariant = Colors.surfaceVariantDark,
            onSurfaceVariant = Colors.onSurfaceVariantDark,
            outline = Colors.outlineDark,
            outlineVariant = Colors.outlineVariantDark,
            scrim = Colors.scrimDark,
            inverseSurface = Colors.inverseSurfaceDark,
            inverseOnSurface = Colors.inverseOnSurfaceDark,
            inversePrimary = Colors.inversePrimaryDark,
            surfaceDim = Colors.surfaceDimDark,
            surfaceBright = Colors.surfaceBrightDark,
            surfaceContainerLowest = Colors.surfaceContainerLowestDark,
            surfaceContainerLow = Colors.surfaceContainerLowDark,
            surfaceContainer = Colors.surfaceContainerDark,
            surfaceContainerHigh = Colors.surfaceContainerHighDark,
            surfaceContainerHighest = Colors.surfaceContainerHighestDark,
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
