/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on October 06, 2025 by nackko.
 */

package city.ludos.findmybikes.feature.aboutsheet.view

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import city.ludos.findmybikes.core.appstate.domain.usecase.GetApache2LicenseUseCase
import city.ludos.findmybikes.core.appstate.domain.usecase.GetDependencyListUseCase
import city.ludos.findmybikes.core.appstate.domain.usecase.GetOdblLicenseUseCase
import city.ludos.findmybikes.feature.aboutsheet.ui.AboutExpandableItemUiModel.AboutDependencyLeafItemUiModel
import city.ludos.findmybikes.feature.aboutsheet.ui.AboutExpandableItemUiModel.AboutDependencyRootItemUiModel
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
    private val getOdblLicenseUseCase: GetOdblLicenseUseCase,
    private val getApache2LicenseUseCase: GetApache2LicenseUseCase,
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
                val noticesUiModelList =
                    getMapLibreNoticesList() +
                        getPictogrammersLicenseList() +
                        getDependencyListUseCase().toExpandableUiModelList()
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
                                    childrenList = noticesUiModelList,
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

    private suspend fun getMapLibreNoticesList() =
        listOf(
            AboutDependencyRootItemUiModel(
                id = MAPLIBRE_NOTICES_ID,
                dependencyName = MAPLIBRE_NOTICES_NAME,
                description = getMapLibreNoticesDescription(),
                childrenList =
                    listOf(
                        AboutDependencyLeafItemUiModel(
                            id = MAPLIBRE_NOTICES_MAPTILER_ID,
                            artifactName = "MapTiler",
                            artifactVersion = "",
                            websiteUrl = MAPLIBRE_NOTICES_MAPTILER_URL,
                            copyright = MAPLIBRE_NOTICES_MAPTILER_COPYRIGHT,
                            licenseMap = emptyMap(),
                        ),
                        AboutDependencyLeafItemUiModel(
                            id = MAPLIBRE_NOTICES_OPENSTREETMAP_ID,
                            artifactName = "OpenStreetMap",
                            artifactVersion = "",
                            websiteUrl = MAPLIBRE_NOTICES_OPENSTREETMAP_URL,
                            copyright = MAPLIBRE_NOTICES_OPENSTREETMAP_COPYRIGHT,
                            licenseMap = mapOf(OBDL_LICENSE_NAME to getOdblLicenseUseCase()),
                        ),
                    ),
            ),
        )

    private suspend fun getPictogrammersLicenseList() =
        listOf(
            AboutDependencyRootItemUiModel(
                id = MATERIAL_DESIGN_ICON_NOTICE_ID,
                dependencyName = MATERIAL_DESIGN_ICON_NOTICE_NAME,
                description = MATERIAL_DESIGN_ICON_NOTICE_DESCRIPTION,
                childrenList =
                    listOf(
                        AboutDependencyLeafItemUiModel(
                            id = MATERIAL_DESIGN_ICON_NOTICE_BICYCLE_ID,
                            artifactName = "Bicycle",
                            artifactVersion = "",
                            websiteUrl = MATERIAL_DESIGN_ICON_NOTICE_BICYCLE_URL,
                            copyright = MATERIAL_DESIGN_ICON_NOTICE_BICYCLE_COPYRIGHT,
                            licenseMap = mapOf(APACHE2_LICENSE_NAME to getApache2LicenseUseCase()),
                        ),
                        AboutDependencyLeafItemUiModel(
                            id = MATERIAL_DESIGN_ICON_NOTICE_ARROW_DOWN_ID,
                            artifactName = "Arrow Down",
                            artifactVersion = "",
                            websiteUrl = MATERIAL_DESIGN_ICON_NOTICE_ARROW_DOWN_URL,
                            copyright = MATERIAL_DESIGN_ICON_NOTICE_ARROW_DOWN_COPYRIGHT,
                            licenseMap = mapOf(APACHE2_LICENSE_NAME to getApache2LicenseUseCase()),
                        ),
                        AboutDependencyLeafItemUiModel(
                            id = MATERIAL_DESIGN_ICON_NOTICE_ARROW_UP_DOWN_ID,
                            artifactName = "Arrow Up Down",
                            artifactVersion = "",
                            websiteUrl = MATERIAL_DESIGN_ICON_NOTICE_ARROW_UP_DOWN_URL,
                            copyright = MATERIAL_DESIGN_ICON_NOTICE_ARROW_UP_DOWN_COPYRIGHT,
                            licenseMap = mapOf(APACHE2_LICENSE_NAME to getApache2LicenseUseCase()),
                        ),
                    ),
            ),
        )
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

private const val MAPLIBRE_NOTICES_ID = "MapLibreNotices"
private const val MAPLIBRE_NOTICES_MAPTILER_ID = "MapTiler"
private const val MAPLIBRE_NOTICES_MAPTILER_URL = "https://maptiler.com/copyright"
private const val MAPLIBRE_NOTICES_MAPTILER_COPYRIGHT = "© MapTiler"
private const val MAPLIBRE_NOTICES_OPENSTREETMAP_ID = "OpenStreetMap Contributors"
private const val MAPLIBRE_NOTICES_OPENSTREETMAP_URL = "https://openstreetmap.org/copyright"
private const val MAPLIBRE_NOTICES_OPENSTREETMAP_COPYRIGHT = "© OpenStreetMap Contributors"
private const val MAPLIBRE_NOTICES_NAME = "MapLibre"
private const val OBDL_LICENSE_NAME = "ODbL 1.0"
private const val APACHE2_LICENSE_NAME = "Apache 2.0"

private const val MATERIAL_DESIGN_ICON_NOTICE_ID = "MaterialDesignIcon"
private const val MATERIAL_DESIGN_ICON_NOTICE_NAME = "Material Design Icons"
private const val MATERIAL_DESIGN_ICON_NOTICE_DESCRIPTION = "Material Design Icons from Pictogrammers"
private const val MATERIAL_DESIGN_ICON_NOTICE_BICYCLE_ID = "MaterialDesignIconBicycle"
private const val MATERIAL_DESIGN_ICON_NOTICE_BICYCLE_URL = "https://pictogrammers.com/library/mdi/icon/bicycle/"
private const val MATERIAL_DESIGN_ICON_NOTICE_BICYCLE_COPYRIGHT = "© François Risoud"

private const val MATERIAL_DESIGN_ICON_NOTICE_ARROW_DOWN_ID = "MaterialDesignIconArrowDown"
private const val MATERIAL_DESIGN_ICON_NOTICE_ARROW_DOWN_URL = "https://pictogrammers.com/library/mdi/icon/arrow-down-bold/"
private const val MATERIAL_DESIGN_ICON_NOTICE_ARROW_DOWN_COPYRIGHT = "© Austin Andrews"

private const val MATERIAL_DESIGN_ICON_NOTICE_ARROW_UP_DOWN_ID = "MaterialDesignIconArrowUpDown"
private const val MATERIAL_DESIGN_ICON_NOTICE_ARROW_UP_DOWN_URL = "https://pictogrammers.com/library/mdi/icon/arrow-up-down-bold/"
private const val MATERIAL_DESIGN_ICON_NOTICE_ARROW_UP_DOWN_COPYRIGHT = "© Austin Andrews"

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

expect fun getMapLibreNoticesDescription(): String
