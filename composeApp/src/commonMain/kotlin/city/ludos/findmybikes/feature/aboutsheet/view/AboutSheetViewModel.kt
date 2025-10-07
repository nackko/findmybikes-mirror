/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on October 06, 2025 by nackko.
 */

package city.ludos.findmybikes.feature.aboutsheet.view

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import city.ludos.findmybikes.core.appstate.domain.usecase.GetDependencyListUseCase
import city.ludos.findmybikes.feature.aboutsheet.ui.AboutExpandableItemUiModel.AboutRootExpandableItemUiModel
import city.ludos.findmybikes.feature.aboutsheet.ui.toExpandableUiModelList
import findmybikes.composeapp.generated.resources.Res
import findmybikes.composeapp.generated.resources.about_notices
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

internal class AboutSheetViewModel(
    private val getDependencyListUseCase: GetDependencyListUseCase,
) : ViewModel() {
    private val _uiState = MutableStateFlow(value = AboutSheetUiState())
    val uiState: StateFlow<AboutSheetUiState> = _uiState.asStateFlow()

    init {
        loadDependencies()
    }

    fun onLicenseClick(
        title: String,
        content: String,
    ) {
        _uiState.update { currentState ->
            currentState.copy(licenseDialogState = AboutLicenseDialogState.Visible(title, content))
        }
    }

    fun onDismissLicenseDialogClick() {
        _uiState.update { currentState ->
            currentState.copy(licenseDialogState = AboutLicenseDialogState.Hidden)
        }
    }

    private fun loadDependencies() {
        viewModelScope.launch {
            try {
                val dependencyUiModelList = getDependencyListUseCase().toExpandableUiModelList()
                _uiState.update { currentState ->
                    currentState.copy(
                        aboutExpandableItemList =
                            listOf(
                                AboutRootExpandableItemUiModel(
                                    nameResource = Res.string.about_notices,
                                    id = NOTICES_ITEM_ID,
                                    childrenList = dependencyUiModelList,
                                ),
                            ),
                    )
                }
            } catch (_: Exception) {
                // no op
            }
        }
    }
}

private const val NOTICES_ITEM_ID = "notices"
