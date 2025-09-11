/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 27, 2025 by nackko.
 */

package city.ludos.findmybikes.feature.destinationsheet.ui.component

import androidx.compose.animation.core.EaseInOutCubic
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment.Companion.CenterHorizontally
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import city.ludos.findmybikes.core.design.layout.Padding.Medium
import city.ludos.findmybikes.core.design.theme.Alpha.OPAQUE
import city.ludos.findmybikes.core.design.theme.Alpha.TRANSPARENT
import city.ludos.findmybikes.feature.destinationsheet.ui.FavoriteUiModel
import city.ludos.findmybikes.feature.destinationsheet.ui.SearchResultUiModel

@Composable
internal fun DestinationSheetContent(
    searchFieldText: String,
    isSearchProgressIndicatorVisible: Boolean,
    isFavoriteListVisible: Boolean,
    favoriteList: List<FavoriteUiModel>,
    searchResultList: List<SearchResultUiModel>,
    onSearchFieldValueChange: (String) -> Unit,
    onSearchResultClick: (SearchResultId) -> Unit,
    onFavoriteClick: (FavoriteId) -> Unit,
    modifier: Modifier = Modifier,
) {
    BoxWithConstraints(
        modifier =
            modifier
                .padding(horizontal = Medium.M),
    ) {
        val expandedHeight = maxHeight * SHEET_HEIGHT_MAX_PERCENTS
        val targetHeight = if (isFavoriteListVisible) expandedHeight else 0.dp

        val animatedFavoriteHeight by animateDpAsState(
            targetValue = targetHeight,
            animationSpec =
                tween(
                    durationMillis = FAVORITE_LIST_HEIGHT_ANIMATION_DURATION_MILLIS,
                    easing = EaseInOutCubic,
                ),
            label = FAVORITE_LIST_HEIGHT_ANIMATION_LABEL,
        )
        val animatedFavoriteAlpha by animateFloatAsState(
            targetValue = if (isFavoriteListVisible) OPAQUE else TRANSPARENT,
            animationSpec =
                tween(
                    durationMillis = FAVORITE_LIST_ALPHA_ANIMATION_DURATION_MILLIS,
                    easing = EaseInOutCubic,
                ),
            label = FAVORITE_LIST_ALPHA_ANIMATION_LABEL,
        )

        Column(
            horizontalAlignment = CenterHorizontally,
            modifier =
                Modifier
                    .fillMaxSize(),
        ) {
            DestinationSheetTitle()

            Box(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .height(animatedFavoriteHeight)
                        .graphicsLayer { alpha = animatedFavoriteAlpha },
            ) {
                DestinationSheetFavoriteContent(
                    favoriteList = favoriteList,
                    onFavoriteClick = onFavoriteClick,
                    modifier =
                        Modifier
                            .fillMaxSize(),
                )
            }

            DestinationSheetSearchField(
                searchFieldText = searchFieldText,
                isProgressIndicatorVisible = isSearchProgressIndicatorVisible,
                onSearchFieldValueChange = onSearchFieldValueChange,
                attributionTextAlpha = 1 - animatedFavoriteAlpha,
                modifier =
                    Modifier
                        .fillMaxWidth(),
            )

            DestinationSheetSearchResultList(
                searchResultList = searchResultList,
                onSearchResultClick = onSearchResultClick,
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .weight(1f),
            )
        }
    }
}

private const val SHEET_HEIGHT_MAX_PERCENTS = 0.75f
private const val FAVORITE_LIST_HEIGHT_ANIMATION_LABEL = "favHeight"
private const val FAVORITE_LIST_HEIGHT_ANIMATION_DURATION_MILLIS = 200
private const val FAVORITE_LIST_ALPHA_ANIMATION_LABEL = "favAlpha"
private const val FAVORITE_LIST_ALPHA_ANIMATION_DURATION_MILLIS = 180

internal const val DESTINATION_SHEET_CONTENT_TAG = "DestinationSheetUi:Content"
