/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025
 *
 * Created on July 17, 2025 by nackko.
 */

package city.ludos.findmybikes.feature.find.ui

import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.SheetState
import androidx.compose.material3.rememberBottomSheetScaffoldState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.runComposeUiTest
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.ViewModelStoreOwner
import androidx.lifecycle.viewmodel.compose.LocalViewModelStoreOwner
import city.ludos.findmybikes.core.appstate.domain.usecase.GetEditingFavoriteIdUseCase
import city.ludos.findmybikes.core.appstate.domain.usecase.GetOriginStationFilterActiveFlowUseCase
import city.ludos.findmybikes.core.appstate.domain.usecase.GetTabSelectionFlowUseCase
import city.ludos.findmybikes.core.appstate.domain.usecase.IsFavoriteListInEditModeUseCase
import city.ludos.findmybikes.core.appstate.domain.usecase.IsNetworkRequestInFlightUseCase
import city.ludos.findmybikes.core.appstate.domain.usecase.SetEditingFavoriteIdUseCase
import city.ludos.findmybikes.core.appstate.domain.usecase.SetOriginStationFilterActiveUseCase
import city.ludos.findmybikes.core.domain.appstate.repository.AppStateRepositoryInterface
import city.ludos.findmybikes.core.domain.favorite.entity.Favorite
import city.ludos.findmybikes.core.domain.favorite.repository.FavoriteRepositoryInterface
import city.ludos.findmybikes.core.domain.list.usecase.GetRowStylingUseCase
import city.ludos.findmybikes.core.domain.list.usecase.RowStylingStrategy
import city.ludos.findmybikes.core.domain.location.entity.Coordinates
import city.ludos.findmybikes.core.domain.location.repository.LocationRepositoryInterface
import city.ludos.findmybikes.core.favorite.domain.usecase.AddFavoriteUseCase
import city.ludos.findmybikes.core.favorite.domain.usecase.GetFavoriteByIdFlowUseCase
import city.ludos.findmybikes.core.favorite.domain.usecase.GetFavoriteListFlowUseCase
import city.ludos.findmybikes.core.favorite.domain.usecase.HasPendingFavoriteChangesUseCase
import city.ludos.findmybikes.core.favorite.domain.usecase.IsFavoriteDestinationFlowUseCase
import city.ludos.findmybikes.core.favorite.domain.usecase.SetPendingFavoriteChangesUseCase
import city.ludos.findmybikes.core.list.data.DefaultRowStylingStrategy
import city.ludos.findmybikes.core.location.domain.entity.TripStep
import city.ludos.findmybikes.core.location.domain.usecase.Get20BestTripListUseCaseFlow
import city.ludos.findmybikes.core.location.domain.usecase.GetSearchStateFlowUseCase
import city.ludos.findmybikes.core.location.domain.usecase.GetTripDestinationFlowUseCase
import city.ludos.findmybikes.core.location.domain.usecase.GetTripDestinationStationFlowUseCase
import city.ludos.findmybikes.core.location.domain.usecase.GetTripFlowUseCase
import city.ludos.findmybikes.core.location.domain.usecase.GetTripOriginStationFlowUseCase
import city.ludos.findmybikes.core.location.domain.usecase.SetTripDestinationStationUseCase
import city.ludos.findmybikes.core.location.domain.usecase.SetTripDestinationUseCase
import city.ludos.findmybikes.core.location.domain.usecase.SubmitSearchQueryUseCase
import city.ludos.findmybikes.core.mobility.domain.repository.MobilityRepositoryInterface
import city.ludos.findmybikes.core.mobility.domain.usecase.GetCurrentMobilityNetworkDetailsFlowUseCase
import city.ludos.findmybikes.core.mobility.domain.usecase.GetCurrentMobilityNetworkIdUseCase
import city.ludos.findmybikes.core.mobility.domain.usecase.GetCurrentMobilityNetworkStationListFlowUseCase
import city.ludos.findmybikes.core.mobility.domain.usecase.GetStationStatusByIdFlowUseCase
import city.ludos.findmybikes.core.mobility.domain.usecase.GetUserOriginFlowUseCase
import city.ludos.findmybikes.core.mobility.domain.usecase.OpenNavigationAppUseCase
import city.ludos.findmybikes.core.mobility.domain.usecase.RefreshMobilityNetworkStatusUseCase
import city.ludos.findmybikes.fake.core.appstate.data.repository.FakeEmptyAppStateRepository
import city.ludos.findmybikes.fake.core.favorite.data.repository.FakeFavoriteRepository
import city.ludos.findmybikes.fake.core.location.data.repository.FakeSuccessLocationRepository
import city.ludos.findmybikes.fake.core.mobility.data.repository.FakeSuccessMobilityRepository
import city.ludos.findmybikes.fake.core.mobility.domain.entity.dummyMobilityNetworkSingleStation
import city.ludos.findmybikes.feature.find.ui.component.CLEAR_BUTTON_TEST_TAG
import city.ludos.findmybikes.feature.find.ui.component.NAUGHTY_BUTTON_TAG
import city.ludos.findmybikes.feature.find.ui.component.REFRESH_BUTTON_TEST_TAG
import city.ludos.findmybikes.feature.find.ui.component.TRIP_ORIGIN_RECAP_TAG
import city.ludos.findmybikes.feature.find.view.FindUiEvent
import city.ludos.findmybikes.feature.map.data.DefaultMarkerStylingStrategy
import city.ludos.findmybikes.feature.map.domain.usecase.GetMarkerStylingUseCase
import city.ludos.findmybikes.feature.map.domain.usecase.MarkerStylingStrategy
import city.ludos.findmybikes.feature.originlist.ui.ERROR_TAG
import city.ludos.findmybikes.feature.originlist.ui.ORIGIN_LIST_CONTENT_TAG
import city.ludos.findmybikes.feature.originlist.ui.PROGRESS_TAG
import city.ludos.findmybikes.feature.originlist.view.OriginListViewModel
import city.ludos.findmybikes.feature.originrecap.data.DefaultTripOriginRecapStylingStrategy
import city.ludos.findmybikes.feature.originrecap.domain.usecase.GetTripOriginRecapStylingUseCase
import city.ludos.findmybikes.feature.originrecap.domain.usecase.TripOriginRecapStylingStrategy
import com.mohamedrejeb.calf.permissions.ExperimentalPermissionsApi
import com.mohamedrejeb.calf.permissions.PermissionStatus
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.TestScope
import org.koin.core.KoinApplication
import org.koin.core.context.startKoin
import org.koin.core.context.stopKoin
import org.koin.dsl.koinApplication
import org.koin.dsl.module
import org.koin.test.KoinTest
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertTrue
import kotlin.time.ExperimentalTime

@OptIn(
    ExperimentalTestApi::class,
    ExperimentalPermissionsApi::class,
    ExperimentalMaterial3Api::class,
    ExperimentalTime::class,
)
class FindUiTest : KoinTest {
    private val testViewModelStoreOwner =
        object : ViewModelStoreOwner {
            override val viewModelStore = ViewModelStore()
        }

