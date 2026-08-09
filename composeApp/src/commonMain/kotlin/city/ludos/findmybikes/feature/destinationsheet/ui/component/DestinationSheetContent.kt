/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 27, 2025 by nackko.
 */

package city.ludos.findmybikes.feature.destinationsheet.ui.component

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.EaseInOutCubic
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment.Companion.CenterHorizontally
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.Dp
import city.ludos.findmybikes.core.design.component.SearchField
import city.ludos.findmybikes.core.design.layout.Padding.Medium
import city.ludos.findmybikes.core.design.theme.Alpha.OPAQUE
import city.ludos.findmybikes.feature.destinationsheet.ui.FavoriteUiModel
import city.ludos.findmybikes.feature.destinationsheet.ui.SearchResultUiModel
import findmybikes.composeapp.generated.resources.Res
import findmybikes.composeapp.generated.resources.search_field_label
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun DestinationSheetContent(
    searchFieldState: TextFieldState,
    isSearchProgressIndicatorVisible: Boolean,
    isFavoriteListVisible: Boolean,
    favoriteList: List<FavoriteUiModel>,
    searchResultList: List<SearchResultUiModel>,
    onSearchFieldFocusChange: (Boolean) -> Unit,
    onSearchFieldClearButtonClick: () -> Unit,
    isSearchFieldClearButtonVisible: Boolean,
    onSearchResultClick: (SearchResultId) -> Unit,
    onAddSearchResultToFavoriteClick: (SearchResultId) -> Unit,
    onFavoriteClick: (FavoriteId) -> Unit,
    onFavoriteDeleteClick: (FavoriteId) -> Unit,
    onFavoriteEditClick: (FavoriteId) -> Unit,
    onFavoriteDiscardClick: (FavoriteId) -> Unit,
    onFavoriteConfirmClick: () -> Unit,
    onFavoriteNameChange: (FavoriteId, String) -> Unit,
    onReorderFavoriteList: (fromIndex: Int, toIndex: Int) -> Unit,
    isFavoriteListInEditMode: Boolean,
    sheetVisibleUsableHeightDp: Dp,
    modifier: Modifier = Modifier,
) {
    val density = LocalDensity.current
    var searchFieldHeightPx by remember { mutableIntStateOf(0) }
    val searchFieldHeightDp = with(density) { searchFieldHeightPx.toDp() }

    var titleHeightPx by remember { mutableIntStateOf(0) }
    val titleHeightDp = with(density) { titleHeightPx.toDp() }

    val maxFavoritesHeight = sheetVisibleUsableHeightDp - searchFieldHeightDp - titleHeightDp

    Column(
        horizontalAlignment = CenterHorizontally,
        modifier =
            modifier
                .testTag(DESTINATION_SHEET_CONTENT_TAG)
                .fillMaxSize()
                .padding(horizontal = Medium.M),
    ) {
        AnimatedVisibility(
            visible = !isFavoriteListInEditMode,
            enter = expandVertically(), // Don't put tweens here or all hell will break loose
            exit = shrinkVertically(),
        ) {
            DestinationSheetTitle(
                modifier =
                    Modifier
                        .onSizeChanged { titleHeightPx = it.height },
            )
        }

        AnimatedVisibility(
            visible = isFavoriteListVisible,
            enter = expandVertically(),
            exit = shrinkVertically(),
        ) {
            DestinationSheetFavoriteContent(
                favoriteList = favoriteList,
                onFavoriteClick = onFavoriteClick,
                onFavoriteDeleteClick = onFavoriteDeleteClick,
                onFavoriteEditClick = onFavoriteEditClick,
                onFavoriteDiscardClick = onFavoriteDiscardClick,
                onFavoriteConfirmClick = onFavoriteConfirmClick,
                onFavoriteNameChange = onFavoriteNameChange,
                isInEditMode = isFavoriteListInEditMode,
                onReorderFavoriteList = onReorderFavoriteList,
                modifier =
                    modifier
                        .heightIn(max = maxFavoritesHeight),
            )
        }

        AnimatedVisibility(
            visible = !isFavoriteListInEditMode,
            enter =
                slideInVertically(
                    initialOffsetY = { fullHeight -> fullHeight },
                    animationSpec = tween(durationMillis = SEARCH_FIELD_SLIDE_DURATION_MILLIS, easing = EaseInOutCubic),
                ) + fadeIn(animationSpec = tween(durationMillis = SEARCH_FIELD_FADE_DURATION_MILLIS, easing = EaseInOutCubic)),
            exit =
                slideOutVertically(
                    targetOffsetY = { fullHeight -> fullHeight },
                    animationSpec = tween(durationMillis = SEARCH_FIELD_SLIDE_DURATION_MILLIS, easing = EaseInOutCubic),
                ) + fadeOut(animationSpec = tween(durationMillis = SEARCH_FIELD_FADE_DURATION_MILLIS, easing = EaseInOutCubic)),
        ) {
            Column {
                SearchField(
                    state = searchFieldState,
                    label = stringResource(Res.string.search_field_label),
                    isProgressIndicatorVisible = isSearchProgressIndicatorVisible,
                    isClearButtonVisible = isSearchFieldClearButtonVisible,
                    onClearButtonClick = onSearchFieldClearButtonClick,
                    onFocusChange = onSearchFieldFocusChange,
                    supportingContent = {
                        DestinationSheetSearchFieldAttribution(
                            attributionTextAlpha = OPAQUE,
                        )
                    },
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .onSizeChanged { searchFieldHeightPx = it.height },
                )

                DestinationSheetSearchResultList(
                    searchResultList = searchResultList,
                    onSearchResultClick = onSearchResultClick,
                    onAddSearchResultToFavoriteClick = onAddSearchResultToFavoriteClick,
                    modifier =
                        Modifier
                            .fillMaxWidth(),
                )
            }
        }
    }
}

private const val SEARCH_FIELD_SLIDE_DURATION_MILLIS = 200
private const val SEARCH_FIELD_FADE_DURATION_MILLIS = 180

internal const val DESTINATION_SHEET_CONTENT_TAG = "DestinationSheetUi:Content"
