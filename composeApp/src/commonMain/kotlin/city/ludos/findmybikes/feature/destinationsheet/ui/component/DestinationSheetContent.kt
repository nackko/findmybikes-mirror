/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 27, 2025 by nackko.
 */

package city.ludos.findmybikes.feature.destinationsheet.ui.component

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment.Companion.CenterHorizontally
import androidx.compose.ui.Modifier
import city.ludos.findmybikes.core.design.layout.Padding.Medium
import city.ludos.findmybikes.core.design.layout.Size.Small
import city.ludos.findmybikes.feature.destinationsheet.ui.SearchResultUiModel

@Composable
internal fun DestinationSheetContent(
    searchFieldText: String,
    isSearchProgressIndicatorVisible: Boolean,
    searchResultList: List<SearchResultUiModel>,
    onSearchFieldValueChange: (String) -> Unit,
    onSearchResultClick: (SearchResultId) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        horizontalAlignment = CenterHorizontally,
        modifier =
            modifier
                .padding(horizontal = Medium.M),
    ) {
        DestinationSheetTitle()

        Spacer(
            modifier =
                Modifier
                    .size(Small.L),
        )

        DestinationSheetSearchField(
            searchFieldText = searchFieldText,
            isProgressIndicatorVisible = isSearchProgressIndicatorVisible,
            onSearchFieldValueChange = onSearchFieldValueChange,
            modifier =
                Modifier
                    .fillMaxWidth(),
        )

        DestinationSheetList(
            searchResultList = searchResultList,
            onSearchResultClick = onSearchResultClick,
            modifier =
                Modifier
                    .fillMaxWidth(),
        )
    }
}
