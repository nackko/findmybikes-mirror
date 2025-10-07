/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on October 07, 2025 by nackko.
 */

package city.ludos.findmybikes.feature.aboutsheet.ui.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import city.ludos.findmybikes.core.annotation.KoverExclude
import city.ludos.findmybikes.feature.aboutsheet.ui.LicenseName
import city.ludos.findmybikes.feature.aboutsheet.ui.LicenseText

@KoverExclude
@Composable
internal fun AboutDependencyLeafItemContent(
    modifier: Modifier = Modifier,
    artifactName: String,
    artifactVersion: String,
    websiteUrl: String,
    copyright: String,
    licenseMap: Map<LicenseName, LicenseText>,
    onLicenseClick: (LicenseName, LicenseText) -> Unit,
) {
    Column(
        modifier = modifier,
    ) {
        Row(
            modifier =
                Modifier
                    .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            AboutDependencyLeafItemName(
                modifier =
                    Modifier
                        .weight(1f, fill = false),
                name = artifactName,
            )

            AboutDependencyLeafItemVersion(
                modifier =
                    Modifier
                        .wrapContentWidth(Alignment.End),
                version = artifactVersion,
            )
        }

        AboutDependencyLeafItemWebsiteUrl(
            url = websiteUrl,
        )

        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier =
                Modifier
                    .fillMaxWidth(),
        ) {
            AboutDependencyLeafItemLicenseChipRow(
                licenseMap = licenseMap,
                onChipClick = onLicenseClick,
            )

            Spacer(
                modifier =
                    Modifier
                        .weight(1f),
            )
            AboutDependencyLeafItemCopyright(
                copyright = copyright,
            )
        }
    }
}