    private fun createKoinApp(): KoinApplication =
        koinApplication {
            modules(
                module {
                    single<CoroutineScope> { TestScope() }
                    single<MobilityRepositoryInterface> {
                        FakeSuccessMobilityRepository(
                            stationList = dummyMobilityNetworkSingleStation().stationList,
                            initialMobilityNetworkId = "net-1",
                        )
                    }
                    single<LocationRepositoryInterface> { FakeSuccessLocationRepository() }
                    single<AppStateRepositoryInterface> { FakeEmptyAppStateRepository() }
                    single<FavoriteRepositoryInterface> {
                        FakeFavoriteRepository(toFavorite = { dest ->
                            Favorite(
                                id = "fav-${dest.hashCode()}",
                                displayName = "Fav",
                                uiIndex = 1,
                                destination =
                                    TripStep.Destination.DestinationStation(
                                        coordinates = Coordinates(0.0, 0.0),
                                        name = "name",
                                        stationId = "123",
                                    ),
                            )
                        })
                    }

                    single { IsFavoriteListInEditModeUseCase(repository = get()) }
                    single { SetEditingFavoriteIdUseCase(repository = get()) }
                    single { GetEditingFavoriteIdUseCase(repository = get()) }

                    single<RowStylingStrategy> { DefaultRowStylingStrategy() }
                    single<MarkerStylingStrategy> { DefaultMarkerStylingStrategy() }
                    single<TripOriginRecapStylingStrategy> { DefaultTripOriginRecapStylingStrategy() }

                    single { GetCurrentMobilityNetworkIdUseCase(repository = get()) }
                    single { GetCurrentMobilityNetworkDetailsFlowUseCase(repository = get()) }
                    single { GetCurrentMobilityNetworkStationListFlowUseCase(repository = get()) }
                    single { GetStationStatusByIdFlowUseCase(repository = get()) }
                    single { GetUserOriginFlowUseCase(repository = get()) }
                    single {
                        RefreshMobilityNetworkStatusUseCase(
                            mobilityRepository = get(),
                            appStateRepository = get(),
                            scope = get(),
                        )
                    }
                    single { GetMarkerStylingUseCase(stylingStrategy = get()) }
                    single { GetRowStylingUseCase(stylingStrategy = get()) }
                    single { GetTripOriginRecapStylingUseCase(stylingStrategy = get()) }

                    single { GetFavoriteListFlowUseCase(repository = get()) }
                    single { IsFavoriteDestinationFlowUseCase(repository = get()) }
                    single { GetFavoriteByIdFlowUseCase(repository = get()) }
                    single { SetPendingFavoriteChangesUseCase(repository = get()) }
                    single { HasPendingFavoriteChangesUseCase(repository = get()) }
                    single { AddFavoriteUseCase(repository = get()) }

                    single { GetSearchStateFlowUseCase(repository = get()) }
                    single { SubmitSearchQueryUseCase(repository = get()) }
                    single { GetTripDestinationFlowUseCase(repository = get()) }
                    single { SetTripDestinationUseCase(repository = get()) }
                    single { SetTripDestinationStationUseCase(repository = get()) }
                    single { GetTripOriginStationFlowUseCase(repository = get()) }
                    single { GetTripDestinationStationFlowUseCase(repository = get()) }
                    single { GetTabSelectionFlowUseCase(repository = get()) }
                    single {
                        GetTripFlowUseCase(
                            getUserOriginFlowUseCase = get(),
                            getTripOriginStationFlowUseCase = get(),
                            getTripDestinationStationFlowUseCase = get(),
                            getTripDestinationFlowUseCase = get(),
                        )
                    }
                    single {
                        Get20BestTripListUseCaseFlow(
                            getUserOriginFlowUseCase = get(),
                            getCurrentMobilityNetworkStationListFlowUseCase = get(),
                            getTripDestinationUseCase = get(),
                            scope = get(),
                        )
                    }
                    single { IsNetworkRequestInFlightUseCase(appStateRepository = get()) }
                    single { SetOriginStationFilterActiveUseCase(repository = get()) }
                    single { GetOriginStationFilterActiveFlowUseCase(repository = get()) }

                    single {
                        OriginListViewModel(
                            getCurrentMobilityNetworkIdUseCase = get(),
                            getStationStatusByIdFlowUseCase = get(),
                            getCurrentMobilityNetworkStationListFlowUseCase = get(),
                            refreshMobilityNetworkStatusUseCase = get(),
                            getTripOriginStationFlowUseCase = get(),
                            get20BestTripListUseCaseFlow = get(),
                            setTripOriginStationUseCase = get(),
                            getTripDestinationStationFlowUseCase = get(),
                            getUserOriginFlowUseCase = get(),
                            getTripDestinationUseCase = get(),
                            getRowStylingUseCase = get(),
                            getFavoriteByIdFlowUseCase = get(),
                            getTabSelectionFlowUseCase = get(),
                            isNetworkRequestInFlightUseCase = get(),
                            setOriginStationFilterActiveUseCase = get(),
                        )
                    }

                    single { OpenNavigationAppUseCase() }
                    single { GetTabSelectionFlowUseCase(repository = get()) }
                },
            )
        }

    @BeforeTest fun setUp() {
        startKoin(createKoinApp())
    }

    @AfterTest fun tearDown() {
        stopKoin()
    }

    private val testOffsetFlowFactory: (SheetState) -> Flow<Float> = { _ -> flowOf(0f) }

    // ---------- Basic states ----------

    @Test
    fun `naughty button state shows button with correct tag`() =
        runComposeUiTest {
            setContent {
                CompositionLocalProvider(LocalViewModelStoreOwner provides testViewModelStoreOwner) {
                    FindUi(
                        titleMobilityNetworkName = "",
                        statusBarText = null,
                        statusBarBackgroundColor = Color.Unspecified,
                        isProgressIndicatorVisible = false,
                        isClearFloatingActionButtonVisible = false,
                        isEditFavoriteListFloatingActionButtonVisible = false,
                        onEditFavoriteListFloatingActionButtonClick = { },
                        onSavePendingFavoriteChangesClick = { },
                        onDiscardPendingFavoriteChangesClick = { },
                        isFavoriteListConfirmFabVisible = false,
                        isFavoriteListDiscardFabVisible = false,
                        onClearButtonClick = {},
                        isRefreshFabEnable = false,
                        isRefreshFloatingActionButtonVisible = false,
                        isRefreshFabCircularAnimation = false,
                        onRefreshButtonClick = {},
                        isErrorMessageVisible = false,
                        errorMessage = null,
                        isNaughtyButtonVisible = true,
                        isTripOriginRecapVisible = false,
                        isMapCollapsed = false,
                        onNaughtyButtonClick = {},
                        permissionStatus = PermissionStatus.Granted,
                        onPermissionGranted = {},
                        onPermissionNotGranted = {},
                        onPermissionDenied = {},
                        uiEventFlow = emptyFlow(),
                        launchLocationPermissionRequest = {},
                        openAppSettings = {},
                        hideBottomSheet = {},
                        expandBottomSheet = {},
                        partialExpandBottomSheet = {},
                        partialExpandInfoSheet = {},
                        hideInfoSheet = {},
                        bottomSheetScaffoldState = rememberBottomSheetScaffoldState(),
                        infoSheetScaffoldState = rememberModalBottomSheetState(),
                        isAboutSheetVisible = false,
                        onTabSelected = {},
                        onSearchResultClick = {},
                        onSearchFieldFocusChange = {},
                        onFavoriteClick = {},
                        onAppBarInfoButtonClick = {},
                        isDestinationSheetSwipeEnabled = true,
                        offsetFlowFactory = testOffsetFlowFactory,
                        onListNameHeaderClick = { },
                    )
                }
            }

            onNodeWithTag(NAUGHTY_BUTTON_TAG).assertIsDisplayed()
        }

    // ---------- UI events ----------

