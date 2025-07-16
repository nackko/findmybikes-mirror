/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 13, 2025 by nackko.
 */

package city.ludos.findmybikes.feature.vehiclelist.ui

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment.Companion.Center
import androidx.compose.ui.Alignment.Companion.CenterHorizontally
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.lifecycle.viewmodel.compose.viewModel
import city.ludos.findmybikes.core.annotation.KoverExclude
import city.ludos.findmybikes.core.design.theme.Alpha
import city.ludos.findmybikes.core.design.theme.Colors
import city.ludos.findmybikes.core.design.theme.FindMyBikesTheme
import city.ludos.findmybikes.feature.vehiclelist.domain.usecase.AvailabilityCount
import city.ludos.findmybikes.feature.vehiclelist.domain.usecase.InverseOnSurface
import city.ludos.findmybikes.feature.vehiclelist.domain.usecase.IsDarkMode
import city.ludos.findmybikes.feature.vehiclelist.domain.usecase.IsSelected
import city.ludos.findmybikes.feature.vehiclelist.domain.usecase.OnSurface
import city.ludos.findmybikes.feature.vehiclelist.domain.usecase.RowStyling
import city.ludos.findmybikes.feature.vehiclelist.domain.usecase.Surface
import city.ludos.findmybikes.feature.vehiclelist.ui.component.StationId
import city.ludos.findmybikes.feature.vehiclelist.ui.component.StationList
import city.ludos.findmybikes.feature.vehiclelist.view.VehicleListUiEvent
import city.ludos.findmybikes.feature.vehiclelist.view.VehicleListViewModel
import com.mohamedrejeb.calf.permissions.ExperimentalPermissionsApi
import com.mohamedrejeb.calf.permissions.Permission.FineLocation
import com.mohamedrejeb.calf.permissions.PermissionStatus
import com.mohamedrejeb.calf.permissions.PermissionStatus.Granted
import com.mohamedrejeb.calf.permissions.isGranted
import com.mohamedrejeb.calf.permissions.isNotGranted
import com.mohamedrejeb.calf.permissions.rememberPermissionState
import findmybikes.composeapp.generated.resources.Res
import findmybikes.composeapp.generated.resources.location_permission_required
import findmybikes.composeapp.generated.resources.main_topbar_title
import findmybikes.composeapp.generated.resources.open_settings
import findmybikes.composeapp.generated.resources.unknown_error
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.ui.tooling.preview.Preview
import org.koin.mp.KoinPlatform.getKoin

