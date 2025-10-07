/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on October 07, 2025 by nackko.
 */

package city.ludos.findmybikes.feature.aboutsheet.ui.component

import androidx.compose.foundation.layout.Row
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import city.ludos.findmybikes.core.annotation.KoverExclude
import city.ludos.findmybikes.feature.aboutsheet.ui.LicenseName
import city.ludos.findmybikes.feature.aboutsheet.ui.LicenseText
import kotlin.collections.component1
import kotlin.collections.component2

@KoverExclude
@Composable
internal fun AboutDependencyLeafItemLicenseChipRow(
    modifier: Modifier = Modifier,
    licenseMap: Map<LicenseName, LicenseText>,
    onChipClick: (LicenseName, LicenseText) -> Unit,
) {
    Row(
        modifier = modifier,
    ) {
        licenseMap.forEach { (licenseName, licenseContent) ->
            AboutDependencyLeafItemLicenseChip(
                licenseName = licenseName,
                onClick = {
                    onChipClick(
                        licenseName,
                        licenseContent,
                    )
                },
            )
        }
    }
}