    @Test
    fun `UI event flow with LaunchLocationPermissionRequest calls launchLocationPermissionRequest`() =
        runComposeUiTest {
            var called = false
            setContent {
                CompositionLocalProvider(LocalViewModelStoreOwner provides testViewModelStoreOwner) {
                    FindUi(
                        titleMobilityNetworkName = "",
                        statusBarText = null,
                        statusBarBackgroundColor = Color.Unspecified,
                        isProgressIndicatorVisible = false,
                        isClearFloatingActionButtonVisible = false,
                        isEditFavoriteListFloatingActionButtonVisible = false,
                        onEditFavoriteListFloatingActionButtonClick = { },
                        onSavePendingFavoriteChangesClick = { },
                        onDiscardPendingFavoriteChangesClick = { },
                        isFavoriteListConfirmFabVisible = false,
                        isFavoriteListDiscardFabVisible = false,
                        onClearButtonClick = {},
                        isRefreshFabEnable = false,
                        isRefreshFloatingActionButtonVisible = false,
                        isRefreshFabCircularAnimation = false,
                        onRefreshButtonClick = {},
                        isErrorMessageVisible = false,
                        errorMessage = null,
                        isNaughtyButtonVisible = false,
                        isTripOriginRecapVisible = false,
                        isMapCollapsed = false,
                        onNaughtyButtonClick = {},
                        permissionStatus = PermissionStatus.Granted,
                        onPermissionGranted = {},
                        onPermissionNotGranted = {},
                        onPermissionDenied = {},
                        uiEventFlow = flowOf(FindUiEvent.LaunchLocationPermissionRequest),
                        launchLocationPermissionRequest = { called = true },
                        openAppSettings = {},
                        hideBottomSheet = {},
                        expandBottomSheet = {},
                        partialExpandBottomSheet = {},
                        partialExpandInfoSheet = {},
                        hideInfoSheet = {},
                        bottomSheetScaffoldState = rememberBottomSheetScaffoldState(),
                        infoSheetScaffoldState = rememberModalBottomSheetState(),
                        isAboutSheetVisible = false,
                        onTabSelected = {},
                        onSearchResultClick = {},
                        onSearchFieldFocusChange = {},
                        onFavoriteClick = {},
                        onAppBarInfoButtonClick = {},
                        isDestinationSheetSwipeEnabled = true,
                        offsetFlowFactory = testOffsetFlowFactory,
                        onListNameHeaderClick = { },
                    )
                }
            }
            waitForIdle()
            assertTrue(called, "Expected launchLocationPermissionRequest() to be called")
        }

    @Test
    fun `UI event flow with OpenAppSettings calls openAppSettings`() =
        runComposeUiTest {
            var called = false
            setContent {
                CompositionLocalProvider(LocalViewModelStoreOwner provides testViewModelStoreOwner) {
                    FindUi(
                        titleMobilityNetworkName = "",
                        statusBarText = null,
                        statusBarBackgroundColor = Color.Unspecified,
                        isProgressIndicatorVisible = false,
                        isClearFloatingActionButtonVisible = false,
                        isEditFavoriteListFloatingActionButtonVisible = false,
                        onEditFavoriteListFloatingActionButtonClick = { },
                        onSavePendingFavoriteChangesClick = { },
                        onDiscardPendingFavoriteChangesClick = { },
                        isFavoriteListConfirmFabVisible = false,
                        isFavoriteListDiscardFabVisible = false,
                        onClearButtonClick = {},
                        isRefreshFabEnable = false,
                        isRefreshFloatingActionButtonVisible = false,
                        isRefreshFabCircularAnimation = false,
                        onRefreshButtonClick = {},
                        isErrorMessageVisible = false,
                        errorMessage = null,
                        isNaughtyButtonVisible = false,
                        isTripOriginRecapVisible = false,
                        isMapCollapsed = false,
                        onNaughtyButtonClick = {},
                        permissionStatus = PermissionStatus.Granted,
                        onPermissionGranted = {},
                        onPermissionNotGranted = {},
                        onPermissionDenied = {},
                        uiEventFlow = flowOf(FindUiEvent.OpenAppSettings),
                        launchLocationPermissionRequest = {},
                        openAppSettings = { called = true },
                        hideBottomSheet = {},
                        expandBottomSheet = {},
                        partialExpandBottomSheet = {},
                        partialExpandInfoSheet = {},
                        hideInfoSheet = {},
                        bottomSheetScaffoldState = rememberBottomSheetScaffoldState(),
                        infoSheetScaffoldState = rememberModalBottomSheetState(),
                        isAboutSheetVisible = false,
                        onTabSelected = {},
                        onSearchResultClick = {},
                        onSearchFieldFocusChange = {},
                        onFavoriteClick = {},
                        onAppBarInfoButtonClick = {},
                        isDestinationSheetSwipeEnabled = true,
                        offsetFlowFactory = testOffsetFlowFactory,
                        onListNameHeaderClick = { },
                    )
                }
            }
            waitForIdle()
            assertTrue(called, "Expected openAppSettings() to be called")
        }

    @Test
    fun `UI event flow with HideBottomSheet calls hideBottomSheet`() =
        runComposeUiTest {
            var called = false
            setContent {
                CompositionLocalProvider(LocalViewModelStoreOwner provides testViewModelStoreOwner) {
                    FindUi(
                        titleMobilityNetworkName = "",
                        statusBarText = null,
                        statusBarBackgroundColor = Color.Unspecified,
                        isProgressIndicatorVisible = false,
                        isClearFloatingActionButtonVisible = false,
                        isEditFavoriteListFloatingActionButtonVisible = false,
                        onEditFavoriteListFloatingActionButtonClick = { },
                        onSavePendingFavoriteChangesClick = { },
                        onDiscardPendingFavoriteChangesClick = { },
                        isFavoriteListConfirmFabVisible = false,
                        isFavoriteListDiscardFabVisible = false,
                        onClearButtonClick = {},
                        isRefreshFabEnable = false,
                        isRefreshFloatingActionButtonVisible = false,
                        isRefreshFabCircularAnimation = false,
                        onRefreshButtonClick = {},
                        isErrorMessageVisible = false,
                        errorMessage = null,
                        isNaughtyButtonVisible = false,
                        isTripOriginRecapVisible = false,
                        isMapCollapsed = false,
                        onNaughtyButtonClick = {},
                        permissionStatus = PermissionStatus.Granted,
                        onPermissionGranted = {},
                        onPermissionNotGranted = {},
                        onPermissionDenied = {},
                        uiEventFlow = flowOf(FindUiEvent.HideBottomSheet),
                        launchLocationPermissionRequest = {},
                        openAppSettings = {},
                        hideBottomSheet = { called = true },
                        expandBottomSheet = {},
                        partialExpandBottomSheet = {},
                        partialExpandInfoSheet = {},
                        hideInfoSheet = {},
                        bottomSheetScaffoldState = rememberBottomSheetScaffoldState(),
                        infoSheetScaffoldState = rememberModalBottomSheetState(),
                        isAboutSheetVisible = false,
                        onTabSelected = {},
                        onSearchResultClick = {},
                        onSearchFieldFocusChange = {},
                        onFavoriteClick = {},
                        onAppBarInfoButtonClick = {},
                        isDestinationSheetSwipeEnabled = true,
                        offsetFlowFactory = testOffsetFlowFactory,
                        onListNameHeaderClick = { },
                    )
                }
            }
            waitForIdle()
            assertTrue(called, "Expected hideBottomSheet() to be called")
        }

