/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on October 04, 2025 by nackko.
 */

package city.ludos.findmybikes.feature.aboutsheet.ui.component

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import city.ludos.findmybikes.core.annotation.KoverExclude
import city.ludos.findmybikes.feature.aboutsheet.ui.AboutExpandableItemUiModel
import city.ludos.findmybikes.feature.aboutsheet.ui.LicenseName
import city.ludos.findmybikes.feature.aboutsheet.ui.LicenseText

@KoverExclude
@Composable
internal fun AboutSheetContent(
    modifier: Modifier = Modifier,
    dependencyList: List<AboutExpandableItemUiModel>,
    onLicenseClick: (LicenseName, LicenseText) -> Unit,
) {
    AboutSheetAppDetails(
        modifier =
            modifier
                .fillMaxWidth(),
    )
    AboutSheetExpandableList(
        modifier = Modifier.fillMaxSize(),
        dependencyList = dependencyList,
        onLicenseClick = onLicenseClick,
    )
}
