/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on September 23, 2025 by nackko.
 */

package city.ludos.findmybikes.feature.destinationsheet.ui.component

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import city.ludos.findmybikes.core.design.layout.Size.Large
import city.ludos.findmybikes.feature.destinationsheet.ui.SearchResultUiModel
import city.ludos.findmybikes.feature.destinationsheet.ui.SearchResultUiModel.NoResult
import findmybikes.composeapp.generated.resources.Res
import findmybikes.composeapp.generated.resources.no_search_result
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun DestinationSheetSearchResultListItem(
    modifier: Modifier = Modifier,
    searchResult: SearchResultUiModel,
    onSearchResultClick: (SearchResultId) -> Unit,
    onAddToFavoriteClick: (SearchResultId) -> Unit,
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(
            modifier =
                Modifier
                    .weight(1f)
                    .clickable { onSearchResultClick(searchResult.id) }
                    .defaultMinSize(minHeight = Large.Xs),
            verticalArrangement = Arrangement.Center,
        ) {
            DestinationSheetSearchResultListItemTitle(
                text =
                    when (searchResult) {
                        NoResult -> stringResource(resource = Res.string.no_search_result)
                        is SearchResultUiModel.Result, is SearchResultUiModel.Error -> searchResult.title
                    },
            )

            if (searchResult is SearchResultUiModel.Result && searchResult.subtitle.isNotEmpty()) {
                DestinationSheetListItemSubtitle(
                    text = searchResult.subtitle,
                )
            }
        }

        DestinationSheetSearchResultListItemAddFavoriteButton(
            isVisible = searchResult is SearchResultUiModel.Result && searchResult.isAddToFavoriteButtonVisible,
            onClick = {
                onAddToFavoriteClick(searchResult.id)
            },
        )
    }
}
