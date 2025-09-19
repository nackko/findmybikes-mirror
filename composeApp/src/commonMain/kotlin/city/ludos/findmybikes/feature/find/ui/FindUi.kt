/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 17, 2025 by nackko.
 */

package city.ludos.findmybikes.feature.find.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.BottomSheetScaffold
import androidx.compose.material3.BottomSheetScaffoldState
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SheetValue
import androidx.compose.material3.rememberBottomSheetScaffoldState
import androidx.compose.material3.rememberStandardBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment.Companion.TopCenter
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.viewmodel.compose.viewModel
import city.ludos.findmybikes.core.annotation.KoverExclude
import city.ludos.findmybikes.core.design.layout.Padding.Small
import city.ludos.findmybikes.core.domain.appstate.entity.TabSelection
import city.ludos.findmybikes.core.domain.appstate.entity.TabSelection.DESTINATION
import city.ludos.findmybikes.feature.destinationsheet.ui.DestinationSheetView
import city.ludos.findmybikes.feature.destinationsheet.ui.component.FavoriteId
import city.ludos.findmybikes.feature.destinationsheet.ui.component.SearchResultId
import city.ludos.findmybikes.feature.find.ui.component.FindContent
import city.ludos.findmybikes.feature.find.ui.component.FindErrorText
import city.ludos.findmybikes.feature.find.ui.component.FindFavoriteListDiscardButton
import city.ludos.findmybikes.feature.find.ui.component.FindFavoriteListEditButton
import city.ludos.findmybikes.feature.find.ui.component.FindFavoriteListSaveButton
import city.ludos.findmybikes.feature.find.ui.component.FindNaughtyButton
import city.ludos.findmybikes.feature.find.ui.component.FindTopAppBar
import city.ludos.findmybikes.feature.find.ui.component.StatusText
import city.ludos.findmybikes.feature.find.view.FindUiEvent
import city.ludos.findmybikes.feature.find.view.FindUiEvent.ExpandBottomSheet
import city.ludos.findmybikes.feature.find.view.FindUiEvent.HideBottomSheet
import city.ludos.findmybikes.feature.find.view.FindUiEvent.LaunchLocationPermissionRequest
import city.ludos.findmybikes.feature.find.view.FindUiEvent.OpenAppSettings
import city.ludos.findmybikes.feature.find.view.FindViewModel
import city.ludos.findmybikes.feature.originlist.ui.ERROR_TAG
import city.ludos.findmybikes.feature.originlist.ui.PROGRESS_TAG
import com.mohamedrejeb.calf.permissions.ExperimentalPermissionsApi
import com.mohamedrejeb.calf.permissions.Permission.FineLocation
import com.mohamedrejeb.calf.permissions.PermissionStatus
import com.mohamedrejeb.calf.permissions.isGranted
import com.mohamedrejeb.calf.permissions.isNotGranted
import com.mohamedrejeb.calf.permissions.rememberPermissionState
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch
import org.koin.mp.KoinPlatform.getKoin

