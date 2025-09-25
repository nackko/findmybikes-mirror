/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city
 *
 * Created on July 17, 2025 by nackko.
 */

package city.ludos.findmybikes.feature.find.ui

import androidx.compose.material3.ExperimentalMaterial3Api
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
import city.ludos.findmybikes.core.appstate.domain.usecase.GetTabSelectionFlowUseCase
import city.ludos.findmybikes.core.appstate.domain.usecase.IsFavoriteListInEditModeUseCase
import city.ludos.findmybikes.core.appstate.domain.usecase.SetEditingFavoriteIdUseCase
import city.ludos.findmybikes.core.domain.appstate.repository.AppStateRepositoryInterface
import city.ludos.findmybikes.core.domain.favorite.entity.Favorite
import city.ludos.findmybikes.core.domain.favorite.repository.FavoriteRepositoryInterface
import city.ludos.findmybikes.core.domain.list.usecase.GetRowStylingUseCase
import city.ludos.findmybikes.core.domain.list.usecase.RowStylingStrategy
import city.ludos.findmybikes.core.domain.location.entity.Coordinates
import city.ludos.findmybikes.core.domain.location.repository.LocationRepositoryInterface
import city.ludos.findmybikes.core.favorite.domain.usecase.AddFavoriteUseCase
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
import city.ludos.findmybikes.feature.find.ui.component.ADD_FAVORITE_BUTTON_TEST_TAG
import city.ludos.findmybikes.feature.find.ui.component.CLEAR_BUTTON_TEST_TAG
import city.ludos.findmybikes.feature.find.ui.component.TRIP_ORIGIN_RECAP_TAG
import city.ludos.findmybikes.feature.find.ui.component.TRIP_RECAP_VIEW_TEST_TAG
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

    /**
     * Minimal Koin graph to satisfy the DestinationSheetViewModel used inside FindUi's sheet.
     * We deliberately keep extras (map/rows/originlist) so other UI bits with tags render safely too.
     */
    private fun createKoinApp(): KoinApplication =
        koinApplication {
            modules(
                module {
                    // Scopes/util
                    single<CoroutineScope> { TestScope() }

                    // Repositories
                    single<MobilityRepositoryInterface> {
                        FakeSuccessMobilityRepository(
                            stationList = dummyMobilityNetworkSingleStation().stationList,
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

                    // AppState use cases required by DestinationSheetViewModel
                    single { IsFavoriteListInEditModeUseCase(repository = get()) }
                    single { SetEditingFavoriteIdUseCase(repository = get()) }
                    single { GetEditingFavoriteIdUseCase(repository = get()) } // harmless (FindView uses it)

                    // A repo instance some parts reference directly (kept from prior setup)
                    single {
                        FakeFavoriteRepository(
                            toFavorite = { dest ->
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
                            },
                        )
                    }

                    // Styling strategies (safe defaults so dependent comps can render)
                    single<RowStylingStrategy> { DefaultRowStylingStrategy() }
                    single<MarkerStylingStrategy> { DefaultMarkerStylingStrategy() }
                    single<TripOriginRecapStylingStrategy> { DefaultTripOriginRecapStylingStrategy() }

                    // Use cases used by DestinationSheetViewModel
                    single { GetCurrentMobilityNetworkDetailsFlowUseCase(repository = get()) }
                    single { GetSearchStateFlowUseCase(repository = get()) }
                    single { SubmitSearchQueryUseCase(repository = get()) }
                    single { GetFavoriteListFlowUseCase(repository = get()) }

                    // (Optional) other use cases referenced by other UI bits (kept to avoid crashes)
                    single { GetCurrentMobilityNetworkStationListFlowUseCase(repository = get()) }
                    single { GetUserOriginFlowUseCase(repository = get()) }
                    single { GetRowStylingUseCase(stylingStrategy = get()) }
                    single { GetMarkerStylingUseCase(stylingStrategy = get()) }
                    single { GetTabSelectionFlowUseCase(repository = get()) }
                    single { GetTripDestinationFlowUseCase(repository = get()) }
                    single { SetTripDestinationUseCase(repository = get()) }
                    single { SetTripDestinationStationUseCase(repository = get()) }
                    single { GetTripOriginStationFlowUseCase(repository = get()) }
                    single { GetCurrentMobilityNetworkDetailsFlowUseCase(repository = get()) }
                    single {
                        RefreshMobilityNetworkStatusUseCase(
                            mobilityRepository = get(),
                            appStateRepository = get(),
                        )
                    }
                    single { GetTripOriginRecapStylingUseCase(stylingStrategy = get()) }
                    single {
                        GetTripFlowUseCase(
                            getUserOriginFlowUseCase = get(),
                            getTripOriginStationFlowUseCase = get(),
                            getTripDestinationStationFlowUseCase = get(),
                            getTripDestinationFlowUseCase = get(),
                        )
                    }
                    single { GetTripDestinationStationFlowUseCase(repository = get()) }
                    single { GetStationStatusByIdFlowUseCase(repository = get()) }
                    single {
                        Get20BestTripListUseCaseFlow(
                            getUserOriginFlowUseCase = get(),
                            getCurrentMobilityNetworkStationListFlowUseCase = get(),
                            getTripDestinationUseCase = get(),
                            scope = get(),
                        )
                    }
                    single {
                        OriginListViewModel(
                            getCurrentMobilityNetworkStationListFlowUseCase = get(),
                            getUserOriginFlowUseCase = get(),
                            getRowStylingUseCase = get(),
                            refreshMobilityNetworkStatusUseCase = get(),
                            getTripOriginStationFlowUseCase = get(),
                            setTripOriginStationUseCase = get(),
                            getCurrentMobilityNetworkDetailsFlowUseCase = get(),
                            get20BestTripListUseCaseFlow = get(),
                            getTripDestinationUseCase = get(),
                            isFavoriteDestinationFlowUseCase = get(),
                            getStationStatusByIdFlowUseCase = get(),
                            getTripDestinationStationFlowUseCase = get(),
                        )
                    }
                    single { GetCurrentMobilityNetworkIdUseCase(repository = get()) }
                    single { OpenNavigationAppUseCase() }
                    single { IsFavoriteDestinationFlowUseCase(repository = get()) }
                    single { SetPendingFavoriteChangesUseCase(repository = get()) }
                    single { HasPendingFavoriteChangesUseCase(repository = get()) }
                    single { AddFavoriteUseCase(repository = get()) }
                },
            )
        }

    @BeforeTest
    fun setUp() {
        startKoin(createKoinApp())
    }

    @AfterTest
    fun tearDown() {
        stopKoin()
    }

    // ---- Test-only offset factory that never calls requireOffset() ----
    private val testOffsetFlowFactory:
        (androidx.compose.material3.SheetState) -> kotlinx.coroutines.flow.Flow<Float> =
        { _ -> flowOf(0f) } // single harmless value; avoids reading requireOffset() before layout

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
                        isAddToFavoriteFloatingActionButtonVisible = false,
                        onClearButtonClick = {},
                        onAddFavoriteButtonClick = {},
                        isErrorMessageVisible = false,
                        errorMessage = null,
                        isNaughtyButtonVisible = true,
                        isTripRecapVisible = false,
                        isTripOriginRecapVisible = false,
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
                        isInfoSheetVisible = false,
                        onTabSelected = {},
                        onSearchResultClick = {},
                        onSearchFieldFocusChange = {},
                        onFavoriteClick = {},
                        onAppBarInfoButtonClick = {},
                        isEditFavoriteListFloatingActionButtonVisible = false,
                        onEditFavoriteListFloatingActionButtonClick = { },
                        onSavePendingFavoriteChangesClick = { },
                        onDiscardPendingFavoriteChangesClick = { },
                        isFavoriteListSaveFabVisible = false,
                        isFavoriteListDiscardFabVisible = false,
                        isDestinationSheetSwipeEnabled = true,
                        offsetFlowFactory = testOffsetFlowFactory,
                    )
                }
            }

            onNodeWithTag(NAUGHTY_BUTTON_TAG).assertIsDisplayed()
        }

    @Test
    fun `UI event flow with LaunchLocationPermissionRequest calls launchLocationPermissionRequest`() =
        runComposeUiTest {
            var launchLocationPermissionRequestCalled = false

            setContent {
                CompositionLocalProvider(LocalViewModelStoreOwner provides testViewModelStoreOwner) {
                    FindUi(
                        titleMobilityNetworkName = "",
                        statusBarText = null,
                        statusBarBackgroundColor = Color.Unspecified,
                        isProgressIndicatorVisible = false,
                        isClearFloatingActionButtonVisible = false,
                        isAddToFavoriteFloatingActionButtonVisible = false,
                        onClearButtonClick = {},
                        onAddFavoriteButtonClick = {},
                        isErrorMessageVisible = false,
                        errorMessage = null,
                        isNaughtyButtonVisible = false,
                        isTripRecapVisible = false,
                        isTripOriginRecapVisible = false,
                        onNaughtyButtonClick = {},
                        permissionStatus = PermissionStatus.Granted,
                        onPermissionGranted = {},
                        onPermissionNotGranted = {},
                        onPermissionDenied = {},
                        uiEventFlow = flowOf(FindUiEvent.LaunchLocationPermissionRequest),
                        launchLocationPermissionRequest = { launchLocationPermissionRequestCalled = true },
                        openAppSettings = {},
                        hideBottomSheet = {},
                        expandBottomSheet = {},
                        partialExpandBottomSheet = {},
                        partialExpandInfoSheet = {},
                        hideInfoSheet = {},
                        bottomSheetScaffoldState = rememberBottomSheetScaffoldState(),
                        infoSheetScaffoldState = rememberModalBottomSheetState(),
                        isInfoSheetVisible = false,
                        onTabSelected = {},
                        onSearchResultClick = {},
                        onSearchFieldFocusChange = {},
                        onFavoriteClick = {},
                        onAppBarInfoButtonClick = {},
                        isEditFavoriteListFloatingActionButtonVisible = false,
                        onEditFavoriteListFloatingActionButtonClick = { },
                        onSavePendingFavoriteChangesClick = { },
                        onDiscardPendingFavoriteChangesClick = { },
                        isFavoriteListSaveFabVisible = false,
                        isFavoriteListDiscardFabVisible = false,
                        isDestinationSheetSwipeEnabled = true,
                        offsetFlowFactory = testOffsetFlowFactory,
                    )
                }
            }

            waitForIdle()
            assertTrue(launchLocationPermissionRequestCalled, "Expected launchLocationPermissionRequest() to be called")
        }

    @Test
    fun `UI event flow with OpenAppSettings calls openAppSettings`() =
        runComposeUiTest {
            var openAppSettingsCalled = false

            setContent {
                CompositionLocalProvider(LocalViewModelStoreOwner provides testViewModelStoreOwner) {
                    FindUi(
                        titleMobilityNetworkName = "",
                        statusBarText = null,
                        statusBarBackgroundColor = Color.Unspecified,
                        isProgressIndicatorVisible = false,
                        isClearFloatingActionButtonVisible = false,
                        isAddToFavoriteFloatingActionButtonVisible = false,
                        onClearButtonClick = {},
                        onAddFavoriteButtonClick = {},
                        isErrorMessageVisible = false,
                        errorMessage = null,
                        isNaughtyButtonVisible = false,
                        isTripRecapVisible = false,
                        isTripOriginRecapVisible = false,
                        onNaughtyButtonClick = {},
                        permissionStatus = PermissionStatus.Granted,
                        onPermissionGranted = {},
                        onPermissionNotGranted = {},
                        onPermissionDenied = {},
                        uiEventFlow = flowOf(FindUiEvent.OpenAppSettings),
                        launchLocationPermissionRequest = {},
                        openAppSettings = { openAppSettingsCalled = true },
                        hideBottomSheet = {},
                        expandBottomSheet = {},
                        partialExpandBottomSheet = {},
                        partialExpandInfoSheet = {},
                        hideInfoSheet = {},
                        bottomSheetScaffoldState = rememberBottomSheetScaffoldState(),
                        infoSheetScaffoldState = rememberModalBottomSheetState(),
                        isInfoSheetVisible = false,
                        onTabSelected = {},
                        onSearchResultClick = {},
                        onSearchFieldFocusChange = {},
                        onFavoriteClick = {},
                        onAppBarInfoButtonClick = {},
                        isEditFavoriteListFloatingActionButtonVisible = false,
                        onEditFavoriteListFloatingActionButtonClick = { },
                        onSavePendingFavoriteChangesClick = { },
                        onDiscardPendingFavoriteChangesClick = { },
                        isFavoriteListSaveFabVisible = false,
                        isFavoriteListDiscardFabVisible = false,
                        isDestinationSheetSwipeEnabled = true,
                        offsetFlowFactory = testOffsetFlowFactory,
                    )
                }
            }

            waitForIdle()
            assertTrue(openAppSettingsCalled, "Expected openAppSettings() to be called")
        }

    @Test
    fun `UI event flow with HideBottomSheet calls hideBottomSheet`() =
        runComposeUiTest {
            var hideBottomSheetCalled = false

            setContent {
                CompositionLocalProvider(LocalViewModelStoreOwner provides testViewModelStoreOwner) {
                    FindUi(
                        titleMobilityNetworkName = "",
                        statusBarText = null,
                        statusBarBackgroundColor = Color.Unspecified,
                        isProgressIndicatorVisible = false,
                        isClearFloatingActionButtonVisible = false,
                        isAddToFavoriteFloatingActionButtonVisible = false,
                        onClearButtonClick = {},
                        onAddFavoriteButtonClick = {},
                        isErrorMessageVisible = false,
                        errorMessage = null,
                        isNaughtyButtonVisible = false,
                        isTripRecapVisible = false,
                        isTripOriginRecapVisible = false,
                        onNaughtyButtonClick = {},
                        permissionStatus = PermissionStatus.Granted,
                        onPermissionGranted = {},
                        onPermissionNotGranted = {},
                        onPermissionDenied = {},
                        uiEventFlow = flowOf(FindUiEvent.HideBottomSheet),
                        launchLocationPermissionRequest = {},
                        openAppSettings = {},
                        hideBottomSheet = { hideBottomSheetCalled = true },
                        expandBottomSheet = {},
                        partialExpandBottomSheet = {},
                        partialExpandInfoSheet = {},
                        hideInfoSheet = {},
                        bottomSheetScaffoldState = rememberBottomSheetScaffoldState(),
                        infoSheetScaffoldState = rememberModalBottomSheetState(),
                        isInfoSheetVisible = false,
                        onTabSelected = {},
                        onSearchResultClick = {},
                        onSearchFieldFocusChange = {},
                        onFavoriteClick = {},
                        onAppBarInfoButtonClick = {},
                        isEditFavoriteListFloatingActionButtonVisible = false,
                        onEditFavoriteListFloatingActionButtonClick = { },
                        onSavePendingFavoriteChangesClick = { },
                        onDiscardPendingFavoriteChangesClick = { },
                        isFavoriteListSaveFabVisible = false,
                        isFavoriteListDiscardFabVisible = false,
                        isDestinationSheetSwipeEnabled = true,
                        offsetFlowFactory = testOffsetFlowFactory,
                    )
                }
            }

            waitForIdle()
            assertTrue(hideBottomSheetCalled, "Expected hideBottomSheet() to be called")
        }

    @Test
    fun `UI event flow with ExpandBottomSheet calls expandBottomSheet`() =
        runComposeUiTest {
            var expandBottomSheetCalled = false

            setContent {
                CompositionLocalProvider(LocalViewModelStoreOwner provides testViewModelStoreOwner) {
                    FindUi(
                        titleMobilityNetworkName = "",
                        statusBarText = null,
                        statusBarBackgroundColor = Color.Unspecified,
                        isProgressIndicatorVisible = false,
                        isClearFloatingActionButtonVisible = false,
                        isAddToFavoriteFloatingActionButtonVisible = false,
                        onClearButtonClick = {},
                        onAddFavoriteButtonClick = {},
                        isErrorMessageVisible = false,
                        errorMessage = null,
                        isNaughtyButtonVisible = false,
                        isTripRecapVisible = false,
                        isTripOriginRecapVisible = false,
                        onNaughtyButtonClick = {},
                        permissionStatus = PermissionStatus.Granted,
                        onPermissionGranted = {},
                        onPermissionNotGranted = {},
                        onPermissionDenied = {},
                        uiEventFlow = flowOf(FindUiEvent.ExpandBottomSheet),
                        launchLocationPermissionRequest = {},
                        openAppSettings = {},
                        hideBottomSheet = {},
                        expandBottomSheet = { expandBottomSheetCalled = true },
                        partialExpandBottomSheet = {},
                        partialExpandInfoSheet = {},
                        hideInfoSheet = {},
                        bottomSheetScaffoldState = rememberBottomSheetScaffoldState(),
                        infoSheetScaffoldState = rememberModalBottomSheetState(),
                        isInfoSheetVisible = false,
                        onTabSelected = {},
                        onSearchResultClick = {},
                        onSearchFieldFocusChange = {},
                        onFavoriteClick = {},
                        onAppBarInfoButtonClick = {},
                        isEditFavoriteListFloatingActionButtonVisible = false,
                        onEditFavoriteListFloatingActionButtonClick = { },
                        onSavePendingFavoriteChangesClick = { },
                        onDiscardPendingFavoriteChangesClick = { },
                        isFavoriteListSaveFabVisible = false,
                        isFavoriteListDiscardFabVisible = false,
                        isDestinationSheetSwipeEnabled = true,
                        offsetFlowFactory = testOffsetFlowFactory,
                    )
                }
            }

            waitForIdle()
            assertTrue(expandBottomSheetCalled, "Expected expandBottomSheet() to be called")
        }

    @Test
    fun `UI event flow with PartialExpandBottomSheet calls partialExpandBottomSheet`() =
        runComposeUiTest {
            var partialExpandBottomSheetCalled = false

            setContent {
                CompositionLocalProvider(LocalViewModelStoreOwner provides testViewModelStoreOwner) {
                    FindUi(
                        titleMobilityNetworkName = "",
                        statusBarText = null,
                        statusBarBackgroundColor = Color.Unspecified,
                        isProgressIndicatorVisible = false,
                        isClearFloatingActionButtonVisible = false,
                        isAddToFavoriteFloatingActionButtonVisible = false,
                        onClearButtonClick = {},
                        onAddFavoriteButtonClick = {},
                        isErrorMessageVisible = false,
                        errorMessage = null,
                        isNaughtyButtonVisible = false,
                        isTripRecapVisible = false,
                        isTripOriginRecapVisible = false,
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
                        partialExpandBottomSheet = { partialExpandBottomSheetCalled = true },
                        partialExpandInfoSheet = {},
                        hideInfoSheet = {},
                        bottomSheetScaffoldState = rememberBottomSheetScaffoldState(),
                        infoSheetScaffoldState = rememberModalBottomSheetState(),
                        isInfoSheetVisible = false,
                        onTabSelected = {},
                        onSearchResultClick = {},
                        onSearchFieldFocusChange = {},
                        onFavoriteClick = {},
                        onAppBarInfoButtonClick = {},
                        isEditFavoriteListFloatingActionButtonVisible = false,
                        onEditFavoriteListFloatingActionButtonClick = { },
                        onSavePendingFavoriteChangesClick = { },
                        onDiscardPendingFavoriteChangesClick = { },
                        isFavoriteListSaveFabVisible = false,
                        isFavoriteListDiscardFabVisible = false,
                        isDestinationSheetSwipeEnabled = true,
                        offsetFlowFactory = testOffsetFlowFactory,
                    )
                }
            }

            waitForIdle()
            assertTrue(partialExpandBottomSheetCalled, "Expected partialExpandBottomSheet() to be called")
        }

    @Test
    fun `UI event flow with PartiallyExpandInfoSheet calls partialExpandInfoSheet`() =
        runComposeUiTest {
            var partialExpandInfoSheetCalled = false

            setContent {
                CompositionLocalProvider(LocalViewModelStoreOwner provides testViewModelStoreOwner) {
                    FindUi(
                        titleMobilityNetworkName = "",
                        statusBarText = null,
                        statusBarBackgroundColor = Color.Unspecified,
                        isProgressIndicatorVisible = false,
                        isClearFloatingActionButtonVisible = false,
                        isAddToFavoriteFloatingActionButtonVisible = false,
                        onClearButtonClick = {},
                        onAddFavoriteButtonClick = {},
                        isErrorMessageVisible = false,
                        errorMessage = null,
                        isNaughtyButtonVisible = false,
                        isTripRecapVisible = false,
                        isTripOriginRecapVisible = false,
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
                        partialExpandInfoSheet = { partialExpandInfoSheetCalled = true },
                        hideInfoSheet = {},
                        bottomSheetScaffoldState = rememberBottomSheetScaffoldState(),
                        infoSheetScaffoldState = rememberModalBottomSheetState(),
                        isInfoSheetVisible = false,
                        onTabSelected = {},
                        onSearchResultClick = {},
                        onSearchFieldFocusChange = {},
                        onFavoriteClick = {},
                        onAppBarInfoButtonClick = {},
                        isEditFavoriteListFloatingActionButtonVisible = false,
                        onEditFavoriteListFloatingActionButtonClick = { },
                        onSavePendingFavoriteChangesClick = { },
                        onDiscardPendingFavoriteChangesClick = { },
                        isFavoriteListSaveFabVisible = false,
                        isFavoriteListDiscardFabVisible = false,
                        isDestinationSheetSwipeEnabled = true,
                        offsetFlowFactory = testOffsetFlowFactory,
                    )
                }
            }

            waitForIdle()
            assertTrue(partialExpandInfoSheetCalled, "Expected partialExpandInfoSheet() to be called")
        }

    @Test
    fun `when permission not granted triggers onPermissionNotGranted`() =
        runComposeUiTest {
            var onPermissionNotGrantedCalled = false

            setContent {
                CompositionLocalProvider(LocalViewModelStoreOwner provides testViewModelStoreOwner) {
                    FindUi(
                        titleMobilityNetworkName = "",
                        statusBarText = null,
                        statusBarBackgroundColor = Color.Unspecified,
                        isProgressIndicatorVisible = false,
                        isClearFloatingActionButtonVisible = false,
                        isAddToFavoriteFloatingActionButtonVisible = false,
                        onClearButtonClick = {},
                        onAddFavoriteButtonClick = {},
                        isErrorMessageVisible = false,
                        errorMessage = null,
                        isNaughtyButtonVisible = false,
                        isTripRecapVisible = false,
                        isTripOriginRecapVisible = false,
                        onNaughtyButtonClick = {},
                        permissionStatus = PermissionStatus.Denied(shouldShowRationale = false),
                        onPermissionGranted = {},
                        onPermissionNotGranted = { onPermissionNotGrantedCalled = true },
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
                        isInfoSheetVisible = false,
                        onTabSelected = {},
                        onSearchResultClick = {},
                        onSearchFieldFocusChange = {},
                        onFavoriteClick = {},
                        onAppBarInfoButtonClick = {},
                        isEditFavoriteListFloatingActionButtonVisible = false,
                        onEditFavoriteListFloatingActionButtonClick = { },
                        onSavePendingFavoriteChangesClick = { },
                        onDiscardPendingFavoriteChangesClick = { },
                        isFavoriteListSaveFabVisible = false,
                        isFavoriteListDiscardFabVisible = false,
                        isDestinationSheetSwipeEnabled = true,
                        offsetFlowFactory = testOffsetFlowFactory,
                    )
                }
            }

            waitForIdle()
            assertTrue(onPermissionNotGrantedCalled, "Expected onPermissionNotGranted() to be called")
        }

    @Test // Granted path
    fun `when permission granted triggers onPermissionGranted`() =
        runComposeUiTest {
            var onPermissionGrantedCalled = false

            setContent {
                CompositionLocalProvider(LocalViewModelStoreOwner provides testViewModelStoreOwner) {
                    FindUi(
                        titleMobilityNetworkName = "",
                        statusBarText = null,
                        statusBarBackgroundColor = Color.Unspecified,
                        isProgressIndicatorVisible = false,
                        isClearFloatingActionButtonVisible = false,
                        isAddToFavoriteFloatingActionButtonVisible = false,
                        onClearButtonClick = {},
                        onAddFavoriteButtonClick = {},
                        isErrorMessageVisible = false,
                        errorMessage = null,
                        isNaughtyButtonVisible = false,
                        isTripRecapVisible = false,
                        isTripOriginRecapVisible = false,
                        onNaughtyButtonClick = {},
                        permissionStatus = PermissionStatus.Granted,
                        onPermissionGranted = { onPermissionGrantedCalled = true },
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
                        isInfoSheetVisible = false,
                        onTabSelected = {},
                        onSearchResultClick = {},
                        onSearchFieldFocusChange = {},
                        onFavoriteClick = {},
                        onAppBarInfoButtonClick = {},
                        isEditFavoriteListFloatingActionButtonVisible = false,
                        onEditFavoriteListFloatingActionButtonClick = { },
                        onSavePendingFavoriteChangesClick = { },
                        onDiscardPendingFavoriteChangesClick = { },
                        isFavoriteListSaveFabVisible = false,
                        isFavoriteListDiscardFabVisible = false,
                        isDestinationSheetSwipeEnabled = true,
                        offsetFlowFactory = testOffsetFlowFactory,
                    )
                }
            }

            waitForIdle()
            assertTrue(onPermissionGrantedCalled, "Expected onPermissionGranted() to be called when permission is granted")
        }

    @Test
    fun `naughty button click calls onNaughtyButtonClick`() =
        runComposeUiTest {
            var naughtyButtonClickCalled = false

            setContent {
                CompositionLocalProvider(LocalViewModelStoreOwner provides testViewModelStoreOwner) {
                    FindUi(
                        titleMobilityNetworkName = "",
                        statusBarText = null,
                        statusBarBackgroundColor = Color.Unspecified,
                        isProgressIndicatorVisible = false,
                        isClearFloatingActionButtonVisible = false,
                        isAddToFavoriteFloatingActionButtonVisible = false,
                        onClearButtonClick = {},
                        onAddFavoriteButtonClick = {},
                        isErrorMessageVisible = false,
                        errorMessage = null,
                        isNaughtyButtonVisible = true,
                        isTripRecapVisible = false,
                        isTripOriginRecapVisible = false,
                        onNaughtyButtonClick = { naughtyButtonClickCalled = true },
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
                        isInfoSheetVisible = false,
                        onTabSelected = {},
                        onSearchResultClick = {},
                        onSearchFieldFocusChange = {},
                        onFavoriteClick = {},
                        onAppBarInfoButtonClick = {},
                        isEditFavoriteListFloatingActionButtonVisible = false,
                        onEditFavoriteListFloatingActionButtonClick = { },
                        onSavePendingFavoriteChangesClick = { },
                        onDiscardPendingFavoriteChangesClick = { },
                        isFavoriteListSaveFabVisible = false,
                        isFavoriteListDiscardFabVisible = false,
                        isDestinationSheetSwipeEnabled = true,
                        offsetFlowFactory = testOffsetFlowFactory,
                    )
                }
            }

            onNodeWithTag(NAUGHTY_BUTTON_TAG)
                .assertIsDisplayed()
                .performClick()

            assertTrue(naughtyButtonClickCalled, "Expected onNaughtyButtonClick() to be called")
        }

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
                        isAddToFavoriteFloatingActionButtonVisible = false,
                        onClearButtonClick = {},
                        onAddFavoriteButtonClick = {},
                        isErrorMessageVisible = true,
                        errorMessage = "Oops, something went wrong",
                        isNaughtyButtonVisible = false,
                        isTripRecapVisible = false,
                        isTripOriginRecapVisible = false,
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
                        isInfoSheetVisible = false,
                        onTabSelected = {},
                        onSearchResultClick = {},
                        onSearchFieldFocusChange = {},
                        onFavoriteClick = {},
                        onAppBarInfoButtonClick = {},
                        isEditFavoriteListFloatingActionButtonVisible = false,
                        onEditFavoriteListFloatingActionButtonClick = { },
                        onSavePendingFavoriteChangesClick = { },
                        onDiscardPendingFavoriteChangesClick = { },
                        isFavoriteListSaveFabVisible = false,
                        isFavoriteListDiscardFabVisible = false,
                        isDestinationSheetSwipeEnabled = true,
                        offsetFlowFactory = testOffsetFlowFactory,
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
                        isAddToFavoriteFloatingActionButtonVisible = false,
                        onClearButtonClick = {},
                        onAddFavoriteButtonClick = {},
                        isErrorMessageVisible = false,
                        errorMessage = null,
                        isNaughtyButtonVisible = false,
                        isTripRecapVisible = false,
                        isTripOriginRecapVisible = false,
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
                        isInfoSheetVisible = false,
                        onTabSelected = {},
                        onSearchResultClick = {},
                        onSearchFieldFocusChange = {},
                        onFavoriteClick = {},
                        onAppBarInfoButtonClick = {},
                        isEditFavoriteListFloatingActionButtonVisible = false,
                        onEditFavoriteListFloatingActionButtonClick = { },
                        onSavePendingFavoriteChangesClick = { },
                        onDiscardPendingFavoriteChangesClick = { },
                        isFavoriteListSaveFabVisible = false,
                        isFavoriteListDiscardFabVisible = false,
                        isDestinationSheetSwipeEnabled = true,
                        offsetFlowFactory = testOffsetFlowFactory,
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
                        isAddToFavoriteFloatingActionButtonVisible = false,
                        onClearButtonClick = {},
                        onAddFavoriteButtonClick = {},
                        isErrorMessageVisible = false,
                        errorMessage = null,
                        isNaughtyButtonVisible = false,
                        isTripRecapVisible = false,
                        isTripOriginRecapVisible = false,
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
                        isInfoSheetVisible = false,
                        onTabSelected = {},
                        onSearchResultClick = {},
                        onSearchFieldFocusChange = {},
                        onFavoriteClick = {},
                        onAppBarInfoButtonClick = {},
                        isEditFavoriteListFloatingActionButtonVisible = false,
                        onEditFavoriteListFloatingActionButtonClick = { },
                        onSavePendingFavoriteChangesClick = { },
                        onDiscardPendingFavoriteChangesClick = { },
                        isFavoriteListSaveFabVisible = false,
                        isFavoriteListDiscardFabVisible = false,
                        isDestinationSheetSwipeEnabled = true,
                        offsetFlowFactory = testOffsetFlowFactory,
                    )
                }
            }

            onNodeWithTag(SCAFFOLD_TAG).assertIsDisplayed()
            onNodeWithTag(TOP_APP_BAR_TAG).assertIsDisplayed()
        }

    @Test
    fun `permission denied status triggers onPermissionNotGranted due to condition order`() =
        runComposeUiTest {
            var onPermissionNotGrantedCalled = false

            setContent {
                CompositionLocalProvider(LocalViewModelStoreOwner provides testViewModelStoreOwner) {
                    FindUi(
                        titleMobilityNetworkName = "",
                        statusBarText = null,
                        statusBarBackgroundColor = Color.Unspecified,
                        isProgressIndicatorVisible = false,
                        isClearFloatingActionButtonVisible = false,
                        isAddToFavoriteFloatingActionButtonVisible = false,
                        onClearButtonClick = {},
                        onAddFavoriteButtonClick = {},
                        isErrorMessageVisible = false,
                        errorMessage = null,
                        isNaughtyButtonVisible = false,
                        isTripRecapVisible = false,
                        isTripOriginRecapVisible = false,
                        onNaughtyButtonClick = {},
                        permissionStatus = PermissionStatus.Denied(shouldShowRationale = true),
                        onPermissionGranted = {},
                        onPermissionNotGranted = { onPermissionNotGrantedCalled = true },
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
                        isInfoSheetVisible = false,
                        onTabSelected = {},
                        onSearchResultClick = {},
                        onSearchFieldFocusChange = {},
                        onFavoriteClick = {},
                        onAppBarInfoButtonClick = {},
                        isEditFavoriteListFloatingActionButtonVisible = false,
                        onEditFavoriteListFloatingActionButtonClick = { },
                        onSavePendingFavoriteChangesClick = { },
                        onDiscardPendingFavoriteChangesClick = { },
                        isFavoriteListSaveFabVisible = false,
                        isFavoriteListDiscardFabVisible = false,
                        isDestinationSheetSwipeEnabled = true,
                        offsetFlowFactory = testOffsetFlowFactory,
                    )
                }
            }

            waitForIdle()
            assertTrue(onPermissionNotGrantedCalled, "Expected onPermissionNotGranted() to be called due to condition order")
        }

    // ---- FABs coverage ----

    @Test
    fun `clear and add-favorite FABs visible show both buttons`() =
        runComposeUiTest {
            setContent {
                CompositionLocalProvider(LocalViewModelStoreOwner provides testViewModelStoreOwner) {
                    FindUi(
                        titleMobilityNetworkName = "",
                        statusBarText = null,
                        statusBarBackgroundColor = Color.Unspecified,
                        isProgressIndicatorVisible = false,
                        isClearFloatingActionButtonVisible = true,
                        isAddToFavoriteFloatingActionButtonVisible = true,
                        onClearButtonClick = {},
                        onAddFavoriteButtonClick = {},
                        isErrorMessageVisible = false,
                        errorMessage = null,
                        isNaughtyButtonVisible = false,
                        isTripRecapVisible = false,
                        isTripOriginRecapVisible = false,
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
                        isInfoSheetVisible = false,
                        onTabSelected = {},
                        onSearchResultClick = {},
                        onSearchFieldFocusChange = {},
                        onFavoriteClick = {},
                        onAppBarInfoButtonClick = {},
                        isEditFavoriteListFloatingActionButtonVisible = false,
                        onEditFavoriteListFloatingActionButtonClick = { },
                        onSavePendingFavoriteChangesClick = { },
                        onDiscardPendingFavoriteChangesClick = { },
                        isFavoriteListSaveFabVisible = false,
                        isFavoriteListDiscardFabVisible = false,
                        isDestinationSheetSwipeEnabled = true,
                        offsetFlowFactory = testOffsetFlowFactory,
                    )
                }
            }

            onNodeWithTag(CLEAR_BUTTON_TEST_TAG).assertIsDisplayed()
            onNodeWithTag(ADD_FAVORITE_BUTTON_TEST_TAG).assertIsDisplayed()
        }

    @Test
    fun `only add-favorite visible shows add-favorite button and hides clear button`() =
        runComposeUiTest {
            setContent {
                CompositionLocalProvider(LocalViewModelStoreOwner provides testViewModelStoreOwner) {
                    FindUi(
                        titleMobilityNetworkName = "",
                        statusBarText = null,
                        statusBarBackgroundColor = Color.Unspecified,
                        isProgressIndicatorVisible = false,
                        isClearFloatingActionButtonVisible = false,
                        isAddToFavoriteFloatingActionButtonVisible = true,
                        onClearButtonClick = {},
                        onAddFavoriteButtonClick = {},
                        isErrorMessageVisible = false,
                        errorMessage = null,
                        isNaughtyButtonVisible = false,
                        isTripRecapVisible = false,
                        isTripOriginRecapVisible = false,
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
                        isInfoSheetVisible = false,
                        onTabSelected = {},
                        onSearchResultClick = {},
                        onSearchFieldFocusChange = {},
                        onFavoriteClick = {},
                        onAppBarInfoButtonClick = {},
                        isEditFavoriteListFloatingActionButtonVisible = false,
                        onEditFavoriteListFloatingActionButtonClick = { },
                        onSavePendingFavoriteChangesClick = { },
                        onDiscardPendingFavoriteChangesClick = { },
                        isFavoriteListSaveFabVisible = false,
                        isFavoriteListDiscardFabVisible = false,
                        isDestinationSheetSwipeEnabled = true,
                        offsetFlowFactory = testOffsetFlowFactory,
                    )
                }
            }

            onNodeWithTag(CLEAR_BUTTON_TEST_TAG).assertDoesNotExist()
            onNodeWithTag(ADD_FAVORITE_BUTTON_TEST_TAG).assertIsDisplayed()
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
                        isAddToFavoriteFloatingActionButtonVisible = false,
                        onClearButtonClick = {},
                        onAddFavoriteButtonClick = {},
                        isErrorMessageVisible = false,
                        errorMessage = null,
                        isNaughtyButtonVisible = false,
                        isTripRecapVisible = false,
                        isTripOriginRecapVisible = false,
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
                        isInfoSheetVisible = false,
                        onTabSelected = {},
                        onSearchResultClick = {},
                        onSearchFieldFocusChange = {},
                        onFavoriteClick = {},
                        onAppBarInfoButtonClick = {},
                        isEditFavoriteListFloatingActionButtonVisible = false,
                        onEditFavoriteListFloatingActionButtonClick = { },
                        onSavePendingFavoriteChangesClick = { },
                        onDiscardPendingFavoriteChangesClick = { },
                        isFavoriteListSaveFabVisible = false,
                        isFavoriteListDiscardFabVisible = false,
                        isDestinationSheetSwipeEnabled = true,
                        offsetFlowFactory = testOffsetFlowFactory,
                    )
                }
            }

            onNodeWithTag(CLEAR_BUTTON_TEST_TAG).assertDoesNotExist()
            onNodeWithTag(ADD_FAVORITE_BUTTON_TEST_TAG).assertDoesNotExist()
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
                        isAddToFavoriteFloatingActionButtonVisible = false,
                        onClearButtonClick = { clearClicked = true },
                        onAddFavoriteButtonClick = {},
                        isErrorMessageVisible = false,
                        errorMessage = null,
                        isNaughtyButtonVisible = false,
                        isTripRecapVisible = false,
                        isTripOriginRecapVisible = false,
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
                        isInfoSheetVisible = false,
                        onTabSelected = {},
                        onSearchResultClick = {},
                        onSearchFieldFocusChange = {},
                        onFavoriteClick = {},
                        onAppBarInfoButtonClick = {},
                        isEditFavoriteListFloatingActionButtonVisible = false,
                        onEditFavoriteListFloatingActionButtonClick = { },
                        onSavePendingFavoriteChangesClick = { },
                        onDiscardPendingFavoriteChangesClick = { },
                        isFavoriteListSaveFabVisible = false,
                        isFavoriteListDiscardFabVisible = false,
                        isDestinationSheetSwipeEnabled = true,
                        offsetFlowFactory = testOffsetFlowFactory,
                    )
                }
            }

            onNodeWithTag(CLEAR_BUTTON_TEST_TAG)
                .assertIsDisplayed()
                .performClick()

            assertTrue(clearClicked, "Expected onClearButtonClick() to be invoked when clear FAB is clicked")
        }

    @Test
    fun `add-favorite button click calls onAddFavoriteButtonClick`() =
        runComposeUiTest {
            var addFavClicked = false

            setContent {
                CompositionLocalProvider(LocalViewModelStoreOwner provides testViewModelStoreOwner) {
                    FindUi(
                        titleMobilityNetworkName = "",
                        statusBarText = null,
                        statusBarBackgroundColor = Color.Unspecified,
                        isProgressIndicatorVisible = false,
                        isClearFloatingActionButtonVisible = false,
                        isAddToFavoriteFloatingActionButtonVisible = true,
                        onClearButtonClick = {},
                        onAddFavoriteButtonClick = { addFavClicked = true },
                        isErrorMessageVisible = false,
                        errorMessage = null,
                        isNaughtyButtonVisible = false,
                        isTripRecapVisible = false,
                        isTripOriginRecapVisible = false,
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
                        isInfoSheetVisible = false,
                        onTabSelected = {},
                        onSearchResultClick = {},
                        onSearchFieldFocusChange = {},
                        onFavoriteClick = {},
                        onAppBarInfoButtonClick = {},
                        isEditFavoriteListFloatingActionButtonVisible = false,
                        onEditFavoriteListFloatingActionButtonClick = { },
                        onSavePendingFavoriteChangesClick = { },
                        onDiscardPendingFavoriteChangesClick = { },
                        isFavoriteListSaveFabVisible = false,
                        isFavoriteListDiscardFabVisible = false,
                        isDestinationSheetSwipeEnabled = true,
                        offsetFlowFactory = testOffsetFlowFactory,
                    )
                }
            }

            onNodeWithTag(ADD_FAVORITE_BUTTON_TEST_TAG)
                .assertIsDisplayed()
                .performClick()

            assertTrue(addFavClicked, "Expected onAddFavoriteButtonClick() to be invoked when add-favorite FAB is clicked")
        }

    @Test
    fun `trip recap visible shows card with correct tag`() =
        runComposeUiTest {
            setContent {
                CompositionLocalProvider(LocalViewModelStoreOwner provides testViewModelStoreOwner) {
                    FindUi(
                        titleMobilityNetworkName = "",
                        statusBarText = null,
                        statusBarBackgroundColor = Color.Unspecified,
                        isProgressIndicatorVisible = false,
                        isClearFloatingActionButtonVisible = false,
                        isAddToFavoriteFloatingActionButtonVisible = false,
                        onClearButtonClick = {},
                        onAddFavoriteButtonClick = {},
                        isErrorMessageVisible = false,
                        errorMessage = null,
                        isNaughtyButtonVisible = false,
                        isTripRecapVisible = true,
                        isTripOriginRecapVisible = false,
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
                        isInfoSheetVisible = false,
                        onTabSelected = {},
                        onSearchResultClick = {},
                        onSearchFieldFocusChange = {},
                        onFavoriteClick = {},
                        onAppBarInfoButtonClick = {},
                        isEditFavoriteListFloatingActionButtonVisible = false,
                        onEditFavoriteListFloatingActionButtonClick = { },
                        onSavePendingFavoriteChangesClick = { },
                        onDiscardPendingFavoriteChangesClick = { },
                        isFavoriteListSaveFabVisible = false,
                        isFavoriteListDiscardFabVisible = false,
                        isDestinationSheetSwipeEnabled = true,
                        offsetFlowFactory = testOffsetFlowFactory,
                    )
                }
            }

            waitForIdle()
            onNodeWithTag(TRIP_RECAP_VIEW_TEST_TAG).assertIsDisplayed()
        }

    @Test
    fun `trip recap not visible does not show card`() =
        runComposeUiTest {
            setContent {
                CompositionLocalProvider(LocalViewModelStoreOwner provides testViewModelStoreOwner) {
                    FindUi(
                        titleMobilityNetworkName = "",
                        statusBarText = null,
                        statusBarBackgroundColor = Color.Unspecified,
                        isProgressIndicatorVisible = false,
                        isClearFloatingActionButtonVisible = false,
                        isAddToFavoriteFloatingActionButtonVisible = false,
                        onClearButtonClick = {},
                        onAddFavoriteButtonClick = {},
                        isErrorMessageVisible = false,
                        errorMessage = null,
                        isNaughtyButtonVisible = false,
                        isTripRecapVisible = false,
                        isTripOriginRecapVisible = false,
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
                        isInfoSheetVisible = false,
                        onTabSelected = {},
                        onSearchResultClick = {},
                        onSearchFieldFocusChange = {},
                        onFavoriteClick = {},
                        onAppBarInfoButtonClick = {},
                        isEditFavoriteListFloatingActionButtonVisible = false,
                        onEditFavoriteListFloatingActionButtonClick = { },
                        onSavePendingFavoriteChangesClick = { },
                        onDiscardPendingFavoriteChangesClick = { },
                        isFavoriteListSaveFabVisible = false,
                        isFavoriteListDiscardFabVisible = false,
                        isDestinationSheetSwipeEnabled = true,
                        offsetFlowFactory = testOffsetFlowFactory,
                    )
                }
            }

            waitForIdle()
            onNodeWithTag(TRIP_RECAP_VIEW_TEST_TAG).assertDoesNotExist()
        }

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
                        isAddToFavoriteFloatingActionButtonVisible = false,
                        onClearButtonClick = {},
                        onAddFavoriteButtonClick = {},
                        isErrorMessageVisible = false,
                        errorMessage = null,
                        isNaughtyButtonVisible = false,
                        isTripRecapVisible = false,
                        isTripOriginRecapVisible = true,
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
                        isInfoSheetVisible = false,
                        onTabSelected = {},
                        onSearchResultClick = {},
                        onSearchFieldFocusChange = {},
                        onFavoriteClick = {},
                        onAppBarInfoButtonClick = {},
                        isEditFavoriteListFloatingActionButtonVisible = false,
                        onEditFavoriteListFloatingActionButtonClick = { },
                        onSavePendingFavoriteChangesClick = { },
                        onDiscardPendingFavoriteChangesClick = { },
                        isFavoriteListSaveFabVisible = false,
                        isFavoriteListDiscardFabVisible = false,
                        isDestinationSheetSwipeEnabled = true,
                        offsetFlowFactory = testOffsetFlowFactory,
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
                        isAddToFavoriteFloatingActionButtonVisible = false,
                        onClearButtonClick = {},
                        onAddFavoriteButtonClick = {},
                        isErrorMessageVisible = false,
                        errorMessage = null,
                        isNaughtyButtonVisible = false,
                        isTripRecapVisible = false,
                        isTripOriginRecapVisible = false,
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
                        isInfoSheetVisible = false,
                        onTabSelected = {},
                        onSearchResultClick = {},
                        onSearchFieldFocusChange = {},
                        onFavoriteClick = {},
                        onAppBarInfoButtonClick = {},
                        isEditFavoriteListFloatingActionButtonVisible = false,
                        onEditFavoriteListFloatingActionButtonClick = { },
                        onSavePendingFavoriteChangesClick = { },
                        onDiscardPendingFavoriteChangesClick = { },
                        isFavoriteListSaveFabVisible = false,
                        isFavoriteListDiscardFabVisible = false,
                        isDestinationSheetSwipeEnabled = true,
                        offsetFlowFactory = testOffsetFlowFactory,
                    )
                }
            }

            waitForIdle()
            onNodeWithTag(TRIP_ORIGIN_RECAP_TAG).assertDoesNotExist()
        }
}
