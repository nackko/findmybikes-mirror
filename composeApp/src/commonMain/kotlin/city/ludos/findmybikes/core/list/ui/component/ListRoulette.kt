/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on August 03, 2025 by nackko.
 */

package city.ludos.findmybikes.core.list.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import city.ludos.findmybikes.core.design.layout.Padding
import city.ludos.findmybikes.core.design.layout.Size
import city.ludos.findmybikes.core.domain.list.entity.AvailabilityLevel
import city.ludos.findmybikes.core.domain.list.usecase.InverseOnSurface
import city.ludos.findmybikes.core.domain.list.usecase.IsDarkMode
import city.ludos.findmybikes.core.domain.list.usecase.IsSelected
import city.ludos.findmybikes.core.domain.list.usecase.OnSurface
import city.ludos.findmybikes.core.domain.list.usecase.RowStyling
import city.ludos.findmybikes.core.domain.list.usecase.Surface
import city.ludos.findmybikes.core.list.ui.ListItemUiModel

@Composable
fun ListRoulette(
    stationList: List<ListItemUiModel>,
    onRowClick: (StationId) -> Unit,
    selectedStationId: String,
    getRowStyling: (
        AvailabilityLevel,
        IsSelected,
        IsDarkMode,
        Surface,
        OnSurface,
        InverseOnSurface,
    ) -> RowStyling,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier,
    ) {
        ListRouletteLazyColumn(
            stationList = stationList,
            onRowClick = onRowClick,
            selectedStationId = selectedStationId,
            getRowStyling = getRowStyling,
        )

        Box(
            modifier =
                Modifier
                    .height(rouletteRowMinHeight * 3)
                    .fillMaxWidth()
                    .background(Color.Transparent),
            contentAlignment = Alignment.BottomStart,
        ) {
            ListRouletteRowHighlighter(
                modifier =
                    Modifier
                        .padding(bottom = Padding.Small.Xxxs),
            )
        }
    }
}

internal val highlighterSize = Size.Medium.Xxl
internal val rouletteRowMinHeight = Size.Large.Xs
