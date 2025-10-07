/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on October 06, 2025 by nackko.
 */

package city.ludos.findmybikes.feature.aboutsheet.view

import city.ludos.findmybikes.core.annotation.KoverExclude
import city.ludos.findmybikes.feature.aboutsheet.ui.AboutExpandableItemUiModel

@KoverExclude
internal data class AboutSheetUiState(
    val aboutExpandableItemList: List<AboutExpandableItemUiModel> = emptyList(),
    val licenseDialogState: AboutLicenseDialogState = AboutLicenseDialogState.Hidden,
)