    @Test
    fun `UI event flow with ExpandBottomSheet calls expandBottomSheet`() =
        runComposeUiTest {
            var called = false
            setContent {
                CompositionLocalProvider(LocalViewModelStoreOwner provides testViewModelStoreOwner) {
                    FindUi(
                        titleMobilityNetworkName = "",
                        statusBarText = null,
                        statusBarBackgroundColor = Color.Unspecified,
                        isProgressIndicatorVisible = false,
                        isClearFloatingActionButtonVisible = false,
                        isEditFavoriteListFloatingActionButtonVisible = false,
                        onEditFavoriteListFloatingActionButtonClick = { },
                        onSavePendingFavoriteChangesClick = { },
                        onDiscardPendingFavoriteChangesClick = { },
                        isFavoriteListConfirmFabVisible = false,
                        isFavoriteListDiscardFabVisible = false,
                        onClearButtonClick = {},
                        isRefreshFabEnable = false,
                        isRefreshFloatingActionButtonVisible = false,
                        isRefreshFabCircularAnimation = false,
                        onRefreshButtonClick = {},
                        isErrorMessageVisible = false,
                        errorMessage = null,
                        isNaughtyButtonVisible = false,
                        isTripOriginRecapVisible = false,
                        isMapCollapsed = false,
                        onNaughtyButtonClick = {},
                        permissionStatus = PermissionStatus.Granted,
                        onPermissionGranted = {},
                        onPermissionNotGranted = {},
                        onPermissionDenied = {},
                        uiEventFlow = flowOf(FindUiEvent.ExpandBottomSheet),
                        launchLocationPermissionRequest = {},
                        openAppSettings = {},
                        hideBottomSheet = {},
                        expandBottomSheet = { called = true },
                        partialExpandBottomSheet = {},
                        partialExpandInfoSheet = {},
                        hideInfoSheet = {},
                        bottomSheetScaffoldState = rememberBottomSheetScaffoldState(),
                        infoSheetScaffoldState = rememberModalBottomSheetState(),
                        isAboutSheetVisible = false,
                        onTabSelected = {},
                        onSearchResultClick = {},
                        onSearchFieldFocusChange = {},
                        onFavoriteClick = {},
                        onAppBarInfoButtonClick = {},
                        isDestinationSheetSwipeEnabled = true,
                        offsetFlowFactory = testOffsetFlowFactory,
                        onListNameHeaderClick = { },
                    )
                }
            }
            waitForIdle()
            assertTrue(called, "Expected expandBottomSheet() to be called")
        }

    @Test
    fun `UI event flow with PartialExpandBottomSheet calls partialExpandBottomSheet`() =
        runComposeUiTest {
            var called = false
            setContent {
                CompositionLocalProvider(LocalViewModelStoreOwner provides testViewModelStoreOwner) {
                    FindUi(
                        titleMobilityNetworkName = "",
                        statusBarText = null,
                        statusBarBackgroundColor = Color.Unspecified,
                        isProgressIndicatorVisible = false,
                        isClearFloatingActionButtonVisible = false,
                        isEditFavoriteListFloatingActionButtonVisible = false,
                        onEditFavoriteListFloatingActionButtonClick = { },
                        onSavePendingFavoriteChangesClick = { },
                        onDiscardPendingFavoriteChangesClick = { },
                        isFavoriteListConfirmFabVisible = false,
                        isFavoriteListDiscardFabVisible = false,
                        onClearButtonClick = {},
                        isRefreshFabEnable = false,
                        isRefreshFloatingActionButtonVisible = false,
                        isRefreshFabCircularAnimation = false,
                        onRefreshButtonClick = {},
                        isErrorMessageVisible = false,
                        errorMessage = null,
                        isNaughtyButtonVisible = false,
                        isTripOriginRecapVisible = false,
                        isMapCollapsed = false,
                        onNaughtyButtonClick = {},
                        permissionStatus = PermissionStatus.Granted,
                        onPermissionGranted = {},
                        onPermissionNotGranted = {},
                        onPermissionDenied = {},
                        uiEventFlow = flowOf(FindUiEvent.PartialExpandBottomSheet),
                        launchLocationPermissionRequest = {},
                        openAppSettings = {},
                        hideBottomSheet = {},
                        expandBottomSheet = {},
                        partialExpandBottomSheet = { called = true },
                        partialExpandInfoSheet = {},
                        hideInfoSheet = {},
                        bottomSheetScaffoldState = rememberBottomSheetScaffoldState(),
                        infoSheetScaffoldState = rememberModalBottomSheetState(),
                        isAboutSheetVisible = false,
                        onTabSelected = {},
                        onSearchResultClick = {},
                        onSearchFieldFocusChange = {},
                        onFavoriteClick = {},
                        onAppBarInfoButtonClick = {},
                        isDestinationSheetSwipeEnabled = true,
                        offsetFlowFactory = testOffsetFlowFactory,
                        onListNameHeaderClick = { },
                    )
                }
            }
            waitForIdle()
            assertTrue(called, "Expected partialExpandBottomSheet() to be called")
        }

    @Test
    fun `UI event flow with PartiallyExpandInfoSheet calls partialExpandInfoSheet`() =
        runComposeUiTest {
            var called = false
            setContent {
                CompositionLocalProvider(LocalViewModelStoreOwner provides testViewModelStoreOwner) {
                    FindUi(
                        titleMobilityNetworkName = "",
                        statusBarText = null,
                        statusBarBackgroundColor = Color.Unspecified,
                        isProgressIndicatorVisible = false,
                        isClearFloatingActionButtonVisible = false,
                        isEditFavoriteListFloatingActionButtonVisible = false,
                        onEditFavoriteListFloatingActionButtonClick = { },
                        onSavePendingFavoriteChangesClick = { },
                        onDiscardPendingFavoriteChangesClick = { },
                        isFavoriteListConfirmFabVisible = false,
                        isFavoriteListDiscardFabVisible = false,
                        onClearButtonClick = {},
                        isRefreshFabEnable = false,
                        isRefreshFloatingActionButtonVisible = false,
                        isRefreshFabCircularAnimation = false,
                        onRefreshButtonClick = {},
                        isErrorMessageVisible = false,
                        errorMessage = null,
                        isNaughtyButtonVisible = false,
                        isTripOriginRecapVisible = false,
                        isMapCollapsed = false,
                        onNaughtyButtonClick = {},
                        permissionStatus = PermissionStatus.Granted,
                        onPermissionGranted = {},
                        onPermissionNotGranted = {},
                        onPermissionDenied = {},
                        uiEventFlow = flowOf(FindUiEvent.PartiallyExpandInfoSheet),
                        launchLocationPermissionRequest = {},
                        openAppSettings = {},
                        hideBottomSheet = {},
                        expandBottomSheet = {},
                        partialExpandBottomSheet = {},
                        partialExpandInfoSheet = { called = true },
                        hideInfoSheet = {},
                        bottomSheetScaffoldState = rememberBottomSheetScaffoldState(),
                        infoSheetScaffoldState = rememberModalBottomSheetState(),
                        isAboutSheetVisible = false,
                        onTabSelected = {},
                        onSearchResultClick = {},
                        onSearchFieldFocusChange = {},
                        onFavoriteClick = {},
                        onAppBarInfoButtonClick = {},
                        isDestinationSheetSwipeEnabled = true,
                        offsetFlowFactory = testOffsetFlowFactory,
                        onListNameHeaderClick = { },
                    )
                }
            }
            waitForIdle()
            assertTrue(called, "Expected partialExpandInfoSheet() to be called")
        }

    // ---------- Permission reactions ----------

