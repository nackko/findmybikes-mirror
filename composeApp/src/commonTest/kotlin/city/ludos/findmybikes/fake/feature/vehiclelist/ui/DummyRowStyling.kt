/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 14, 2025 by nackko.
 */

package city.ludos.findmybikes.fake.feature.vehiclelist.ui

import city.ludos.findmybikes.core.design.theme.Alpha.OPAQUE
import city.ludos.findmybikes.core.design.theme.Colors.primaryLight
import city.ludos.findmybikes.core.design.theme.Colors.selectedRowBackgroundRed
import city.ludos.findmybikes.feature.vehiclelist.domain.usecase.AvailabilityCount
import city.ludos.findmybikes.feature.vehiclelist.domain.usecase.InverseOnSurface
import city.ludos.findmybikes.feature.vehiclelist.domain.usecase.IsDarkMode
import city.ludos.findmybikes.feature.vehiclelist.domain.usecase.IsSelected
import city.ludos.findmybikes.feature.vehiclelist.domain.usecase.OnSurface
import city.ludos.findmybikes.feature.vehiclelist.domain.usecase.RowStyling
import city.ludos.findmybikes.feature.vehiclelist.domain.usecase.Surface

val dummyRowStyling =
    RowStyling(
        backgroundColor = selectedRowBackgroundRed,
        textColor = primaryLight,
        durationAlpha = OPAQUE,
        nameAlpha = OPAQUE,
        availabilityAlpha = OPAQUE,
    )

val rowStylingLambda: (
    AvailabilityCount,
    IsSelected,
    IsDarkMode,
    Surface,
    OnSurface,
    InverseOnSurface,
) -> RowStyling = { _, _, _, _, _, _ -> dummyRowStyling }
