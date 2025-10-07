/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on October 07, 2025 by nackko.
 */

package city.ludos.findmybikes.feature.aboutsheet.ui.component

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import city.ludos.findmybikes.core.annotation.KoverExclude
import findmybikes.composeapp.generated.resources.Res
import findmybikes.composeapp.generated.resources.ok
import org.jetbrains.compose.resources.stringResource

@KoverExclude
@Composable
internal fun AboutLicenseDialog(
    modifier: Modifier = Modifier,
    title: String,
    text: String,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        modifier = modifier,
        containerColor = MaterialTheme.colorScheme.secondaryContainer,
        onDismissRequest = onDismiss,
        title = {
            AboutLicenseDialogTitle(
                title = title,
            )
        },
        text = {
            AboutLicenseDialogText(
                text = text,
            )
        },
        confirmButton = {
            AboutLicenseDialogConfirmButton(
                text = stringResource(resource = Res.string.ok),
                onClick = onDismiss,
            )
        },
    )
}