    @Test
    fun `when permission not granted triggers onPermissionNotGranted`() =
        runComposeUiTest {
            var called = false
            setContent {
                CompositionLocalProvider(LocalViewModelStoreOwner provides testViewModelStoreOwner) {
                    FindUi(
                        titleMobilityNetworkName = "",
                        statusBarText = null,
                        statusBarBackgroundColor = Color.Unspecified,
                        isProgressIndicatorVisible = false,
                        isClearFloatingActionButtonVisible = false,
                        isEditFavoriteListFloatingActionButtonVisible = false,
                        onEditFavoriteListFloatingActionButtonClick = { },
                        onSavePendingFavoriteChangesClick = { },
                        onDiscardPendingFavoriteChangesClick = { },
                        isFavoriteListConfirmFabVisible = false,
                        isFavoriteListDiscardFabVisible = false,
                        onClearButtonClick = {},
                        isRefreshFabEnable = false,
                        isRefreshFloatingActionButtonVisible = false,
                        isRefreshFabCircularAnimation = false,
                        onRefreshButtonClick = {},
                        isErrorMessageVisible = false,
                        errorMessage = null,
                        isNaughtyButtonVisible = false,
                        isTripOriginRecapVisible = false,
                        isMapCollapsed = false,
                        onNaughtyButtonClick = {},
                        permissionStatus = PermissionStatus.Denied(shouldShowRationale = false),
                        onPermissionGranted = {},
                        onPermissionNotGranted = { called = true },
                        onPermissionDenied = {},
                        uiEventFlow = emptyFlow(),
                        launchLocationPermissionRequest = {},
                        openAppSettings = {},
                        hideBottomSheet = {},
                        expandBottomSheet = {},
                        partialExpandBottomSheet = {},
                        partialExpandInfoSheet = {},
                        hideInfoSheet = {},
                        bottomSheetScaffoldState = rememberBottomSheetScaffoldState(),
                        infoSheetScaffoldState = rememberModalBottomSheetState(),
                        isAboutSheetVisible = false,
                        onTabSelected = {},
                        onSearchResultClick = {},
                        onSearchFieldFocusChange = {},
                        onFavoriteClick = {},
                        onAppBarInfoButtonClick = {},
                        isDestinationSheetSwipeEnabled = true,
                        offsetFlowFactory = testOffsetFlowFactory,
                        onListNameHeaderClick = { },
                    )
                }
            }
            waitForIdle()
            assertTrue(called, "Expected onPermissionNotGranted() to be called")
        }

    @Test
    fun `when permission granted triggers onPermissionGranted`() =
        runComposeUiTest {
            var called = false
            setContent {
                CompositionLocalProvider(LocalViewModelStoreOwner provides testViewModelStoreOwner) {
                    FindUi(
                        titleMobilityNetworkName = "",
                        statusBarText = null,
                        statusBarBackgroundColor = Color.Unspecified,
                        isProgressIndicatorVisible = false,
                        isClearFloatingActionButtonVisible = false,
                        isEditFavoriteListFloatingActionButtonVisible = false,
                        onEditFavoriteListFloatingActionButtonClick = { },
                        onSavePendingFavoriteChangesClick = { },
                        onDiscardPendingFavoriteChangesClick = { },
                        isFavoriteListConfirmFabVisible = false,
                        isFavoriteListDiscardFabVisible = false,
                        onClearButtonClick = {},
                        isRefreshFabEnable = false,
                        isRefreshFloatingActionButtonVisible = false,
                        isRefreshFabCircularAnimation = false,
                        onRefreshButtonClick = {},
                        isErrorMessageVisible = false,
                        errorMessage = null,
                        isNaughtyButtonVisible = false,
                        isTripOriginRecapVisible = false,
                        isMapCollapsed = false,
                        onNaughtyButtonClick = {},
                        permissionStatus = PermissionStatus.Granted,
                        onPermissionGranted = { called = true },
                        onPermissionNotGranted = {},
                        onPermissionDenied = {},
                        uiEventFlow = emptyFlow(),
                        launchLocationPermissionRequest = {},
                        openAppSettings = {},
                        hideBottomSheet = {},
                        expandBottomSheet = {},
                        partialExpandBottomSheet = {},
                        partialExpandInfoSheet = {},
                        hideInfoSheet = {},
                        bottomSheetScaffoldState = rememberBottomSheetScaffoldState(),
                        infoSheetScaffoldState = rememberModalBottomSheetState(),
                        isAboutSheetVisible = false,
                        onTabSelected = {},
                        onSearchResultClick = {},
                        onSearchFieldFocusChange = {},
                        onFavoriteClick = {},
                        onAppBarInfoButtonClick = {},
                        isDestinationSheetSwipeEnabled = true,
                        offsetFlowFactory = testOffsetFlowFactory,
                        onListNameHeaderClick = { },
                    )
                }
            }
            waitForIdle()
            assertTrue(called, "Expected onPermissionGranted() to be called when permission is granted")
        }

    // ---------- Error / Loading ----------

    @Test
    fun `error state shows only error message`() =
        runComposeUiTest {
            setContent {
                CompositionLocalProvider(LocalViewModelStoreOwner provides testViewModelStoreOwner) {
                    FindUi(
                        titleMobilityNetworkName = "",
                        statusBarText = null,
                        statusBarBackgroundColor = Color.Unspecified,
                        isProgressIndicatorVisible = false,
                        isClearFloatingActionButtonVisible = false,
                        isEditFavoriteListFloatingActionButtonVisible = false,
                        onEditFavoriteListFloatingActionButtonClick = { },
                        onSavePendingFavoriteChangesClick = { },
                        onDiscardPendingFavoriteChangesClick = { },
                        isFavoriteListConfirmFabVisible = false,
                        isFavoriteListDiscardFabVisible = false,
                        onClearButtonClick = {},
                        isRefreshFabEnable = false,
                        isRefreshFloatingActionButtonVisible = false,
                        isRefreshFabCircularAnimation = false,
                        onRefreshButtonClick = {},
                        isErrorMessageVisible = true,
                        errorMessage = "Oops, something went wrong",
                        isNaughtyButtonVisible = false,
                        isTripOriginRecapVisible = false,
                        isMapCollapsed = false,
                        onNaughtyButtonClick = {},
                        permissionStatus = PermissionStatus.Granted,
                        onPermissionGranted = {},
                        onPermissionNotGranted = {},
                        onPermissionDenied = {},
                        uiEventFlow = emptyFlow(),
                        launchLocationPermissionRequest = {},
                        openAppSettings = {},
                        hideBottomSheet = {},
                        expandBottomSheet = {},
                        partialExpandBottomSheet = {},
                        partialExpandInfoSheet = {},
                        hideInfoSheet = {},
                        bottomSheetScaffoldState = rememberBottomSheetScaffoldState(),
                        infoSheetScaffoldState = rememberModalBottomSheetState(),
                        isAboutSheetVisible = false,
                        onTabSelected = {},
                        onSearchResultClick = {},
                        onSearchFieldFocusChange = {},
                        onFavoriteClick = {},
                        onAppBarInfoButtonClick = {},
                        isDestinationSheetSwipeEnabled = true,
                        offsetFlowFactory = testOffsetFlowFactory,
                        onListNameHeaderClick = { },
                    )
                }
            }

            onNodeWithTag(SCAFFOLD_TAG).assertIsDisplayed()
            onNodeWithTag(TOP_APP_BAR_TAG).assertIsDisplayed()
            onNodeWithTag(ERROR_TAG).assertIsDisplayed()
            onNodeWithTag(PROGRESS_TAG).assertDoesNotExist()
            onNodeWithTag(ORIGIN_LIST_CONTENT_TAG).assertDoesNotExist()
        }

