/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 26, 2025 by nackko.
 */

package city.ludos.findmybikes.feature.destinationsheet.view

import androidx.lifecycle.ViewModel
import city.ludos.findmybikes.core.annotation.KoverExclude
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

internal class DestinationSheetViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(value = DestinationSheetUiState())
    val uiState: StateFlow<DestinationSheetUiState> = _uiState.asStateFlow()

    internal fun onSearchFieldValueChange(text: String) {
        _uiState.update { previousUiState ->
            previousUiState.copy(
                searchFieldText = text,
            )
        }
    }
}

@KoverExclude
internal data class DestinationSheetUiState(
    val searchFieldText: String = "",
)
