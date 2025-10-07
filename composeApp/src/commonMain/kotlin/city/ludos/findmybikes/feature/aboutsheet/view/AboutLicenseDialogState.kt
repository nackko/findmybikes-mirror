/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on October 06, 2025 by nackko.
 */

package city.ludos.findmybikes.feature.aboutsheet.view

import city.ludos.findmybikes.core.annotation.KoverExclude

@KoverExclude
sealed interface AboutLicenseDialogState {
    @KoverExclude
    data object Hidden : AboutLicenseDialogState

    @KoverExclude
    data class Visible(
        val title: String,
        val text: String,
    ) : AboutLicenseDialogState
}