    @Test
    fun `loading state shows only progress indicator`() =
        runComposeUiTest {
            setContent {
                CompositionLocalProvider(LocalViewModelStoreOwner provides testViewModelStoreOwner) {
                    FindUi(
                        titleMobilityNetworkName = "",
                        statusBarText = null,
                        statusBarBackgroundColor = Color.Unspecified,
                        isProgressIndicatorVisible = true,
                        isClearFloatingActionButtonVisible = false,
                        isEditFavoriteListFloatingActionButtonVisible = false,
                        onEditFavoriteListFloatingActionButtonClick = { },
                        onSavePendingFavoriteChangesClick = { },
                        onDiscardPendingFavoriteChangesClick = { },
                        isFavoriteListConfirmFabVisible = false,
                        isFavoriteListDiscardFabVisible = false,
                        onClearButtonClick = {},
                        isRefreshFabEnable = false,
                        isRefreshFloatingActionButtonVisible = false,
                        isRefreshFabCircularAnimation = false,
                        onRefreshButtonClick = {},
                        isErrorMessageVisible = false,
                        errorMessage = null,
                        isNaughtyButtonVisible = false,
                        isTripOriginRecapVisible = false,
                        isMapCollapsed = false,
                        onNaughtyButtonClick = {},
                        permissionStatus = PermissionStatus.Granted,
                        onPermissionGranted = {},
                        onPermissionNotGranted = {},
                        onPermissionDenied = {},
                        uiEventFlow = emptyFlow(),
                        launchLocationPermissionRequest = {},
                        openAppSettings = {},
                        hideBottomSheet = {},
                        expandBottomSheet = {},
                        partialExpandBottomSheet = {},
                        partialExpandInfoSheet = {},
                        hideInfoSheet = {},
                        bottomSheetScaffoldState = rememberBottomSheetScaffoldState(),
                        infoSheetScaffoldState = rememberModalBottomSheetState(),
                        isAboutSheetVisible = false,
                        onTabSelected = {},
                        onSearchResultClick = {},
                        onSearchFieldFocusChange = {},
                        onFavoriteClick = {},
                        onAppBarInfoButtonClick = {},
                        isDestinationSheetSwipeEnabled = true,
                        offsetFlowFactory = testOffsetFlowFactory,
                        onListNameHeaderClick = { },
                    )
                }
            }

            onNodeWithTag(SCAFFOLD_TAG).assertIsDisplayed()
            onNodeWithTag(TOP_APP_BAR_TAG).assertIsDisplayed()
            onNodeWithTag(PROGRESS_TAG).assertIsDisplayed()
            onNodeWithTag(ERROR_TAG).assertDoesNotExist()
            onNodeWithTag(ORIGIN_LIST_CONTENT_TAG).assertDoesNotExist()
        }

    @Test
    fun `scaffold and top app bar are always displayed`() =
        runComposeUiTest {
            setContent {
                CompositionLocalProvider(LocalViewModelStoreOwner provides testViewModelStoreOwner) {
                    FindUi(
                        titleMobilityNetworkName = "",
                        statusBarText = null,
                        statusBarBackgroundColor = Color.Unspecified,
                        isProgressIndicatorVisible = false,
                        isClearFloatingActionButtonVisible = false,
                        isEditFavoriteListFloatingActionButtonVisible = false,
                        onEditFavoriteListFloatingActionButtonClick = { },
                        onSavePendingFavoriteChangesClick = { },
                        onDiscardPendingFavoriteChangesClick = { },
                        isFavoriteListConfirmFabVisible = false,
                        isFavoriteListDiscardFabVisible = false,
                        onClearButtonClick = {},
                        isRefreshFabEnable = false,
                        isRefreshFloatingActionButtonVisible = false,
                        isRefreshFabCircularAnimation = false,
                        onRefreshButtonClick = {},
                        isErrorMessageVisible = false,
                        errorMessage = null,
                        isNaughtyButtonVisible = false,
                        isTripOriginRecapVisible = false,
                        isMapCollapsed = false,
                        onNaughtyButtonClick = {},
                        permissionStatus = PermissionStatus.Granted,
                        onPermissionGranted = {},
                        onPermissionNotGranted = {},
                        onPermissionDenied = {},
                        uiEventFlow = emptyFlow(),
                        launchLocationPermissionRequest = {},
                        openAppSettings = {},
                        hideBottomSheet = {},
                        expandBottomSheet = {},
                        partialExpandBottomSheet = {},
                        partialExpandInfoSheet = {},
                        hideInfoSheet = {},
                        bottomSheetScaffoldState = rememberBottomSheetScaffoldState(),
                        infoSheetScaffoldState = rememberModalBottomSheetState(),
                        isAboutSheetVisible = false,
                        onTabSelected = {},
                        onSearchResultClick = {},
                        onSearchFieldFocusChange = {},
                        onFavoriteClick = {},
                        onAppBarInfoButtonClick = {},
                        isDestinationSheetSwipeEnabled = true,
                        offsetFlowFactory = testOffsetFlowFactory,
                        onListNameHeaderClick = { },
                    )
                }
            }

            onNodeWithTag(SCAFFOLD_TAG).assertIsDisplayed()
            onNodeWithTag(TOP_APP_BAR_TAG).assertIsDisplayed()
        }

    // ---------- FABs ----------

    @Test
    fun `clear and refresh FABs visible show both buttons`() =
        runComposeUiTest {
            setContent {
                CompositionLocalProvider(LocalViewModelStoreOwner provides testViewModelStoreOwner) {
                    FindUi(
                        titleMobilityNetworkName = "",
                        statusBarText = null,
                        statusBarBackgroundColor = Color.Unspecified,
                        isProgressIndicatorVisible = false,
                        isClearFloatingActionButtonVisible = true,
                        isEditFavoriteListFloatingActionButtonVisible = false,
                        onEditFavoriteListFloatingActionButtonClick = { },
                        onSavePendingFavoriteChangesClick = { },
                        onDiscardPendingFavoriteChangesClick = { },
                        isFavoriteListConfirmFabVisible = false,
                        isFavoriteListDiscardFabVisible = false,
                        onClearButtonClick = {},
                        isRefreshFabEnable = true,
                        isRefreshFloatingActionButtonVisible = true,
                        isRefreshFabCircularAnimation = false,
                        onRefreshButtonClick = {},
                        isErrorMessageVisible = false,
                        errorMessage = null,
                        isNaughtyButtonVisible = false,
                        isTripOriginRecapVisible = false,
                        isMapCollapsed = false,
                        onNaughtyButtonClick = {},
                        permissionStatus = PermissionStatus.Granted,
                        onPermissionGranted = {},
                        onPermissionNotGranted = {},
                        onPermissionDenied = {},
                        uiEventFlow = emptyFlow(),
                        launchLocationPermissionRequest = {},
                        openAppSettings = {},
                        hideBottomSheet = {},
                        expandBottomSheet = {},
                        partialExpandBottomSheet = {},
                        partialExpandInfoSheet = {},
                        hideInfoSheet = {},
                        bottomSheetScaffoldState = rememberBottomSheetScaffoldState(),
                        infoSheetScaffoldState = rememberModalBottomSheetState(),
                        isAboutSheetVisible = false,
                        onTabSelected = {},
                        onSearchResultClick = {},
                        onSearchFieldFocusChange = {},
                        onFavoriteClick = {},
                        onAppBarInfoButtonClick = {},
                        isDestinationSheetSwipeEnabled = true,
                        offsetFlowFactory = testOffsetFlowFactory,
                        onListNameHeaderClick = { },
                    )
                }
            }

            onNodeWithTag(CLEAR_BUTTON_TEST_TAG).assertIsDisplayed()
            onNodeWithTag(REFRESH_BUTTON_TEST_TAG).assertIsDisplayed()
        }

