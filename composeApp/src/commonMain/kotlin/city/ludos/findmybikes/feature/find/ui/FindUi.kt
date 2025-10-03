/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 17, 2025 by nackko.
 */

package city.ludos.findmybikes.feature.find.ui

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.BottomSheetScaffold
import androidx.compose.material3.BottomSheetScaffoldState
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SheetState
import androidx.compose.material3.SheetValue.Expanded
import androidx.compose.material3.SheetValue.Hidden
import androidx.compose.material3.SheetValue.PartiallyExpanded
import androidx.compose.material3.Text
import androidx.compose.material3.rememberBottomSheetScaffoldState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.rememberStandardBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment.Companion.Center
import androidx.compose.ui.Alignment.Companion.TopCenter
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.backhandler.BackHandler
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.viewmodel.compose.viewModel
import city.ludos.findmybikes.core.annotation.KoverExclude
import city.ludos.findmybikes.core.design.layout.Padding.Small
import city.ludos.findmybikes.core.design.layout.Size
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
import city.ludos.findmybikes.feature.find.view.FindUiEvent.PartialExpandBottomSheet
import city.ludos.findmybikes.feature.find.view.FindUiEvent.PartiallyExpandInfoSheet
import city.ludos.findmybikes.feature.find.view.FindUiEvent.SetPagerSelection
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
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.launch
import org.koin.mp.KoinPlatform.getKoin

