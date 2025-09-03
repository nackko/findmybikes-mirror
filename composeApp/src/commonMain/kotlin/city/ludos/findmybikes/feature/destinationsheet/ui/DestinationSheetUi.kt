/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 26, 2025 by nackko.
 */

package city.ludos.findmybikes.feature.destinationsheet.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.lifecycle.viewmodel.compose.viewModel
import city.ludos.findmybikes.core.annotation.KoverExclude
import city.ludos.findmybikes.feature.destinationsheet.ui.component.DestinationSheetContent
import city.ludos.findmybikes.feature.destinationsheet.ui.component.SearchResultId
import city.ludos.findmybikes.feature.destinationsheet.view.DestinationSheetViewModel
import org.koin.mp.KoinPlatform.getKoin

@KoverExclude
@Composable
internal fun DestinationSheetView(
    onSearchResultClick: (SearchResultId) -> Unit,
    modifier: Modifier = Modifier,
) {
    val viewModel: DestinationSheetViewModel =
        viewModel {
            DestinationSheetViewModel(
                getSearchResultFlowUseCase = getKoin().get(),
                throttledSearchUseCase = getKoin().get(),
                submitSearchQueryUseCase = getKoin().get(),
                getCurrentMobilityNetworkDetailsUseCase = getKoin().get(),
            )
        }

    val uiState by viewModel.uiState.collectAsState()

    DestinationSheetUi(
        onSearchFieldValueChange = viewModel::onSearchFieldValueChange,
        searchFieldText = uiState.searchFieldText,
        isSearchProgressIndicatorVisible = uiState.isSearchProgressIndicatorVisible,
        searchResultList = uiState.searchResultList,
        onSearchResultClick = { searchResultId ->
            viewModel.onSearchResultClick()
            onSearchResultClick(searchResultId)
        },
        modifier = modifier,
    )
}

@Composable
internal fun DestinationSheetUi(
    searchFieldText: String,
    isSearchProgressIndicatorVisible: Boolean,
    searchResultList: List<SearchResultUiModel>,
    onSearchFieldValueChange: (String) -> Unit,
    onSearchResultClick: (SearchResultId) -> Unit,
    modifier: Modifier = Modifier,
) {
    DestinationSheetContent(
        searchFieldText = searchFieldText,
        isSearchProgressIndicatorVisible = isSearchProgressIndicatorVisible,
        searchResultList = searchResultList,
        onSearchFieldValueChange = onSearchFieldValueChange,
        onSearchResultClick = onSearchResultClick,
        modifier =
            modifier
                .testTag(tag = CONTENT_TAG),
    )
}

internal const val CONTENT_TAG = "DestinationSheetUi:Content"
internal const val SEARCH_FIELD_TAG = "DestinationSheetUi:SearchField"