    @Test
    fun `only refresh visible shows refresh button and hides clear button`() =
        runComposeUiTest {
            setContent {
                CompositionLocalProvider(LocalViewModelStoreOwner provides testViewModelStoreOwner) {
                    FindUi(
                        titleMobilityNetworkName = "",
                        statusBarText = null,
                        statusBarBackgroundColor = Color.Unspecified,
                        isProgressIndicatorVisible = false,
                        isClearFloatingActionButtonVisible = false,
                        isEditFavoriteListFloatingActionButtonVisible = false,
                        onEditFavoriteListFloatingActionButtonClick = { },
                        onSavePendingFavoriteChangesClick = { },
                        onDiscardPendingFavoriteChangesClick = { },
                        isFavoriteListConfirmFabVisible = false,
                        isFavoriteListDiscardFabVisible = false,
                        onClearButtonClick = {},
                        isRefreshFabEnable = true,
                        isRefreshFloatingActionButtonVisible = true,
                        isRefreshFabCircularAnimation = false,
                        onRefreshButtonClick = {},
                        isErrorMessageVisible = false,
                        errorMessage = null,
                        isNaughtyButtonVisible = false,
                        isTripOriginRecapVisible = false,
                        isMapCollapsed = false,
                        onNaughtyButtonClick = {},
                        permissionStatus = PermissionStatus.Granted,
                        onPermissionGranted = {},
                        onPermissionNotGranted = {},
                        onPermissionDenied = {},
                        uiEventFlow = emptyFlow(),
                        launchLocationPermissionRequest = {},
                        openAppSettings = {},
                        hideBottomSheet = {},
                        expandBottomSheet = {},
                        partialExpandBottomSheet = {},
                        partialExpandInfoSheet = {},
                        hideInfoSheet = {},
                        bottomSheetScaffoldState = rememberBottomSheetScaffoldState(),
                        infoSheetScaffoldState = rememberModalBottomSheetState(),
                        isAboutSheetVisible = false,
                        onTabSelected = {},
                        onSearchResultClick = {},
                        onSearchFieldFocusChange = {},
                        onFavoriteClick = {},
                        onAppBarInfoButtonClick = {},
                        isDestinationSheetSwipeEnabled = true,
                        offsetFlowFactory = testOffsetFlowFactory,
                        onListNameHeaderClick = { },
                    )
                }
            }

            onNodeWithTag(CLEAR_BUTTON_TEST_TAG).assertDoesNotExist()
            onNodeWithTag(REFRESH_BUTTON_TEST_TAG).assertIsDisplayed()
        }

    @Test
    fun `no FABs visible hides both buttons`() =
        runComposeUiTest {
            setContent {
                CompositionLocalProvider(LocalViewModelStoreOwner provides testViewModelStoreOwner) {
                    FindUi(
                        titleMobilityNetworkName = "",
                        statusBarText = null,
                        statusBarBackgroundColor = Color.Unspecified,
                        isProgressIndicatorVisible = false,
                        isClearFloatingActionButtonVisible = false,
                        isEditFavoriteListFloatingActionButtonVisible = false,
                        onEditFavoriteListFloatingActionButtonClick = { },
                        onSavePendingFavoriteChangesClick = { },
                        onDiscardPendingFavoriteChangesClick = { },
                        isFavoriteListConfirmFabVisible = false,
                        isFavoriteListDiscardFabVisible = false,
                        onClearButtonClick = {},
                        isRefreshFabEnable = false,
                        isRefreshFloatingActionButtonVisible = false,
                        isRefreshFabCircularAnimation = false,
                        onRefreshButtonClick = {},
                        isErrorMessageVisible = false,
                        errorMessage = null,
                        isNaughtyButtonVisible = false,
                        isTripOriginRecapVisible = false,
                        isMapCollapsed = false,
                        onNaughtyButtonClick = {},
                        permissionStatus = PermissionStatus.Granted,
                        onPermissionGranted = {},
                        onPermissionNotGranted = {},
                        onPermissionDenied = {},
                        uiEventFlow = emptyFlow(),
                        launchLocationPermissionRequest = {},
                        openAppSettings = {},
                        hideBottomSheet = {},
                        expandBottomSheet = {},
                        partialExpandBottomSheet = {},
                        partialExpandInfoSheet = {},
                        hideInfoSheet = {},
                        bottomSheetScaffoldState = rememberBottomSheetScaffoldState(),
                        infoSheetScaffoldState = rememberModalBottomSheetState(),
                        isAboutSheetVisible = false,
                        onTabSelected = {},
                        onSearchResultClick = {},
                        onSearchFieldFocusChange = {},
                        onFavoriteClick = {},
                        onAppBarInfoButtonClick = {},
                        isDestinationSheetSwipeEnabled = true,
                        offsetFlowFactory = testOffsetFlowFactory,
                        onListNameHeaderClick = { },
                    )
                }
            }

            onNodeWithTag(CLEAR_BUTTON_TEST_TAG).assertDoesNotExist()
            onNodeWithTag(REFRESH_BUTTON_TEST_TAG).assertDoesNotExist()
        }

    @Test
    fun `clear button click calls onClearButtonClick`() =
        runComposeUiTest {
            var clearClicked = false
            setContent {
                CompositionLocalProvider(LocalViewModelStoreOwner provides testViewModelStoreOwner) {
                    FindUi(
                        titleMobilityNetworkName = "",
                        statusBarText = null,
                        statusBarBackgroundColor = Color.Unspecified,
                        isProgressIndicatorVisible = false,
                        isClearFloatingActionButtonVisible = true,
                        isEditFavoriteListFloatingActionButtonVisible = false,
                        onEditFavoriteListFloatingActionButtonClick = { },
                        onSavePendingFavoriteChangesClick = { },
                        onDiscardPendingFavoriteChangesClick = { },
                        isFavoriteListConfirmFabVisible = false,
                        isFavoriteListDiscardFabVisible = false,
                        onClearButtonClick = { clearClicked = true },
                        isRefreshFabEnable = false,
                        isRefreshFloatingActionButtonVisible = false,
                        isRefreshFabCircularAnimation = false,
                        onRefreshButtonClick = {},
                        isErrorMessageVisible = false,
                        errorMessage = null,
                        isNaughtyButtonVisible = false,
                        isTripOriginRecapVisible = false,
                        isMapCollapsed = false,
                        onNaughtyButtonClick = {},
                        permissionStatus = PermissionStatus.Granted,
                        onPermissionGranted = {},
                        onPermissionNotGranted = {},
                        onPermissionDenied = {},
                        uiEventFlow = emptyFlow(),
                        launchLocationPermissionRequest = {},
                        openAppSettings = {},
                        hideBottomSheet = {},
                        expandBottomSheet = {},
                        partialExpandBottomSheet = {},
                        partialExpandInfoSheet = {},
                        hideInfoSheet = {},
                        bottomSheetScaffoldState = rememberBottomSheetScaffoldState(),
                        infoSheetScaffoldState = rememberModalBottomSheetState(),
                        isAboutSheetVisible = false,
                        onTabSelected = {},
                        onSearchResultClick = {},
                        onSearchFieldFocusChange = {},
                        onFavoriteClick = {},
                        onAppBarInfoButtonClick = {},
                        isDestinationSheetSwipeEnabled = true,
                        offsetFlowFactory = testOffsetFlowFactory,
                        onListNameHeaderClick = { },
                    )
                }
            }

            onNodeWithTag(CLEAR_BUTTON_TEST_TAG)
                .assertIsDisplayed()
                .performClick()

            assertTrue(clearClicked, "Expected onClearButtonClick() to be invoked when clear FAB is clicked")
        }

