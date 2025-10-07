/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on October 07, 2025 by nackko.
 */

package city.ludos.findmybikes.feature.aboutsheet.ui.component

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import city.ludos.findmybikes.core.annotation.KoverExclude

@KoverExclude
@Composable
internal fun AboutLicenseDialogTitle(
    modifier: Modifier = Modifier,
    title: String,
) {
    Text(
        modifier = modifier,
        text = title,
        color = MaterialTheme.colorScheme.onSecondaryContainer,
    )
}
