/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 26, 2025 by nackko.
 */

package city.ludos.findmybikes.feature.destinationsheet.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.lifecycle.viewmodel.compose.viewModel
import city.ludos.findmybikes.core.annotation.KoverExclude
import city.ludos.findmybikes.feature.destinationsheet.ui.component.DESTINATION_SHEET_CONTENT_TAG
import city.ludos.findmybikes.feature.destinationsheet.ui.component.DestinationSheetContent
import city.ludos.findmybikes.feature.destinationsheet.ui.component.FavoriteId
import city.ludos.findmybikes.feature.destinationsheet.ui.component.SearchResultId
import city.ludos.findmybikes.feature.destinationsheet.view.DestinationSheetUiEvent
import city.ludos.findmybikes.feature.destinationsheet.view.DestinationSheetViewModel
import kotlinx.coroutines.flow.Flow
import org.koin.mp.KoinPlatform.getKoin

@KoverExclude
@Composable
internal fun DestinationSheetView(
    onSearchResultClick: (SearchResultId) -> Unit,
    onFavoriteClick: (FavoriteId) -> Unit,
    onSheetFullscreenChange: (Boolean) -> Unit,
    isKeyboardOnScreen: Boolean,
    modifier: Modifier = Modifier,
) {
    val viewModel: DestinationSheetViewModel =
        viewModel {
            DestinationSheetViewModel(
                getSearchResultFlowUseCase = getKoin().get(),
                throttledSearchUseCase = getKoin().get(),
                submitSearchQueryUseCase = getKoin().get(),
                getCurrentMobilityNetworkDetailsUseCase = getKoin().get(),
                getFavoriteListFlowUseCase = getKoin().get(),
                isFavoriteListInEditModeUseCase = getKoin().get(),
                setEditingFavoriteIdUseCase = getKoin().get(),
                setPendingFavoriteChangesUseCase = getKoin().get(),
                hasPendingFavoriteChangesUseCase = getKoin().get(),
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
        onFavoriteClick = onFavoriteClick,
        onFavoriteEditClick = viewModel::onFavoriteEditClick,
        onFavoriteDeleteClick = viewModel::onFavoriteDeleteClick,
        onFavoriteConfirmClick = viewModel::onFavoriteConfirmClick,
        onFavoriteDiscardClick = viewModel::onFavoriteDiscardClick,
        onFavoriteNameChange = viewModel::onFavoriteNameChange,
        onReorderFavoriteList = viewModel::onFavoriteListReorder,
        onSheetFullscreenChange = onSheetFullscreenChange,
        isKeyboardOnScreen = isKeyboardOnScreen,
        uiEventFlow = viewModel.uiEventChannel,
        favoriteList = uiState.favoritesList,
        isFavoriteListInEditMode = uiState.isFavoriteListInEditMode,
        modifier = modifier,
    )
}

@Composable
internal fun DestinationSheetUi(
    searchFieldText: String,
    isSearchProgressIndicatorVisible: Boolean,
    isKeyboardOnScreen: Boolean,
    uiEventFlow: Flow<DestinationSheetUiEvent>,
    favoriteList: List<FavoriteUiModel>,
    isFavoriteListInEditMode: Boolean,
    searchResultList: List<SearchResultUiModel>,
    onSearchFieldValueChange: (String) -> Unit,
    onSearchResultClick: (SearchResultId) -> Unit,
    onFavoriteClick: (FavoriteId) -> Unit,
    onFavoriteDeleteClick: (FavoriteId) -> Unit,
    onFavoriteEditClick: (FavoriteId) -> Unit,
    onFavoriteDiscardClick: (FavoriteId) -> Unit,
    onFavoriteConfirmClick: () -> Unit,
    onFavoriteNameChange: (FavoriteId, String) -> Unit,
    onReorderFavoriteList: (fromIndex: Int, toIndex: Int) -> Unit,
    onSheetFullscreenChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    val focusManager = LocalFocusManager.current
    val isFavoriteListVisible = isFavoriteListInEditMode || (searchFieldText.isEmpty() && !isKeyboardOnScreen) // come from model

    LaunchedEffect(uiEventFlow) {
        uiEventFlow.collect { event ->
            when (event) {
                DestinationSheetUiEvent.ClearFocus -> focusManager.clearFocus(force = true)
            }
        }
    }

    LaunchedEffect(isKeyboardOnScreen) {
        if (!isKeyboardOnScreen) {
            focusManager.clearFocus(force = true)
        }
    }

    LaunchedEffect(isFavoriteListVisible) {
        onSheetFullscreenChange(!isFavoriteListVisible)
    }

    DestinationSheetContent(
        searchFieldText = searchFieldText,
        isFavoriteListVisible = isFavoriteListVisible,
        isSearchProgressIndicatorVisible = isSearchProgressIndicatorVisible,
        searchResultList = searchResultList,
        onSearchFieldValueChange = onSearchFieldValueChange,
        onSearchResultClick = onSearchResultClick,
        onFavoriteClick = onFavoriteClick,
        onFavoriteDeleteClick = onFavoriteDeleteClick,
        onFavoriteEditClick = onFavoriteEditClick,
        onFavoriteDiscardClick = onFavoriteDiscardClick,
        onFavoriteConfirmClick = onFavoriteConfirmClick,
        onFavoriteNameChange = onFavoriteNameChange,
        onReorderFavoriteList = onReorderFavoriteList,
        favoriteList = favoriteList,
        isFavoriteListInEditMode = isFavoriteListInEditMode,
        modifier =
            modifier
                .testTag(tag = DESTINATION_SHEET_CONTENT_TAG),
    )
}

internal const val SEARCH_FIELD_TAG = "DestinationSheetUi:SearchField"
