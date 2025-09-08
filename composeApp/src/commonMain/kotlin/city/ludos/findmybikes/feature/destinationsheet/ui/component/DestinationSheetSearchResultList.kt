/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 27, 2025 by nackko.
 */

package city.ludos.findmybikes.feature.destinationsheet.ui.component

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import city.ludos.findmybikes.core.design.layout.Size.Large
import city.ludos.findmybikes.feature.destinationsheet.ui.SearchResultUiModel
import city.ludos.findmybikes.feature.destinationsheet.ui.SearchResultUiModel.Error
import city.ludos.findmybikes.feature.destinationsheet.ui.SearchResultUiModel.NoResult
import city.ludos.findmybikes.feature.destinationsheet.ui.SearchResultUiModel.Result
import findmybikes.composeapp.generated.resources.Res
import findmybikes.composeapp.generated.resources.no_search_result
import org.jetbrains.compose.resources.stringResource

internal typealias SearchResultId = String
internal typealias FavoriteId = String

@Composable
internal fun DestinationSheetSearchResultList(
    searchResultList: List<SearchResultUiModel>,
    onSearchResultClick: (SearchResultId) -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyColumn(
        modifier =
            modifier
                .testTag(SEARCH_RESULT_LIST_TAG),
    ) {
        searchResultList.forEach { searchResult ->
            item {
                Column(
                    modifier =
                        Modifier
                            .testTag("$SEARCH_RESULT_ITEM_TAG:${searchResult.id}")
                            .clickable { onSearchResultClick(searchResult.id) }
                            .defaultMinSize(minHeight = Large.Xs),
                ) {
                    DestinationSheetSearchResultListItemTitle(
                        text =
                            when (searchResult) {
                                NoResult -> stringResource(resource = Res.string.no_search_result)
                                is Result, is Error -> searchResult.title
                            },
                    )

                    if (searchResult is Result && searchResult.subtitle.isNotEmpty()) {
                        DestinationSheetListItemSubtitle(
                            text = searchResult.subtitle,
                        )
                    }
                }
            }
        }
    }
}

internal const val SEARCH_RESULT_LIST_TAG = "DestinationSheetUi:ResultList"
internal const val SEARCH_RESULT_ITEM_TAG = "DestinationSheetUi:ResultItem"
