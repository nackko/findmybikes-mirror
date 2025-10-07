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
import city.ludos.findmybikes.feature.aboutsheet.ui.AboutExpandableItemUiModel.AboutThanksItemUiModel.Eskerda
import city.ludos.findmybikes.feature.aboutsheet.ui.AboutExpandableItemUiModel.AboutThanksItemUiModel.Issa
import city.ludos.findmybikes.feature.aboutsheet.ui.AboutExpandableItemUiModel.AboutThanksItemUiModel.Julien
import city.ludos.findmybikes.feature.aboutsheet.ui.AboutExpandableItemUiModel.AboutThanksItemUiModel.Manue
import city.ludos.findmybikes.feature.aboutsheet.ui.AboutExpandableItemUiModel.AboutThanksItemUiModel.Testers
import city.ludos.findmybikes.feature.aboutsheet.ui.AboutExpandableItemUiModel.AboutThanksItemUiModel.Tim
import city.ludos.findmybikes.feature.aboutsheet.ui.toExpandableUiModelList
import findmybikes.composeapp.generated.resources.Res
import findmybikes.composeapp.generated.resources.about_cities
import findmybikes.composeapp.generated.resources.about_feedback
import findmybikes.composeapp.generated.resources.about_notices
import findmybikes.composeapp.generated.resources.about_privacy
import findmybikes.composeapp.generated.resources.about_review
import findmybikes.composeapp.generated.resources.about_source
import findmybikes.composeapp.generated.resources.about_thks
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
                                    nameResource = Res.string.about_thks,
                                    id = THANKS_ITEM_ID,
                                    childrenList = THANKS_LIST,
                                    websiteUrl = "",
                                ),
                                AboutRootExpandableItemUiModel(
                                    nameResource = Res.string.about_cities,
                                    id = CITIES_ITEM_ID,
                                    childrenList = emptyList(),
                                    websiteUrl = CITIES_ITEM_URL,
                                ),
                                AboutRootExpandableItemUiModel(
                                    nameResource = Res.string.about_privacy,
                                    id = PRIVACY_ITEM_ID,
                                    childrenList = emptyList(),
                                    websiteUrl = PRIVACY_ITEM_URL,
                                ),
                                AboutRootExpandableItemUiModel(
                                    nameResource = Res.string.about_notices,
                                    id = NOTICES_ITEM_ID,
                                    childrenList = dependencyUiModelList,
                                    websiteUrl = "",
                                ),
                                AboutRootExpandableItemUiModel(
                                    nameResource = Res.string.about_source,
                                    id = SOURCE_ITEM_ID,
                                    childrenList = emptyList(),
                                    websiteUrl = SOURCE_ITEM_URL,
                                ),
                                AboutRootExpandableItemUiModel(
                                    nameResource = Res.string.about_review,
                                    id = REVIEW_ITEM_ID,
                                    childrenList = emptyList(),
                                    websiteUrl = getReviewUrl(),
                                ),
                                AboutRootExpandableItemUiModel(
                                    nameResource = Res.string.about_feedback,
                                    id = FEEDBACK_ITEM_ID,
                                    childrenList = emptyList(),
                                    websiteUrl = FEEDBACK_ITEM_URL,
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

private const val THANKS_ITEM_ID = "thanks"
private const val CITIES_ITEM_ID = "cities"
private const val CITIES_ITEM_URL = "https://citybik.es"
private const val PRIVACY_ITEM_ID = "privacy"
private const val PRIVACY_ITEM_URL = "https://findmybikes.ludos.city/privacy"
private const val SOURCE_ITEM_ID = "source"
private const val SOURCE_ITEM_URL = "https://gitlab.ludos.city/nackko/findmybikes"
private const val REVIEW_ITEM_ID = "review"
private const val FEEDBACK_ITEM_ID = "feedback"
private const val FEEDBACK_ITEM_URL = "mailto:feedback@findmybikes.ludos.city"
private const val NOTICES_ITEM_ID = "notices"

private val THANKS_LIST =
    listOf(
        Eskerda(),
        Manue(),
        Tim(),
        Issa(),
        Julien(),
        Testers(),
    )

expect fun getReviewUrl(): String
