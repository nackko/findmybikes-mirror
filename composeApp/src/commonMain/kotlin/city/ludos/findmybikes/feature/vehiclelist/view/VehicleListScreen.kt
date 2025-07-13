/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 11, 2025 by nackko.
 */

package city.ludos.findmybikes.feature.vehiclelist.view

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeContentPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment.Companion.Center
import androidx.compose.ui.Alignment.Companion.CenterHorizontally
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.lifecycle.viewmodel.compose.viewModel
import city.ludos.findmybikes.core.annotation.KoverExclude
import city.ludos.findmybikes.core.design.theme.FindMyBikesTheme
import city.ludos.findmybikes.core.mobility.domain.usecase.GetMobilityNetworkStatusUseCase
import kotlinx.coroutines.flow.StateFlow
import org.jetbrains.compose.ui.tooling.preview.Preview
import org.koin.mp.KoinPlatform.getKoin

@KoverExclude
@Composable
internal fun VehicleListView(
    modifier: Modifier = Modifier,
    uiStateFlow: StateFlow<VehicleListUiState>? = null,
) {
    // 1) only use the supplied flow in tests, otherwise get the VM from Compose-MPP
    val flow =
        uiStateFlow ?: run {
            val viewModel: VehicleListViewModel =
                viewModel {
                    val useCase: GetMobilityNetworkStatusUseCase = getKoin().get()
                    VehicleListViewModel(getMobilityNetworkStatusUseCase = useCase)
                }
            viewModel.uiState
        }

    val uiState by flow.collectAsState()

    VehicleListScreen(
        isProgressIndicatorVisible = uiState.isProgressIndicatorVisible,
        mobilityNetworkStatusRawString = uiState.mobilityNetworkStatusRawString.orEmpty(),
        isErrorMessageVisible = uiState.isErrorMessageVisible,
        errorMessage = uiState.errorMessage,
        modifier =
            modifier
                .fillMaxSize(),
    )
}

@Composable
fun VehicleListScreen(
    isProgressIndicatorVisible: Boolean,
    isErrorMessageVisible: Boolean,
    errorMessage: String?,
    mobilityNetworkStatusRawString: String,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier,
        contentAlignment = Center,
    ) {
        Column(
            horizontalAlignment = CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier =
                Modifier
                    .safeContentPadding()
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState()),
        ) {
            when {
                isProgressIndicatorVisible ->
                    CircularProgressIndicator(
                        modifier =
                            Modifier
                                .testTag(tag = PROGRESS_TAG),
                    )
                isErrorMessageVisible ->
                    Text(
                        text = errorMessage.orEmpty(),
                        style = MaterialTheme.typography.titleLarge,
                        modifier =
                            Modifier
                                .testTag(tag = ERROR_TAG),
                    )
                else ->
                    Text(
                        text = mobilityNetworkStatusRawString,
                        style = MaterialTheme.typography.titleLarge,
                        modifier =
                            Modifier
                                .testTag(tag = CONTENT_TAG),
                    )
            }
        }
    }
}

@KoverExclude
@Preview
@Composable
private fun VehicleListScreenPreview() {
    FindMyBikesTheme {
        VehicleListScreen(
            isProgressIndicatorVisible = false,
            mobilityNetworkStatusRawString = "no vehicle",
            isErrorMessageVisible = false,
            errorMessage = "",
        )
    }
}

internal const val PROGRESS_TAG = "VehicleListScreen:Progress"
internal const val ERROR_TAG = "VehicleListScreen:Error"
internal const val CONTENT_TAG = "VehicleListScreen:Content"
