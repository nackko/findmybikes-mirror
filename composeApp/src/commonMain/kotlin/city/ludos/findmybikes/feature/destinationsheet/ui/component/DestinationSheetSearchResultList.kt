/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 27, 2025 by nackko.
 */

package city.ludos.findmybikes.feature.destinationsheet.ui.component

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import city.ludos.findmybikes.feature.destinationsheet.ui.SearchResultUiModel

internal typealias SearchResultId = String
internal typealias FavoriteId = String

@Composable
internal fun DestinationSheetSearchResultList(
    searchResultList: List<SearchResultUiModel>,
    onSearchResultClick: (SearchResultId) -> Unit,
    onAddSearchResultToFavoriteClick: (SearchResultId) -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyColumn(
        modifier =
            modifier
                .testTag(SEARCH_RESULT_LIST_TAG),
    ) {
        searchResultList.forEach { searchResult ->
            item {
                DestinationSheetSearchResultListItem(
                    searchResult = searchResult,
                    onSearchResultClick = onSearchResultClick,
                    onAddToFavoriteClick = onAddSearchResultToFavoriteClick,
                    modifier =
                        modifier
                            .testTag("$SEARCH_RESULT_ITEM_TAG:${searchResult.id}")
                            .fillMaxWidth(),
                )
            }
        }
    }
}

internal const val SEARCH_RESULT_LIST_TAG = "DestinationSheetUi:ResultList"
internal const val SEARCH_RESULT_ITEM_TAG = "DestinationSheetUi:ResultItem"