    @Test
    fun `refresh button click calls onRefreshButtonClick`() =
        runComposeUiTest {
            var refreshClicked = false
            setContent {
                CompositionLocalProvider(LocalViewModelStoreOwner provides testViewModelStoreOwner) {
                    FindUi(
                        titleMobilityNetworkName = "",
                        statusBarText = null,
                        statusBarBackgroundColor = Color.Unspecified,
                        isProgressIndicatorVisible = false,
                        isClearFloatingActionButtonVisible = false,
                        isEditFavoriteListFloatingActionButtonVisible = false,
                        onEditFavoriteListFloatingActionButtonClick = { },
                        onSavePendingFavoriteChangesClick = { },
                        onDiscardPendingFavoriteChangesClick = { },
                        isFavoriteListConfirmFabVisible = false,
                        isFavoriteListDiscardFabVisible = false,
                        onClearButtonClick = {},
                        isRefreshFabEnable = true,
                        isRefreshFloatingActionButtonVisible = true,
                        isRefreshFabCircularAnimation = false,
                        onRefreshButtonClick = { refreshClicked = true },
                        isErrorMessageVisible = false,
                        errorMessage = null,
                        isNaughtyButtonVisible = false,
                        isTripOriginRecapVisible = false,
                        isMapCollapsed = false,
                        onNaughtyButtonClick = {},
                        permissionStatus = PermissionStatus.Granted,
                        onPermissionGranted = {},
                        onPermissionNotGranted = {},
                        onPermissionDenied = {},
                        uiEventFlow = emptyFlow(),
                        launchLocationPermissionRequest = {},
                        openAppSettings = {},
                        hideBottomSheet = {},
                        expandBottomSheet = {},
                        partialExpandBottomSheet = {},
                        partialExpandInfoSheet = {},
                        hideInfoSheet = {},
                        bottomSheetScaffoldState = rememberBottomSheetScaffoldState(),
                        infoSheetScaffoldState = rememberModalBottomSheetState(),
                        isAboutSheetVisible = false,
                        onTabSelected = {},
                        onSearchResultClick = {},
                        onSearchFieldFocusChange = {},
                        onFavoriteClick = {},
                        onAppBarInfoButtonClick = {},
                        isDestinationSheetSwipeEnabled = true,
                        offsetFlowFactory = testOffsetFlowFactory,
                        onListNameHeaderClick = { },
                    )
                }
            }

            onNodeWithTag(REFRESH_BUTTON_TEST_TAG)
                .assertIsDisplayed()
                .performClick()

            assertTrue(refreshClicked, "Expected onRefreshButtonClick() to be invoked when refresh FAB is clicked")
        }

    // ---------- Trip origin recap ----------

    @Test
    fun `trip origin recap visible shows card with correct tag`() =
        runComposeUiTest {
            setContent {
                CompositionLocalProvider(LocalViewModelStoreOwner provides testViewModelStoreOwner) {
                    FindUi(
                        titleMobilityNetworkName = "",
                        statusBarText = null,
                        statusBarBackgroundColor = Color.Unspecified,
                        isProgressIndicatorVisible = false,
                        isClearFloatingActionButtonVisible = false,
                        isEditFavoriteListFloatingActionButtonVisible = false,
                        onEditFavoriteListFloatingActionButtonClick = { },
                        onSavePendingFavoriteChangesClick = { },
                        onDiscardPendingFavoriteChangesClick = { },
                        isFavoriteListConfirmFabVisible = false,
                        isFavoriteListDiscardFabVisible = false,
                        onClearButtonClick = {},
                        isRefreshFabEnable = false,
                        isRefreshFloatingActionButtonVisible = false,
                        isRefreshFabCircularAnimation = false,
                        onRefreshButtonClick = {},
                        isErrorMessageVisible = false,
                        errorMessage = null,
                        isNaughtyButtonVisible = false,
                        isTripOriginRecapVisible = true,
                        isMapCollapsed = false,
                        onNaughtyButtonClick = {},
                        permissionStatus = PermissionStatus.Granted,
                        onPermissionGranted = {},
                        onPermissionNotGranted = {},
                        onPermissionDenied = {},
                        uiEventFlow = emptyFlow(),
                        launchLocationPermissionRequest = {},
                        openAppSettings = {},
                        hideBottomSheet = {},
                        expandBottomSheet = {},
                        partialExpandBottomSheet = {},
                        partialExpandInfoSheet = {},
                        hideInfoSheet = {},
                        bottomSheetScaffoldState = rememberBottomSheetScaffoldState(),
                        infoSheetScaffoldState = rememberModalBottomSheetState(),
                        isAboutSheetVisible = false,
                        onTabSelected = {},
                        onSearchResultClick = {},
                        onSearchFieldFocusChange = {},
                        onFavoriteClick = {},
                        onAppBarInfoButtonClick = {},
                        isDestinationSheetSwipeEnabled = true,
                        offsetFlowFactory = testOffsetFlowFactory,
                        onListNameHeaderClick = { },
                    )
                }
            }

            waitForIdle()
            onNodeWithTag(TRIP_ORIGIN_RECAP_TAG).assertIsDisplayed()
        }

    @Test
    fun `trip origin recap not visible does not show card`() =
        runComposeUiTest {
            setContent {
                CompositionLocalProvider(LocalViewModelStoreOwner provides testViewModelStoreOwner) {
                    FindUi(
                        titleMobilityNetworkName = "",
                        statusBarText = null,
                        statusBarBackgroundColor = Color.Unspecified,
                        isProgressIndicatorVisible = false,
                        isClearFloatingActionButtonVisible = false,
                        isEditFavoriteListFloatingActionButtonVisible = false,
                        onEditFavoriteListFloatingActionButtonClick = { },
                        onSavePendingFavoriteChangesClick = { },
                        onDiscardPendingFavoriteChangesClick = { },
                        isFavoriteListConfirmFabVisible = false,
                        isFavoriteListDiscardFabVisible = false,
                        onClearButtonClick = {},
                        isRefreshFabEnable = false,
                        isRefreshFloatingActionButtonVisible = false,
                        isRefreshFabCircularAnimation = false,
                        onRefreshButtonClick = {},
                        isErrorMessageVisible = false,
                        errorMessage = null,
                        isNaughtyButtonVisible = false,
                        isTripOriginRecapVisible = false,
                        isMapCollapsed = false,
                        onNaughtyButtonClick = {},
                        permissionStatus = PermissionStatus.Granted,
                        onPermissionGranted = {},
                        onPermissionNotGranted = {},
                        onPermissionDenied = {},
                        uiEventFlow = emptyFlow(),
                        launchLocationPermissionRequest = {},
                        openAppSettings = {},
                        hideBottomSheet = {},
                        expandBottomSheet = {},
                        partialExpandBottomSheet = {},
                        partialExpandInfoSheet = {},
                        hideInfoSheet = {},
                        bottomSheetScaffoldState = rememberBottomSheetScaffoldState(),
                        infoSheetScaffoldState = rememberModalBottomSheetState(),
                        isAboutSheetVisible = false,
                        onTabSelected = {},
                        onSearchResultClick = {},
                        onSearchFieldFocusChange = {},
                        onFavoriteClick = {},
                        onAppBarInfoButtonClick = {},
                        isDestinationSheetSwipeEnabled = true,
                        offsetFlowFactory = testOffsetFlowFactory,
                        onListNameHeaderClick = { },
                    )
                }
            }

            waitForIdle()
            onNodeWithTag(TRIP_ORIGIN_RECAP_TAG).assertDoesNotExist()
        }
}