@OptIn(ExperimentalPermissionsApi::class, ExperimentalMaterial3Api::class, ExperimentalComposeUiApi::class)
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
                getOptimalTripUseCase = getKoin().get(),
                clearTripUseCase = getKoin().get(),
                getTabSelectionFlowUseCase = getKoin().get(),
                getTripDestinationUseCase = getKoin().get(),
                setTripDestinationUseCase = getKoin().get(),
                getSearchStateFlowUseCase = getKoin().get(),
                getCurrentMobilityNetworkDetailsFlowUseCase = getKoin().get(),
                getMobilityNetworkStationListAgeDurationUseCase = getKoin().get(),
                isMobilityNetworkStatusOutdatedUseCase = getKoin().get(),
                getMobilityNetworkStationListLastUpdatedInstantUseCase = getKoin().get(),
                isCityBikEsRequestInFlightUseCase = getKoin().get(),
                isFavoriteDestinationFlowUseCase = getKoin().get(),
                getFavoriteListUseCase = getKoin().get(),
                isFavoriteListInEditModeUseCase = getKoin().get(),
                setIsFavoriteListInEditModeUseCase = getKoin().get(),
                getEditingFavoriteIdUseCase = getKoin().get(),
                hasPendingFavoriteChangesUseCase = getKoin().get(),
                savePendingFavoriteChangesUseCase = getKoin().get(),
                discardPendingFavoriteChangesUseCase = getKoin().get(),
                refreshMobilityNetworkStatusUseCase = getKoin().get(),
                getCurrentMobilityNetworkIdUseCase = getKoin().get(),
                setTripOriginStationUseCase = getKoin().get(),
                setTripDestinationStationUseCase = getKoin().get(),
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
                    initialValue = Hidden,
                    skipHiddenState = false,
                ),
        )

    LaunchedEffect(bottomSheetState.bottomSheetState.currentValue) {
        when (bottomSheetState.bottomSheetState.currentValue) {
            Expanded -> viewModel.onDestinationSheetDidExpand()
            Hidden -> {
                viewModel.onDestinationSheetDidHide()
            }
            PartiallyExpanded -> viewModel.onDestinationSheetDidPartialExpand()
        }
    }

    val infoSheetState = rememberModalBottomSheetState()

    LaunchedEffect(infoSheetState.currentValue) {
        when (infoSheetState.currentValue) {
            Hidden -> viewModel.onInfoSheetDidHide()
            Expanded, PartiallyExpanded -> { /* no-op */ }
        }
    }

    BackHandler(enabled = !uiState.isExitOnBack) {
        viewModel.onBackPress()
    }

    FindUi(
        modifier = modifier,
        permissionStatus = permissionState.status,
        titleMobilityNetworkName = uiState.topBarTitleMobilityNetworkName,
        statusBarText = uiState.statusBarText,
        statusBarBackgroundColor =
            if (uiState.isDataOutdated) {
                MaterialTheme.colorScheme.secondary
            } else {
                MaterialTheme.colorScheme.primary
            },
        isProgressIndicatorVisible = uiState.isProgressIndicatorVisible,
        isErrorMessageVisible = uiState.isErrorMessageVisible,
        errorMessage = uiState.errorMessage,
        isNaughtyButtonVisible = uiState.isNaughtyButtonVisible,
        onNaughtyButtonClick = viewModel::onNaughtyButtonClick,
        isDestinationSheetSwipeEnabled = uiState.isDestinationSheetSwipeEnabled,
        isClearFloatingActionButtonVisible = uiState.fabVisibilityState.clear,
        isEditFavoriteListFloatingActionButtonVisible = uiState.fabVisibilityState.edit,
        isFavoriteListConfirmFabVisible = uiState.fabVisibilityState.confirm,
        isFavoriteListDiscardFabVisible = uiState.fabVisibilityState.discard,
        isTripOriginRecapVisible = uiState.isTripOriginRecapVisible,
        onClearButtonClick = viewModel::onClearButtonClick,
        onEditFavoriteListFloatingActionButtonClick = viewModel::onEditFavoriteListButtonClick,
        onSavePendingFavoriteChangesClick = viewModel::onSaveFavoriteListPendingChangesClick,
        onDiscardPendingFavoriteChangesClick = viewModel::onDiscardFavoriteListPendingChangesClick,
        onRefreshButtonClick = viewModel::onRefreshButtonClick,
        onPermissionGranted = viewModel::onLocationPermissionGranted,
        onPermissionDenied = viewModel::onLocationPermissionDenied,
        onPermissionNotGranted = viewModel::onLocationPermissionNotGranted,
        uiEventFlow = viewModel.uiEventChannel,
        launchLocationPermissionRequest = { permissionState.launchPermissionRequest() },
        openAppSettings = { permissionState.openAppSettings() },
        onTabSelected = viewModel::onPageSelected,
        onSearchResultClick = viewModel::onSearchResultClick,
        onSearchFieldFocusChange = viewModel::onSearchFieldFocusChange,
        onFavoriteClick = viewModel::onFavoriteClick,
        onAppBarInfoButtonClick = viewModel::onAppBarInfoButtonClick,
        bottomSheetScaffoldState = bottomSheetState,
        isInfoSheetVisible = uiState.isInfoSheetVisible,
        infoSheetScaffoldState = infoSheetState,
        hideBottomSheet = {
            focusManager.clearFocus()
            keyboardController?.hide()
            scope.launch { bottomSheetState.bottomSheetState.hide() }
        },
        expandBottomSheet = { scope.launch { bottomSheetState.bottomSheetState.expand() } },
        partialExpandBottomSheet = { scope.launch { bottomSheetState.bottomSheetState.partialExpand() } },
        partialExpandInfoSheet = { scope.launch { infoSheetState.partialExpand() } },
        hideInfoSheet = { scope.launch { infoSheetState.hide() } },
        isRefreshFabEnable = uiState.isRefreshFabEnabled,
        isRefreshFloatingActionButtonVisible = uiState.fabVisibilityState.refresh,
        isRefreshFabCircularAnimation = uiState.isRefreshFabAnimationCircular,
        onListNameHeaderClick = viewModel::onListNameHeaderClick,
    )
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalPermissionsApi::class)
@Composable
internal fun FindUi(
    modifier: Modifier = Modifier,
    titleMobilityNetworkName: String,
    statusBarText: StatusText?,
    statusBarBackgroundColor: Color,
    isProgressIndicatorVisible: Boolean,
    isClearFloatingActionButtonVisible: Boolean,
    isEditFavoriteListFloatingActionButtonVisible: Boolean,
    onEditFavoriteListFloatingActionButtonClick: () -> Unit,
    onSavePendingFavoriteChangesClick: () -> Unit,
    onDiscardPendingFavoriteChangesClick: () -> Unit,
    isFavoriteListConfirmFabVisible: Boolean,
    isFavoriteListDiscardFabVisible: Boolean,
    onClearButtonClick: () -> Unit,
    isRefreshFabEnable: Boolean,
    isRefreshFloatingActionButtonVisible: Boolean,
    isRefreshFabCircularAnimation: Boolean,
    onRefreshButtonClick: () -> Unit,
    isErrorMessageVisible: Boolean,
    errorMessage: String?,
    isDestinationSheetSwipeEnabled: Boolean,
    isNaughtyButtonVisible: Boolean,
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
    partialExpandBottomSheet: () -> Unit,
    partialExpandInfoSheet: () -> Unit,
    hideInfoSheet: () -> Unit,
    bottomSheetScaffoldState: BottomSheetScaffoldState,
    infoSheetScaffoldState: SheetState,
    isInfoSheetVisible: Boolean,
    onTabSelected: (TabSelection) -> Unit,
    onSearchResultClick: (SearchResultId) -> Unit,
    onSearchFieldFocusChange: (Boolean) -> Unit,
    onFavoriteClick: (FavoriteId) -> Unit,
    onAppBarInfoButtonClick: () -> Unit,
    onListNameHeaderClick: () -> Unit,
    offsetFlowFactory: (SheetState) -> Flow<Float> =
        { state -> snapshotFlow { state.requireOffset() } },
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
                PartialExpandBottomSheet -> partialExpandBottomSheet()
                is SetPagerSelection -> currentTabSelection = event.selection
                ExpandBottomSheet -> expandBottomSheet()
                PartiallyExpandInfoSheet -> partialExpandInfoSheet()
            }
        }
    }

    Scaffold(
        floatingActionButton = {
            Column {
                FindFavoriteListSaveButton(
                    isVisible = isFavoriteListConfirmFabVisible,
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
        BoxWithConstraints(
            modifier =
                Modifier
                    .fillMaxSize(),
        ) {
            val sheetPeekHeight = maxHeight * SHEET_HEIGHT_SCREEN_PERCENTS

            BottomSheetScaffold(
                modifier =
                    Modifier
                        .testTag(tag = SCAFFOLD_TAG)
                        .fillMaxSize(),
                scaffoldState = bottomSheetScaffoldState,
                topBar = {
                    FindTopAppBar(
                        modifier =
                            Modifier
                                .testTag(tag = TOP_APP_BAR_TAG),
                        titleMobilityNetworkName = titleMobilityNetworkName,
                        onInfoButtonClick = onAppBarInfoButtonClick,
                    )
                },
                sheetPeekHeight = sheetPeekHeight,
                sheetSwipeEnabled = isDestinationSheetSwipeEnabled,
                sheetContainerColor = MaterialTheme.colorScheme.surface,
                sheetDragHandle = {
                    val alpha by animateFloatAsState(
                        targetValue = if (isDestinationSheetSwipeEnabled) 1f else 0f,
                        label = "dragHandleAlpha",
                    )

                    BottomSheetDefaults.DragHandle(
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier =
                            Modifier
                                .alpha(alpha),
                    )
                },
                sheetContent = {
                    BoxWithConstraints(Modifier.fillMaxSize()) {
                        val density = LocalDensity.current
                        val fullHeightDp = maxHeight
                        val fullHeightPx = with(density) { fullHeightDp.toPx() }

                        var offsetPx by remember { mutableFloatStateOf(0f) }

                        LaunchedEffect(bottomSheetScaffoldState.bottomSheetState) {
                            offsetFlowFactory(bottomSheetScaffoldState.bottomSheetState)
                                .filterNotNull()
                                .collectLatest { offsetPx = it }
                        }

                        val visiblePx = (fullHeightPx - offsetPx).coerceIn(0f, fullHeightPx)
                        val visibleDp = with(density) { visiblePx.toDp() }

                        DestinationSheetView(
                            onSearchResultClick = onSearchResultClick,
                            onSearchFieldFocusChange = onSearchFieldFocusChange,
                            onFavoriteClick = onFavoriteClick,
                            sheetVisibleUsableHeightDp = visibleDp,
                            modifier =
                                Modifier
                                    .fillMaxWidth(),
                        )
                    }
                },
            ) { _ ->
                Box(
                    modifier =
                        Modifier
                            .fillMaxSize(),
                    contentAlignment = Center,
                ) {
                    when {
                        isNaughtyButtonVisible -> {
                            FindNaughtyButton(
                                onClick = onNaughtyButtonClick,
                            )
                        }

                        isProgressIndicatorVisible -> // component -- see FMB-62
                            CircularProgressIndicator(
                                modifier =
                                    Modifier
                                        .testTag(tag = PROGRESS_TAG)
                                        .size(Size.Large.L),
                            )

                        isErrorMessageVisible ->
                            FindErrorText(
                                message = errorMessage,
                                modifier =
                                    Modifier
                                        .testTag(tag = ERROR_TAG),
                            )
                        else -> {
                            FindContent(
                                modifier =
                                    Modifier
                                        .fillMaxSize(),
                                onTabSelected = { newTab ->
                                    currentTabSelection = newTab
                                    onTabSelected(newTab)
                                },
                                currentTabSelection = currentTabSelection,
                                onClearButtonClick = onClearButtonClick,
                                onRefreshButtonClick = onRefreshButtonClick,
                                isClearFloatingActionButtonVisible = isClearFloatingActionButtonVisible,
                                isTripOriginRecapVisible = isTripOriginRecapVisible,
                                statusBarText = statusBarText,
                                statusBarBackgroundColor = statusBarBackgroundColor,
                                isRefreshFabEnable = isRefreshFabEnable,
                                isRefreshFloatingActionButtonVisible = isRefreshFloatingActionButtonVisible,
                                isRefreshFabCircularAnimation = isRefreshFabCircularAnimation,
                                onListNameHeaderClick = onListNameHeaderClick,
                            )
                        }
                    }
                }
                if (isInfoSheetVisible) {
                    ModalBottomSheet(
                        onDismissRequest = hideInfoSheet,
                        containerColor = MaterialTheme.colorScheme.inverseSurface,
                        content = {
                            Box(
                                modifier =
                                    Modifier
                                        .fillMaxSize(),
                                contentAlignment = TopCenter,
                            ) {
                                Text(
                                    text = "Coming soon",
                                    style = MaterialTheme.typography.headlineMedium,
                                )
                            }
                        },
                        sheetState = infoSheetScaffoldState,
                    )
                }
            }
        }
    }
}

internal const val SCAFFOLD_TAG = "FindUi:Scaffold"
internal const val TOP_APP_BAR_TAG = "FindUi:TopAppBar"

internal const val SHEET_HEIGHT_SCREEN_PERCENTS = 0.72f

expect val SHEET_HEIGHT_SCREEN_PERCENTS_KEYBOARD_VISIBLE: Float