@OptIn(ExperimentalPermissionsApi::class, ExperimentalMaterial3Api::class)
@KoverExclude
@Composable
internal fun FindView(modifier: Modifier = Modifier) {
    val viewModel: FindViewModel =
        viewModel {
            FindViewModel(
                startUserLocationUpdateUseCase = getKoin().get(),
                getUserOriginFlowUseCase = getKoin().get(),
                loadNearestMobilityNetworkStatusUseCase = getKoin().get(),
                setTabSelectionUseCase = getKoin().get(),
                autoSelectTripOriginStationUseCase = getKoin().get(),
                setOptimalTripUseCase = getKoin().get(),
                clearTripUseCase = getKoin().get(),
                getTabSelectionFlowUseCase = getKoin().get(),
                getTripDestinationUseCase = getKoin().get(),
                setTripDestinationUseCase = getKoin().get(),
                getSearchResultFlowUseCase = getKoin().get(),
                getCurrentMobilityNetworkDetailsFlowUseCase = getKoin().get(),
                getMobilityNetworkStationListAgeDurationUseCase = getKoin().get(),
                isMobilityNetworkStatusOutdatedUseCase = getKoin().get(),
                getMobilityNetworkStationListLastUpdatedInstantUseCase = getKoin().get(),
                isCityBikEsRequestInFlightUseCase = getKoin().get(),
                addFavoriteUseCase = getKoin().get(),
                isFavoriteDestinationFlowUseCase = getKoin().get(),
                getFavoriteListUseCase = getKoin().get(),
                destinationSheetVisibilityUseCase = getKoin().get(),
                updateDestinationSheetVisibilityUseCase = getKoin().get(),
                isFavoriteListInEditModeUseCase = getKoin().get(),
                setIsFavoriteListInEditModeUseCase = getKoin().get(),
                getEditingFavoriteIdUseCase = getKoin().get(),
                hasPendingFavoriteChangesUseCase = getKoin().get(),
                savePendingFavoriteChangesUseCase = getKoin().get(),
                discardPendingFavoriteChangesUseCase = getKoin().get(),
                refreshMobilityNetworkStatusUseCase = getKoin().get(),
                getCurrentMobilityNetworkIdUseCase = getKoin().get(),
            )
        }
    val scope = rememberCoroutineScope()

    val uiState by viewModel.uiState.collectAsState()

    val permissionState = rememberPermissionState(permission = FineLocation)

    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner, permissionState) {
        val observer =
            LifecycleEventObserver { _, event ->
                if (event == Lifecycle.Event.ON_RESUME) {
                    permissionState.launchPermissionRequest() // todo: FMB-191 -- via viewmodel call
                    viewModel.onResume()
                }
            }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current

    val bottomSheetState =
        rememberBottomSheetScaffoldState(
            bottomSheetState =
                rememberStandardBottomSheetState(
                    initialValue = SheetValue.Hidden,
                    skipHiddenState = false,
                ),
        )

    LaunchedEffect(bottomSheetState.bottomSheetState.currentValue) {
        when (bottomSheetState.bottomSheetState.currentValue) {
            SheetValue.Expanded -> viewModel.onDestinationSheetDidExpand()
            SheetValue.PartiallyExpanded -> {
                focusManager.clearFocus()
                keyboardController?.hide()
                viewModel.onDestinationSheetDidHide()
            }
            SheetValue.Hidden -> { /* no op */ }
        }
    }

    FindUi(
        permissionStatus = permissionState.status,
        titleMobilityNetworkName = uiState.topBarTitleMobilityNetworkName,
        subtitleCity = uiState.topBarSubtitleCity,
        subtitleCountry = uiState.topBarSubtitleCountry,
        statusBarText = uiState.statusBarText,
        statusBarBackgroundColor = uiState.statusBarBackgroundColor,
        isProgressIndicatorVisible = uiState.isProgressIndicatorVisible,
        isErrorMessageVisible = uiState.isErrorMessageVisible,
        errorMessage = uiState.errorMessage,
        isNaughtyButtonVisible = uiState.isNaughtyButtonVisible,
        onNaughtyButtonClick = viewModel::onNaughtyButtonClick,
        isDestinationSheetSwipeEnabled = uiState.isDestinationSheetSwipeEnabled,
        isClearFloatingActionButtonVisible = uiState.isClearFloatingActionButtonVisible,
        isAddToFavoriteFloatingActionButtonVisible = uiState.isAddFavoriteFloatingActionButtonVisible,
        isEditFavoriteListFloatingActionButtonVisible = uiState.isEditFavoriteListFabVisible,
        isFavoriteListSaveFabVisible = uiState.isFavoriteListSaveFabVisible,
        isFavoriteListDiscardFabVisible = uiState.isFavoriteListDiscardFabVisible,
        isTripRecapVisible = uiState.isTripRecapVisible,
        isTripOriginRecapVisible = uiState.isTripOriginRecapVisible,
        onClearButtonClick = viewModel::onClearButtonClick,
        onEditFavoriteListFloatingActionButtonClick = viewModel::onEditFavoriteListButtonClick,
        onSavePendingFavoriteChangesClick = viewModel::onSaveFavoriteListPendingChangesClick,
        onDiscardPendingFavoriteChangesClick = viewModel::onDiscardFavoriteListPendingChangesClick,
        onAddFavoriteButtonClick = viewModel::onAddFavoriteButtonClick,
        onPermissionGranted = viewModel::onLocationPermissionGranted,
        onPermissionDenied = viewModel::onLocationPermissionDenied,
        onPermissionNotGranted = viewModel::onLocationPermissionNotGranted,
        uiEventFlow = viewModel.uiEventChannel,
        launchLocationPermissionRequest = { permissionState.launchPermissionRequest() },
        openAppSettings = { permissionState.openAppSettings() },
        onTabSelected = viewModel::onPageSelected,
        onSearchResultClick = viewModel::onSearchResultClick,
        onFavoriteClick = viewModel::onFavoriteClick,
        onSheetFullscreenChange = viewModel::onDestinationSheetFullscreenChange,
        bottomSheetState = bottomSheetState,
        hideBottomSheet = {
            focusManager.clearFocus()
            keyboardController?.hide()
            scope.launch { bottomSheetState.bottomSheetState.hide() }
        },
        expandBottomSheet = { scope.launch { bottomSheetState.bottomSheetState.expand() } },
        modifier = modifier,
    )
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalPermissionsApi::class)
@Composable
internal fun FindUi(
    titleMobilityNetworkName: String?,
    subtitleCity: String?,
    subtitleCountry: String?,
    statusBarText: StatusText?,
    statusBarBackgroundColor: Color,
    isProgressIndicatorVisible: Boolean,
    isClearFloatingActionButtonVisible: Boolean,
    isAddToFavoriteFloatingActionButtonVisible: Boolean,
    isEditFavoriteListFloatingActionButtonVisible: Boolean,
    onEditFavoriteListFloatingActionButtonClick: () -> Unit,
    onSavePendingFavoriteChangesClick: () -> Unit,
    onDiscardPendingFavoriteChangesClick: () -> Unit,
    isFavoriteListSaveFabVisible: Boolean,
    isFavoriteListDiscardFabVisible: Boolean,
    onClearButtonClick: () -> Unit,
    onAddFavoriteButtonClick: () -> Unit,
    isErrorMessageVisible: Boolean,
    errorMessage: String?,
    isDestinationSheetSwipeEnabled: Boolean,
    isNaughtyButtonVisible: Boolean,
    isTripRecapVisible: Boolean,
    isTripOriginRecapVisible: Boolean,
    onNaughtyButtonClick: () -> Unit,
    permissionStatus: PermissionStatus,
    onPermissionGranted: () -> Unit,
    onPermissionNotGranted: () -> Unit,
    onPermissionDenied: () -> Unit,
    uiEventFlow: Flow<FindUiEvent>,
    launchLocationPermissionRequest: () -> Unit,
    openAppSettings: () -> Unit,
    hideBottomSheet: () -> Unit,
    expandBottomSheet: () -> Unit,
    bottomSheetState: BottomSheetScaffoldState,
    onTabSelected: (TabSelection) -> Unit,
    onSearchResultClick: (SearchResultId) -> Unit,
    onFavoriteClick: (FavoriteId) -> Unit,
    onSheetFullscreenChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    LaunchedEffect(permissionStatus) {
        when {
            permissionStatus.isNotGranted -> onPermissionNotGranted()
            permissionStatus is PermissionStatus.Denied -> onPermissionDenied()
            permissionStatus.isGranted -> onPermissionGranted()
        }
    }

    var currentTabSelection by remember { mutableStateOf(DESTINATION) }

    LaunchedEffect(uiEventFlow) {
        uiEventFlow.collect { event ->
            when (event) {
                LaunchLocationPermissionRequest -> launchLocationPermissionRequest()
                OpenAppSettings -> openAppSettings()
                HideBottomSheet -> hideBottomSheet()
                ExpandBottomSheet -> expandBottomSheet()
                is FindUiEvent.SetPagerSelection -> currentTabSelection = event.selection
            }
        }
    }

    val density = LocalDensity.current
    val isKeyboardOnScreen = WindowInsets.ime.getBottom(density) > 0

    Scaffold(
        floatingActionButton = {
            Column {
                FindFavoriteListSaveButton(
                    isVisible = isFavoriteListSaveFabVisible,
                    onclick = onSavePendingFavoriteChangesClick,
                )
                Spacer(
                    modifier =
                        Modifier
                            .height(Small.L),
                )
                Box {
                    FindFavoriteListDiscardButton(
                        isVisible = isFavoriteListDiscardFabVisible,
                        onclick = onDiscardPendingFavoriteChangesClick,
                    )
                    FindFavoriteListEditButton(
                        isVisible = isEditFavoriteListFloatingActionButtonVisible,
                        onclick = onEditFavoriteListFloatingActionButtonClick,
                    )
                }
            }
        },
        modifier = modifier,
    ) {
        BottomSheetScaffold(
            modifier =
                Modifier
                    .testTag(tag = SCAFFOLD_TAG)
                    .fillMaxSize(),
            scaffoldState = bottomSheetState,
            topBar = {
                FindTopAppBar(
                    titleMobilityNetworkName = titleMobilityNetworkName,
                    subtitleCity = subtitleCity,
                    subtitleCountry = subtitleCountry,
                    modifier =
                        Modifier
                            .testTag(tag = TOP_APP_BAR_TAG),
                )
            },
            sheetPeekHeight = 0.dp,
            sheetSwipeEnabled = isDestinationSheetSwipeEnabled,
            sheetContainerColor = MaterialTheme.colorScheme.inverseSurface,
            sheetContent = {
                DestinationSheetView(
                    onSearchResultClick = onSearchResultClick,
                    onFavoriteClick = onFavoriteClick,
                    onSheetFullscreenChange = onSheetFullscreenChange,
                    isKeyboardOnScreen = isKeyboardOnScreen,
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .fillMaxHeight(
                                fraction =
                                    if (isKeyboardOnScreen) {
                                        SHEET_HEIGHT_SCREEN_PERCENTS_KEYBOARD_VISIBLE
                                    } else {
                                        SHEET_HEIGHT_SCREEN_PERCENTS
                                    },
                            ),
                )
            },
        ) { paddingValues ->
            Box(
                modifier =
                    Modifier
                        .fillMaxSize()
                        .padding(paddingValues),
                contentAlignment = TopCenter,
            ) {
                when {
                    isProgressIndicatorVisible -> // component -- unused for now see FMB-62
                        CircularProgressIndicator(
                            modifier =
                                Modifier
                                    .testTag(tag = PROGRESS_TAG),
                        )

                    isErrorMessageVisible ->
                        FindErrorText(
                            message = errorMessage,
                            modifier =
                                Modifier
                                    .testTag(tag = ERROR_TAG),
                        )

                    isNaughtyButtonVisible -> {
                        FindNaughtyButton(
                            onClick = onNaughtyButtonClick,
                            modifier =
                                Modifier
                                    .testTag(tag = NAUGHTY_BUTTON_TAG),
                        )
                    }

                    else -> {
                        FindContent(
                            onTabSelected = { newTab ->
                                currentTabSelection = newTab
                                onTabSelected(newTab)
                            },
                            currentTabSelection = currentTabSelection,
                            onClearButtonClick = onClearButtonClick,
                            onAddFavoriteButtonClick = onAddFavoriteButtonClick,
                            isClearFloatingActionButtonVisible = isClearFloatingActionButtonVisible,
                            isAddToFavoriteFloatingActionButtonVisible = isAddToFavoriteFloatingActionButtonVisible,
                            isTripRecapVisible = isTripRecapVisible,
                            isTripOriginRecapVisible = isTripOriginRecapVisible,
                            statusBarText = statusBarText,
                            statusBarBackgroundColor = statusBarBackgroundColor,
                            modifier =
                                Modifier
                                    .fillMaxSize(),
                        )
                    }
                }
            }
        }
    }
}

internal const val NAUGHTY_BUTTON_TAG = "FindUi:NaughtyButton"
internal const val SCAFFOLD_TAG = "FindUi:Scaffold"
internal const val TOP_APP_BAR_TAG = "FindUi:TopAppBar"

private const val SHEET_HEIGHT_SCREEN_PERCENTS = 0.72f

expect val SHEET_HEIGHT_SCREEN_PERCENTS_KEYBOARD_VISIBLE: Float