@OptIn(ExperimentalPermissionsApi::class)
@KoverExclude
@Composable
internal fun VehicleListView(modifier: Modifier = Modifier) {
    val viewModel: VehicleListViewModel =
        viewModel {
            VehicleListViewModel(
                getMobilityNetworkStatusUseCase = getKoin().get(),
                getRowStylingUseCase = getKoin().get(),
                getLocationFlowUseCase = getKoin().get(),
            )
        }

    val uiState by viewModel.uiState.collectAsState()

    val permissionState = rememberPermissionState(permission = FineLocation)

    with(uiState) {
        VehicleListScreen(
            isProgressIndicatorVisible = isProgressIndicatorVisible,
            stationList = mobilityNetworkStationList,
            isErrorMessageVisible = isErrorMessageVisible,
            isRefreshing = isRefreshing,
            isSystemInDarkTheme = isSystemInDarkTheme(),
            isNaughtyButtonVisible = isNaughtyButtonVisible,
            errorMessage = errorMessage,
            selectedStationId = selectedStationId.orEmpty(),
            onRowClick = viewModel::onRowClick,
            getRowStyling = viewModel::getRowStyling,
            onPullToRefresh = viewModel::onPullToRefresh,
            onPermissionGranted = viewModel::onLocationPermissionGranted,
            onPermissionNotGranted = viewModel::onLocationPermissionNotGranted,
            onPermissionDenied = viewModel::onLocationPermissionDenied,
            onNaughtyButtonClick = viewModel::onNaughtyButtonClick,
            permissionStatus = permissionState.status,
            uiEventFlow = viewModel.uiEventChannel,
            launchLocationPermissionRequest = { permissionState.launchPermissionRequest() },
            openAppSettings = { permissionState.openAppSettings() },
            modifier =
                modifier
                    .fillMaxSize(),
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalPermissionsApi::class)
@Composable
internal fun VehicleListScreen(
    isProgressIndicatorVisible: Boolean,
    isErrorMessageVisible: Boolean,
    isSystemInDarkTheme: Boolean,
    isRefreshing: Boolean,
    isNaughtyButtonVisible: Boolean,
    errorMessage: String?,
    stationList: List<StationUiModel>,
    selectedStationId: String,
    getRowStyling: (
        AvailabilityCount,
        IsSelected,
        IsDarkMode,
        Surface,
        OnSurface,
        InverseOnSurface,
    ) -> RowStyling,
    permissionStatus: PermissionStatus,
    uiEventFlow: Flow<VehicleListUiEvent>,
    onPermissionGranted: () -> Unit,
    onPermissionNotGranted: () -> Unit,
    onPermissionDenied: () -> Unit,
    onNaughtyButtonClick: () -> Unit,
    onPullToRefresh: () -> Unit,
    onRowClick: (StationId) -> Unit,
    launchLocationPermissionRequest: () -> Unit,
    openAppSettings: () -> Unit,
    modifier: Modifier = Modifier,
) {
    LaunchedEffect(permissionStatus) {
        when {
            permissionStatus.isNotGranted -> onPermissionNotGranted()
            permissionStatus is PermissionStatus.Denied -> onPermissionDenied()
            permissionStatus.isGranted -> onPermissionGranted()
        }
    }

    LaunchedEffect(uiEventFlow) {
        uiEventFlow.collect { event ->
            when (event) {
                VehicleListUiEvent.LaunchLocationPermissionRequest -> launchLocationPermissionRequest()
                VehicleListUiEvent.OpenAppSettings -> openAppSettings()
            }
        }
    }

    Scaffold(
        modifier =
            modifier
                .testTag(tag = SCAFFOLD_TAG),
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = stringResource(resource = Res.string.main_topbar_title),
                        color = Colors.onPrimaryLight,
                    )
                },
                colors =
                    TopAppBarDefaults.topAppBarColors(
                        containerColor = Colors.primaryLight,
                    ),
                modifier =
                    Modifier
                        .testTag(tag = TOP_APP_BAR_TAG),
            )
        },
    ) { paddingValues ->
        Box(
            modifier =
                Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
            contentAlignment = Center,
        ) {
            Column(
                horizontalAlignment = CenterHorizontally,
                verticalArrangement = Arrangement.Center,
                modifier =
                    Modifier
                        .fillMaxSize(),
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
                            text = errorMessage ?: stringResource(resource = Res.string.unknown_error),
                            style = MaterialTheme.typography.titleLarge,
                            modifier =
                                Modifier
                                    .testTag(tag = ERROR_TAG),
                        )
                    isNaughtyButtonVisible -> {
                        Text(
                            text = stringResource(resource = Res.string.location_permission_required),
                        )
                        OutlinedButton(
                            onClick = onNaughtyButtonClick,
                            content = {
                                Text(
                                    text = stringResource(resource = Res.string.open_settings),
                                )
                            },
                            modifier =
                                Modifier
                                    .testTag(tag = NAUGHTY_BUTTON_TAG),
                        )
                    }
                    else ->
                        StationList(
                            stationList = stationList,
                            selectedStationId = selectedStationId,
                            getRowStyling = getRowStyling,
                            onRowClick = onRowClick,
                            isRefreshing = isRefreshing,
                            isSystemInDarkTheme = isSystemInDarkTheme,
                            onPullToRefresh = onPullToRefresh,
                            modifier =
                                Modifier
                                    .testTag(tag = STATION_LIST_TAG),
                        )
                }
            }
        }
    }
}

@OptIn(ExperimentalPermissionsApi::class)
@KoverExclude
@Preview
@Composable
private fun VehicleListScreenPreview() {
    FindMyBikesTheme {
        VehicleListScreen(
            isProgressIndicatorVisible = false,
            isErrorMessageVisible = false,
            errorMessage = "",
            stationList = emptyList(),
            selectedStationId = "id1",
            onRowClick = {},
            isRefreshing = false,
            isNaughtyButtonVisible = false,
            onPullToRefresh = {},
            isSystemInDarkTheme = false,
            onPermissionGranted = {},
            onPermissionNotGranted = {},
            onPermissionDenied = {},
            onNaughtyButtonClick = {},
            launchLocationPermissionRequest = {},
            openAppSettings = {},
            permissionStatus = Granted,
            uiEventFlow = flowOf(VehicleListUiEvent.LaunchLocationPermissionRequest),
            getRowStyling = { _, _, _, _, _, _ ->
                RowStyling(
                    backgroundColor = Colors.selectedRowBackgroundRed,
                    textColor = Colors.primaryLight,
                    durationAlpha = Alpha.OPAQUE,
                    nameAlpha = Alpha.OPAQUE,
                    availabilityAlpha = Alpha.OPAQUE,
                )
            },
        )
    }
}

internal const val PROGRESS_TAG = "VehicleListScreen:Progress"
internal const val ERROR_TAG = "VehicleListScreen:Error"
internal const val SCAFFOLD_TAG = "VehicleListScreen:Scaffold"
internal const val TOP_APP_BAR_TAG = "VehicleListScreen:TopAppBar"
internal const val STATION_LIST_TAG = "VehicleListScreen:StationList"
internal const val NAUGHTY_BUTTON_TAG = "VehicleListScreen:NaughtyButton"
