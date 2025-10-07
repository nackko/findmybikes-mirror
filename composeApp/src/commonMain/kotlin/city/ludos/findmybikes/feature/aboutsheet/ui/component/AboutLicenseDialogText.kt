/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on October 07, 2025 by nackko.
 */

package city.ludos.findmybikes.feature.aboutsheet.ui.component

import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import city.ludos.findmybikes.core.annotation.KoverExclude

@KoverExclude
@Composable
internal fun AboutLicenseDialogText(
    modifier: Modifier = Modifier,
    text: String,
) {
    Text(
        modifier =
            modifier
                .verticalScroll(rememberScrollState()),
        text = text,
        color = MaterialTheme.colorScheme.onSecondaryContainer,
    )
}
