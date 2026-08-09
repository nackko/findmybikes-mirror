/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 13, 2025 by nackko.
 */

package city.ludos.findmybikes.feature.originlist.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import city.ludos.findmybikes.core.design.graphic.Icons
import city.ludos.findmybikes.core.design.layout.Padding
import city.ludos.findmybikes.core.design.layout.Spacing
import city.ludos.findmybikes.core.design.theme.Alpha
import city.ludos.findmybikes.core.design.theme.Colors
import city.ludos.findmybikes.core.design.theme.FindMyBikesTheme
import city.ludos.findmybikes.core.domain.list.entity.AvailabilityLevel
import city.ludos.findmybikes.core.domain.list.usecase.InverseOnSurface
import city.ludos.findmybikes.core.domain.list.usecase.IsDarkMode
import city.ludos.findmybikes.core.domain.list.usecase.IsSelected
import city.ludos.findmybikes.core.domain.list.usecase.OnSurface
import city.ludos.findmybikes.core.domain.list.usecase.RowStyling
import city.ludos.findmybikes.core.domain.list.usecase.Surface
import city.ludos.findmybikes.core.list.ui.ListItemUiModel
import city.ludos.findmybikes.core.list.ui.component.ListHeaderRow
import city.ludos.findmybikes.core.list.ui.component.ListRoulette
import city.ludos.findmybikes.core.list.ui.component.StationId
import city.ludos.findmybikes.core.list.view.ListUiEvent
import city.ludos.findmybikes.feature.originlist.view.ListHeaderIcon
import city.ludos.findmybikes.feature.originlist.view.ListHeaderIcon.FAVORITE
import city.ludos.findmybikes.feature.originlist.view.ListHeaderIcon.SEARCH
import city.ludos.findmybikes.feature.originlist.view.ListHeaderIcon.WALK
import findmybikes.composeapp.generated.resources.Res
import findmybikes.composeapp.generated.resources.vehicle_availability_count
import findmybikes.composeapp.generated.resources.walk_duration_header_content_description
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.ui.tooling.preview.Preview

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun OriginListContent(
    modifier: Modifier = Modifier,
    nameHeaderText: String,
    stationList: List<ListItemUiModel>,
    selectedStationId: String,
    headerIcon: ListHeaderIcon,
    getRowStyling: (
        AvailabilityLevel,
        IsSelected,
        IsDarkMode,
        Surface,
        OnSurface,
        InverseOnSurface,
    ) -> RowStyling,
    onRowHighlight: (StationId) -> Unit,
    onRouletteScrollReady: () -> Unit,
    onNameHeaderClick: () -> Unit,
    uiEventFlow: Flow<ListUiEvent>,
    filterFieldState: TextFieldState,
    isFilterFieldVisible: Boolean,
    isNoResultVisible: Boolean,
    onFilterClearClick: () -> Unit,
    onFilterFieldFocusChange: (Boolean) -> Unit,
    listState: LazyListState = rememberLazyListState(),
) {
    val focusManager = LocalFocusManager.current

    Column(
        modifier = modifier,
    ) {
        ListHeaderRow(
            modifier =
                Modifier
                    .testTag(tag = ORIGIN_CONTENT_HEADER_ROW_TAG)
                    .background(color = MaterialTheme.colorScheme.inverseSurface)
                    .padding(vertical = Padding.Small.Xxs),
            durationIconPainter =
                painterResource(
                    resource =
                        when (headerIcon) {
                            WALK -> Icons.Action.walk
                            SEARCH -> Icons.Pin.Search.inverse
                            FAVORITE -> Icons.Pin.Favorite.inverse
                        },
                ),
            durationIconContentDescription = stringResource(resource = Res.string.walk_duration_header_content_description),
            availabilityIconPainter = painterResource(resource = Icons.Bike.Plain.default),
            availabilityIconContentDescription = stringResource(resource = Res.string.vehicle_availability_count),
            nameText = nameHeaderText,
            onNameClick = onNameHeaderClick,
        )

        if (isFilterFieldVisible) {
            OriginListFilterField(
                state = filterFieldState,
                onClearClick = {
                    // The croix clears AND closes the keyboard in one gesture; dropping
                    // focus here re-inflates the map (decision 12).
                    focusManager.clearFocus(force = true)
                    onFilterClearClick()
                },
                onFocusChange = onFilterFieldFocusChange,
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .padding(horizontal = Padding.Medium.M),
            )

            Spacer(
                modifier =
                    Modifier
                        .height(Spacing.Small.S),
            )
        }

        if (isNoResultVisible) {
            OriginListNoResult(
                modifier =
                    Modifier
                        .fillMaxWidth(),
            )
        }

        ListRoulette(
            stationList = stationList,
            onRowHighlight = onRowHighlight,
            selectedStationId = selectedStationId,
            getRowStyling = getRowStyling,
            onRouletteScrollReady = onRouletteScrollReady,
            uiEventFlow = uiEventFlow,
            listState = listState,
        )
    }
}

@Preview
@Composable
private fun StationListPreview() {
    FindMyBikesTheme {
        OriginListContent(
            stationList =
                listOf(
                    ListItemUiModel(
                        name = "name",
                        id = "TODO()",
                        availabilityCount = 2,
                        duration = "~3min",
                    ),
                    ListItemUiModel(
                        name = "name longer nameeee so much longer",
                        id = "id2",
                        availabilityCount = 15,
                        duration = "~10min",
                    ),
                ),
            onRowHighlight = {},
            selectedStationId = "",
            getRowStyling = { _, _, _, _, _, _ ->
                RowStyling(
                    backgroundColor = Colors.selectedRowBackgroundRed,
                    textColor = Colors.primaryLight,
                    durationAlpha = Alpha.OPAQUE,
                    nameAlpha = Alpha.OPAQUE,
                    availabilityAlpha = Alpha.OPAQUE,
                )
            },
            headerIcon = WALK,
            nameHeaderText = "Name",
            onRouletteScrollReady = { },
            uiEventFlow = emptyFlow(),
            onNameHeaderClick = { },
            filterFieldState = TextFieldState(),
            isFilterFieldVisible = true,
            isNoResultVisible = false,
            onFilterClearClick = { },
            onFilterFieldFocusChange = { },
        )
    }
}

internal const val LAZY_COLUMN_TAG = "StationList:LazyColumn"
internal const val ORIGIN_CONTENT_HEADER_ROW_TAG = "StationList:OriginHeader"
internal const val STATION_ROW_TAG_PREFIX = "StationList:Row:"
