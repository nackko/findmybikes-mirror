/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 26, 2025 by nackko.
 */

package city.ludos.findmybikes.feature.destinationsheet.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.lifecycle.viewmodel.compose.viewModel
import city.ludos.findmybikes.core.annotation.KoverExclude
import city.ludos.findmybikes.feature.destinationsheet.view.DestinationSheetViewModel

@KoverExclude
@Composable
internal fun DestinationSheetView(modifier: Modifier = Modifier) {
    val viewModel: DestinationSheetViewModel =
        viewModel {
            DestinationSheetViewModel()
        }

    val uiState by viewModel.uiState.collectAsState()

    DestinationSheetUi(
        onSearchFieldValueChange = viewModel::onSearchFieldValueChange,
        searchFieldText = uiState.searchFieldText,
        modifier = modifier,
    )
}

@Composable
internal fun DestinationSheetUi(
    searchFieldText: String,
    onSearchFieldValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier =
            modifier
                .testTag(tag = CONTENT_TAG),
    ) {
        OutlinedTextField(
            value = searchFieldText,
            onValueChange = onSearchFieldValueChange,
            label = {
                Text(text = "Search any place or address")
            },
            singleLine = true,
            colors =
                OutlinedTextFieldDefaults.colors(
                    focusedLabelColor = MaterialTheme.colorScheme.inverseOnSurface,
                    focusedTextColor = MaterialTheme.colorScheme.inverseOnSurface,
                ),
            modifier =
                Modifier
                    .testTag(tag = SEARCH_FIELD_TAG),
        )
    }
}

internal const val CONTENT_TAG = "DestinationSheetUi:Content"
internal const val SEARCH_FIELD_TAG = "DestinationSheetUi:SearchField"
