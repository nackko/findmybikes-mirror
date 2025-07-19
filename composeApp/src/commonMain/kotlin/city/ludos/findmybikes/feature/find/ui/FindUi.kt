/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 17, 2025 by nackko.
 */

package city.ludos.findmybikes.feature.find.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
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
import city.ludos.findmybikes.core.design.theme.Colors
import city.ludos.findmybikes.feature.find.ui.component.FindHorizontalPager
import city.ludos.findmybikes.feature.find.view.FindUiEvent
import city.ludos.findmybikes.feature.find.view.FindViewModel
import city.ludos.findmybikes.feature.originlist.ui.ERROR_TAG
import city.ludos.findmybikes.feature.originlist.ui.PROGRESS_TAG
import com.mohamedrejeb.calf.permissions.ExperimentalPermissionsApi
import com.mohamedrejeb.calf.permissions.Permission.FineLocation
import com.mohamedrejeb.calf.permissions.PermissionStatus
import com.mohamedrejeb.calf.permissions.isGranted
import com.mohamedrejeb.calf.permissions.isNotGranted
import com.mohamedrejeb.calf.permissions.rememberPermissionState
import findmybikes.composeapp.generated.resources.Res
import findmybikes.composeapp.generated.resources.location_permission_required
import findmybikes.composeapp.generated.resources.main_topbar_title
import findmybikes.composeapp.generated.resources.open_settings
import findmybikes.composeapp.generated.resources.unknown_error
import kotlinx.coroutines.flow.Flow
import org.jetbrains.compose.resources.stringResource
import org.koin.mp.KoinPlatform.getKoin

@OptIn(ExperimentalPermissionsApi::class)
@KoverExclude
@Composable
internal fun FindView(modifier: Modifier = Modifier) {
    val viewModel: FindViewModel =
        viewModel {
            FindViewModel(
                startLocationUpdateUseCase = getKoin().get(),
                getLocationFlowUseCase = getKoin().get(),
            )
        }

    val uiState by viewModel.uiState.collectAsState()

    val permissionState = rememberPermissionState(permission = FineLocation)

    FindUi(
        permissionStatus = permissionState.status,
        isProgressIndicatorVisible = uiState.isProgressIndicatorVisible,
        isErrorMessageVisible = uiState.isErrorMessageVisible,
        errorMessage = uiState.errorMessage,
        isNaughtyButtonVisible = uiState.isNaughtyButtonVisible,
        onNaughtyButtonClick = viewModel::onNaughtyButtonClick,
        onPermissionGranted = viewModel::onLocationPermissionGranted,
        onPermissionDenied = viewModel::onLocationPermissionDenied,
        onPermissionNotGranted = viewModel::onLocationPermissionNotGranted,
        uiEventFlow = viewModel.uiEventChannel,
        launchLocationPermissionRequest = { permissionState.launchPermissionRequest() },
        openAppSettings = { permissionState.openAppSettings() },
        modifier = modifier,
    )
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalPermissionsApi::class)
@Composable
internal fun FindUi(
    isProgressIndicatorVisible: Boolean,
    isErrorMessageVisible: Boolean,
    errorMessage: String?,
    isNaughtyButtonVisible: Boolean,
    onNaughtyButtonClick: () -> Unit,
    permissionStatus: PermissionStatus,
    onPermissionGranted: () -> Unit,
    onPermissionNotGranted: () -> Unit,
    onPermissionDenied: () -> Unit,
    uiEventFlow: Flow<FindUiEvent>,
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
                FindUiEvent.LaunchLocationPermissionRequest -> launchLocationPermissionRequest()
                FindUiEvent.OpenAppSettings -> openAppSettings()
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
            when {
                isProgressIndicatorVisible -> // component -- unused for now see FMB-62
                    CircularProgressIndicator(
                        modifier =
                            Modifier
                                .testTag(tag = PROGRESS_TAG),
                    )
                isErrorMessageVisible ->
                    Text( // component
                        text = errorMessage ?: stringResource(resource = Res.string.unknown_error),
                        style = MaterialTheme.typography.titleLarge,
                        modifier =
                            Modifier
                                .testTag(tag = ERROR_TAG),
                    )
                isNaughtyButtonVisible -> { // component
                    Column(
                        horizontalAlignment = CenterHorizontally,
                    ) {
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
                }
                else -> {
                    Column {
                        FindHorizontalPager(
                            modifier = Modifier.weight(1f),
                        )

                        Box(
                            modifier =
                                Modifier
                                    .testTag(tag = MAP_TAG)
                                    .weight(1f)
                                    .fillMaxWidth(),
                            contentAlignment = Center,
                        ) {
                            Text(
                                text = "Coming soon",
                                style = MaterialTheme.typography.titleLarge,
                            )
                        }
                    }
                }
            }
        }
    }
}

internal const val NAUGHTY_BUTTON_TAG = "FindUi:NaughtyButton"
internal const val SCAFFOLD_TAG = "FindUi:Scaffold"
internal const val TOP_APP_BAR_TAG = "FindUi:TopAppBar"
internal const val MAP_TAG = "FindUi:Map"
