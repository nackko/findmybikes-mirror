/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on September 06, 2025 by nackko.
 */

package city.ludos.findmybikes.feature.destinationsheet.ui

import city.ludos.findmybikes.core.annotation.KoverExclude
import city.ludos.findmybikes.core.design.theme.Alpha.OPAQUE

@KoverExclude
internal data class FavoriteUiModel(
    val id: String,
    val name: String,
    val nameAlpha: Float = OPAQUE,
    val isEditButtonVisible: Boolean = false,
    val isEditButtonEnable: Boolean = true,
    val isDeleteButtonVisible: Boolean = false,
    val isDeleteCountdownVisible: Boolean = false,
    val deleteCountdownProgressPercents: Float = 0f,
    val isDeleteButtonEnable: Boolean = true,
    val isConfirmButtonVisible: Boolean = false,
    val isDiscardButtonVisible: Boolean = false,
    val isDragHandleVisible: Boolean = false,
)
