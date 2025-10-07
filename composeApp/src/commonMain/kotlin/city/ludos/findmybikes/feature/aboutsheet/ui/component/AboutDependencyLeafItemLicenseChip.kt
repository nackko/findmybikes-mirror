/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on October 07, 2025 by nackko.
 */

package city.ludos.findmybikes.feature.aboutsheet.ui.component

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.SuggestionChipDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import city.ludos.findmybikes.core.annotation.KoverExclude

@KoverExclude
@Composable
internal fun AboutDependencyLeafItemLicenseChip(
    modifier: Modifier = Modifier,
    licenseName: String,
    onClick: () -> Unit,
) {
    SuggestionChip(
        modifier = modifier,
        onClick = onClick,
        colors =
            SuggestionChipDefaults.suggestionChipColors(
                containerColor = MaterialTheme.colorScheme.secondaryContainer,
            ),
        label = {
            AboutDependencyLeafItemLicenseChipLabel(
                label = licenseName,
            )
        },
    )
}
