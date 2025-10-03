/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 26, 2025 by nackko.
 */

package city.ludos.findmybikes.feature.destinationsheet.ui

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.ime
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.backhandler.BackHandler
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.unit.Dp
import androidx.lifecycle.viewmodel.compose.viewModel
import city.ludos.findmybikes.core.annotation.KoverExclude
import city.ludos.findmybikes.feature.destinationsheet.ui.component.DestinationSheetContent
import city.ludos.findmybikes.feature.destinationsheet.ui.component.FavoriteId
import city.ludos.findmybikes.feature.destinationsheet.ui.component.SearchResultId
import city.ludos.findmybikes.feature.destinationsheet.view.DestinationSheetUiEvent
import city.ludos.findmybikes.feature.destinationsheet.view.DestinationSheetUiEvent.ClearFocus
import city.ludos.findmybikes.feature.destinationsheet.view.DestinationSheetViewModel
import kotlinx.coroutines.flow.Flow
import org.koin.mp.KoinPlatform.getKoin

@OptIn(ExperimentalComposeUiApi::class)
@KoverExclude
@Composable
internal fun DestinationSheetView(
    modifier: Modifier = Modifier,
    onSearchResultClick: (SearchResultId) -> Unit,
    onFavoriteClick: (FavoriteId) -> Unit,
    onSearchFieldFocusChange: (Boolean) -> Unit,
    sheetVisibleUsableHeightDp: Dp,
) {
    val viewModel: DestinationSheetViewModel =
        viewModel {
            DestinationSheetViewModel(
                submitSearchQueryUseCase = getKoin().get(),
                getCurrentMobilityNetworkDetailsUseCase = getKoin().get(),
                getFavoriteListFlowUseCase = getKoin().get(),
                isFavoriteListInEditModeUseCase = getKoin().get(),
                setEditingFavoriteIdUseCase = getKoin().get(),
                setPendingFavoriteChangesUseCase = getKoin().get(),
                hasPendingFavoriteChangesUseCase = getKoin().get(),
                addToFavoriteUseCase = getKoin().get(),
                getSearchStateFlowUseCase = getKoin().get(),
                getEditingFavoriteIdUseCase = getKoin().get(),
            )
        }

    val uiState by viewModel.uiState.collectAsState()

    BackHandler(enabled = !uiState.isBackDone) {
        viewModel.onBackPress()
    }

    DestinationSheetUi(
        onSearchFieldValueChange = viewModel::onSearchFieldValueChange,
        onSearchFieldFocusChange = { isFocused ->
            viewModel.onSearchFieldFocusChange(isFocused)
            onSearchFieldFocusChange(isFocused)
        },
        searchFieldText = uiState.searchFieldText,
        isSearchProgressIndicatorVisible = uiState.isSearchProgressIndicatorVisible,
        isSearchFieldClearButtonVisible = uiState.isSearchFieldClearButtonVisible,
        searchResultList = uiState.searchResultList,
        onSearchResultClick = { searchResultId ->
            viewModel.onSearchResultClick()
            onSearchResultClick(searchResultId)
        },
        onAddSearchResultToFavoriteClick = viewModel::onAddSearchResultToFavoriteClick,
        onFavoriteClick = onFavoriteClick,
        onFavoriteEditClick = viewModel::onFavoriteEditClick,
        onFavoriteDeleteClick = viewModel::onFavoriteDeleteClick,
        onFavoriteConfirmClick = viewModel::onFavoriteConfirmClick,
        onFavoriteDiscardClick = viewModel::onFavoriteDiscardClick,
        onFavoriteNameChange = viewModel::onFavoriteNameChange,
        onReorderFavoriteList = viewModel::onFavoriteListReorder,
        onSearchFieldClearButtonClick = viewModel::onSearchFieldClearButtonClick,
        onKeyboardVisibilityChanged = viewModel::onKeyboardVisibilityChanged,
        uiEventFlow = viewModel.uiEventChannel,
        favoriteList = uiState.favoritesList,
        isFavoriteListVisible = uiState.isFavoriteListVisible,
        isFavoriteListInEditMode = uiState.isFavoriteListInEditMode,
        sheetVisibleUsableHeightDp = sheetVisibleUsableHeightDp,
        modifier = modifier,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun DestinationSheetUi(
    searchFieldText: String,
    isSearchProgressIndicatorVisible: Boolean,
    isSearchFieldClearButtonVisible: Boolean,
    uiEventFlow: Flow<DestinationSheetUiEvent>,
    favoriteList: List<FavoriteUiModel>,
    isFavoriteListVisible: Boolean,
    isFavoriteListInEditMode: Boolean,
    searchResultList: List<SearchResultUiModel>,
    onSearchFieldClearButtonClick: () -> Unit,
    onSearchFieldValueChange: (String) -> Unit,
    onSearchFieldFocusChange: (Boolean) -> Unit,
    onSearchResultClick: (SearchResultId) -> Unit,
    onAddSearchResultToFavoriteClick: (SearchResultId) -> Unit,
    onFavoriteClick: (FavoriteId) -> Unit,
    onFavoriteDeleteClick: (FavoriteId) -> Unit,
    onFavoriteEditClick: (FavoriteId) -> Unit,
    onFavoriteDiscardClick: (FavoriteId) -> Unit,
    onFavoriteConfirmClick: () -> Unit,
    onFavoriteNameChange: (FavoriteId, String) -> Unit,
    onReorderFavoriteList: (fromIndex: Int, toIndex: Int) -> Unit,
    onKeyboardVisibilityChanged: (Boolean) -> Unit,
    sheetVisibleUsableHeightDp: Dp,
    modifier: Modifier = Modifier,
) {
    val focusManager = LocalFocusManager.current

    val isKeyboardVisible = WindowInsets.ime.getBottom(LocalDensity.current) > 0

    LaunchedEffect(isKeyboardVisible) {
        onKeyboardVisibilityChanged(isKeyboardVisible)
    }

    LaunchedEffect(uiEventFlow) {
        uiEventFlow.collect { event ->
            when (event) {
                ClearFocus -> focusManager.clearFocus(force = true)
            }
        }
    }

    DestinationSheetContent(
        searchFieldText = searchFieldText,
        isFavoriteListVisible = isFavoriteListVisible,
        isSearchProgressIndicatorVisible = isSearchProgressIndicatorVisible,
        isSearchFieldClearButtonVisible = isSearchFieldClearButtonVisible,
        searchResultList = searchResultList,
        onSearchFieldValueChange = onSearchFieldValueChange,
        onSearchFieldFocusChange = onSearchFieldFocusChange,
        onSearchFieldClearButtonClick = onSearchFieldClearButtonClick,
        onSearchResultClick = onSearchResultClick,
        onAddSearchResultToFavoriteClick = onAddSearchResultToFavoriteClick,
        onFavoriteClick = onFavoriteClick,
        onFavoriteDeleteClick = onFavoriteDeleteClick,
        onFavoriteEditClick = onFavoriteEditClick,
        onFavoriteDiscardClick = onFavoriteDiscardClick,
        onFavoriteConfirmClick = onFavoriteConfirmClick,
        onFavoriteNameChange = onFavoriteNameChange,
        onReorderFavoriteList = onReorderFavoriteList,
        favoriteList = favoriteList,
        isFavoriteListInEditMode = isFavoriteListInEditMode,
        sheetVisibleUsableHeightDp = sheetVisibleUsableHeightDp,
        modifier = modifier,
    )
}

internal const val SEARCH_FIELD_TAG = "DestinationSheetUi:SearchField"
