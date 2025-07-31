/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 17, 2025 by nackko.
 */

package city.ludos.findmybikes.feature.find.ui

import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.rememberBottomSheetScaffoldState
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.runComposeUiTest
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.ViewModelStoreOwner
import androidx.lifecycle.viewmodel.compose.LocalViewModelStoreOwner
import city.ludos.findmybikes.core.appstate.domain.usecase.GetTabSelectionFlowUseCase
import city.ludos.findmybikes.core.domain.appstate.repository.AppStateRepositoryInterface
import city.ludos.findmybikes.core.domain.location.repository.LocationRepositoryInterface
import city.ludos.findmybikes.core.location.domain.usecase.GetSearchResultFlowUseCase
import city.ludos.findmybikes.core.location.domain.usecase.GetTripDestinationFlowUseCase
import city.ludos.findmybikes.core.location.domain.usecase.GetTripDestinationStationFlowUseCase
import city.ludos.findmybikes.core.location.domain.usecase.GetTripFlowUseCase
import city.ludos.findmybikes.core.location.domain.usecase.GetTripOriginStationFlowUseCase
import city.ludos.findmybikes.core.location.domain.usecase.SetTripDestinationUseCase
import city.ludos.findmybikes.core.location.domain.usecase.SetTripOriginStationUseCase
import city.ludos.findmybikes.core.location.domain.usecase.SubmitSearchQueryUseCase
import city.ludos.findmybikes.core.location.domain.usecase.ThrottledSearchUseCase
import city.ludos.findmybikes.core.location.domain.usecase.ThrottledSearchUseCaseInterface
import city.ludos.findmybikes.core.mobility.domain.repository.MobilityRepositoryInterface
import city.ludos.findmybikes.core.mobility.domain.usecase.GetCurrentMobilityNetworkIdFlowUseCase
import city.ludos.findmybikes.core.mobility.domain.usecase.GetMobilityNetworkStatusFlowUseCase
import city.ludos.findmybikes.core.mobility.domain.usecase.GetUserOriginFlowUseCase
import city.ludos.findmybikes.core.mobility.domain.usecase.RefreshMobilityNetworkStatusUseCase
import city.ludos.findmybikes.fake.core.appstate.data.repository.FakeEmptyAppStateRepository
import city.ludos.findmybikes.fake.core.location.data.repository.FakeSuccessLocationRepository
import city.ludos.findmybikes.fake.core.mobility.data.repository.FakeSuccessMobilityRepository
import city.ludos.findmybikes.fake.core.mobility.domain.entity.dummyMobilityNetworkSingleStation
import city.ludos.findmybikes.feature.find.view.FindUiEvent
import city.ludos.findmybikes.feature.map.data.DefaultMarkerStylingStrategy
import city.ludos.findmybikes.feature.map.domain.usecase.GetMarkerStylingUseCase
import city.ludos.findmybikes.feature.map.domain.usecase.MarkerStylingStrategy
import city.ludos.findmybikes.feature.originlist.data.DefaultRowStylingStrategy
import city.ludos.findmybikes.feature.originlist.domain.usecase.GetRowStylingUseCase
import city.ludos.findmybikes.feature.originlist.domain.usecase.RowStylingStrategy
import city.ludos.findmybikes.feature.originlist.ui.ERROR_TAG
import city.ludos.findmybikes.feature.originlist.ui.PROGRESS_TAG
import city.ludos.findmybikes.feature.originlist.ui.STATION_LIST_TAG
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

@OptIn(ExperimentalTestApi::class, ExperimentalPermissionsApi::class, ExperimentalMaterial3Api::class)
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

                    single<MobilityRepositoryInterface> { FakeSuccessMobilityRepository(status = dummyMobilityNetworkSingleStation()) }
                    single<LocationRepositoryInterface> { FakeSuccessLocationRepository() }
                    single<AppStateRepositoryInterface> { FakeEmptyAppStateRepository() }
                    single<RowStylingStrategy> { DefaultRowStylingStrategy() }
                    single<MarkerStylingStrategy> { DefaultMarkerStylingStrategy() }
                    single { GetMobilityNetworkStatusFlowUseCase(repository = get()) }
                    single { GetUserOriginFlowUseCase(repository = get()) }
                    single { GetRowStylingUseCase(stylingStrategy = get()) }
                    single { GetMarkerStylingUseCase(stylingStrategy = get()) }
                    single { RefreshMobilityNetworkStatusUseCase(repository = get()) }
                    single { GetTripOriginStationFlowUseCase(repository = get()) }
                    single { GetCurrentMobilityNetworkIdFlowUseCase(repository = get()) }
                    single { GetSearchResultFlowUseCase(repository = get()) }
                    single { SubmitSearchQueryUseCase(repository = get()) }
                    single { SetTripOriginStationUseCase(repository = get()) }
                    single<TripOriginRecapStylingStrategy> { DefaultTripOriginRecapStylingStrategy() }
                    single { GetTripOriginRecapStylingUseCase(stylingStrategy = get()) }
                    single<ThrottledSearchUseCaseInterface> { ThrottledSearchUseCase() }
                    single { GetTabSelectionFlowUseCase(repository = get()) }
                    single { GetTripDestinationFlowUseCase(repository = get()) }
                    single { SetTripDestinationUseCase(repository = get()) }
                    single { GetTripDestinationStationFlowUseCase(repository = get()) }
                    single {
                        GetTripFlowUseCase(
                            getUserOriginFlowUseCase = get(),
                            getTripOriginStationFlowUseCase = get(),
                            getTripDestinationStationFlowUseCase = get(),
                            getTripDestinationFlowUseCase = get(),
                            scope = get(),
                        )
                    }
                    single {
                        OriginListViewModel(
                            getMobilityNetworkStatusFlowUseCase = get(),
                            getUserOriginFlowUseCase = get(),
                            getRowStylingUseCase = get(),
                            refreshMobilityNetworkStatusUseCase = get(),
                            getTripOriginStationFlowUseCase = get(),
                            setTripOriginStationUseCase = get(),
                            getCurrentMobilityNetworkIdFlowUseCase = get(),
                        )
                    }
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

    @Test
    fun `naughty button state shows button with correct tag`() =
        runComposeUiTest {
            setContent {
                CompositionLocalProvider(
                    LocalViewModelStoreOwner provides testViewModelStoreOwner,
                ) {
                    FindUi(
                        isProgressIndicatorVisible = false,
                        isErrorMessageVisible = false,
                        isNaughtyButtonVisible = true,
                        errorMessage = null,
                        permissionStatus = PermissionStatus.Granted,
                        onPermissionGranted = {},
                        onPermissionNotGranted = {},
                        onPermissionDenied = {},
                        onNaughtyButtonClick = {},
                        uiEventFlow = emptyFlow(),
                        launchLocationPermissionRequest = {},
                        openAppSettings = {},
                        onPageSelected = {},
                        onSearchResultClick = {},
                        bottomSheetState = rememberBottomSheetScaffoldState(),
                        hideBottomSheet = {},
                        expandBottomSheet = {},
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
                CompositionLocalProvider(
                    LocalViewModelStoreOwner provides testViewModelStoreOwner,
                ) {
                    FindUi(
                        isProgressIndicatorVisible = false,
                        isErrorMessageVisible = false,
                        isNaughtyButtonVisible = false,
                        errorMessage = null,
                        permissionStatus = PermissionStatus.Granted,
                        onPermissionGranted = {},
                        onPermissionNotGranted = {},
                        onPermissionDenied = {},
                        onNaughtyButtonClick = {},
                        uiEventFlow = flowOf(FindUiEvent.LaunchLocationPermissionRequest),
                        launchLocationPermissionRequest = { launchLocationPermissionRequestCalled = true },
                        openAppSettings = {},
                        onPageSelected = {},
                        onSearchResultClick = {},
                        bottomSheetState = rememberBottomSheetScaffoldState(),
                        hideBottomSheet = {},
                        expandBottomSheet = {},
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
                CompositionLocalProvider(
                    LocalViewModelStoreOwner provides testViewModelStoreOwner,
                ) {
                    FindUi(
                        isProgressIndicatorVisible = false,
                        isErrorMessageVisible = false,
                        isNaughtyButtonVisible = false,
                        errorMessage = null,
                        permissionStatus = PermissionStatus.Granted,
                        onPermissionGranted = {},
                        onPermissionNotGranted = {},
                        onPermissionDenied = {},
                        onNaughtyButtonClick = {},
                        uiEventFlow = flowOf(FindUiEvent.OpenAppSettings),
                        launchLocationPermissionRequest = {},
                        openAppSettings = { openAppSettingsCalled = true },
                        onPageSelected = {},
                        onSearchResultClick = {},
                        bottomSheetState = rememberBottomSheetScaffoldState(),
                        hideBottomSheet = {},
                        expandBottomSheet = {},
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
                CompositionLocalProvider(
                    LocalViewModelStoreOwner provides testViewModelStoreOwner,
                ) {
                    FindUi(
                        isProgressIndicatorVisible = false,
                        isErrorMessageVisible = false,
                        isNaughtyButtonVisible = false,
                        errorMessage = null,
                        permissionStatus = PermissionStatus.Granted,
                        onPermissionGranted = {},
                        onPermissionNotGranted = {},
                        onPermissionDenied = {},
                        onNaughtyButtonClick = {},
                        uiEventFlow = flowOf(FindUiEvent.HideBottomSheet),
                        launchLocationPermissionRequest = {},
                        openAppSettings = {},
                        onPageSelected = {},
                        onSearchResultClick = {},
                        bottomSheetState = rememberBottomSheetScaffoldState(),
                        hideBottomSheet = { hideBottomSheetCalled = true },
                        expandBottomSheet = {},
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
                CompositionLocalProvider(
                    LocalViewModelStoreOwner provides testViewModelStoreOwner,
                ) {
                    FindUi(
                        isProgressIndicatorVisible = false,
                        isErrorMessageVisible = false,
                        isNaughtyButtonVisible = false,
                        errorMessage = null,
                        permissionStatus = PermissionStatus.Granted,
                        onPermissionGranted = {},
                        onPermissionNotGranted = {},
                        onPermissionDenied = {},
                        onNaughtyButtonClick = {},
                        uiEventFlow = flowOf(FindUiEvent.ExpandBottomSheet),
                        launchLocationPermissionRequest = {},
                        openAppSettings = {},
                        onPageSelected = {},
                        onSearchResultClick = {},
                        bottomSheetState = rememberBottomSheetScaffoldState(),
                        hideBottomSheet = {},
                        expandBottomSheet = { expandBottomSheetCalled = true },
                    )
                }
            }

            waitForIdle()
            assertTrue(expandBottomSheetCalled, "Expected expandBottomSheetCalled() to be called")
        }

    @Test
    fun `when permission not granted triggers onPermissionNotGranted`() =
        runComposeUiTest {
            var onPermissionNotGrantedCalled = false

            setContent {
                CompositionLocalProvider(
                    LocalViewModelStoreOwner provides testViewModelStoreOwner,
                ) {
                    FindUi(
                        isProgressIndicatorVisible = false,
                        isErrorMessageVisible = false,
                        isNaughtyButtonVisible = false,
                        errorMessage = null,
                        permissionStatus = PermissionStatus.Denied(shouldShowRationale = false),
                        onPermissionGranted = {},
                        onPermissionNotGranted = { onPermissionNotGrantedCalled = true },
                        onPermissionDenied = {},
                        onNaughtyButtonClick = {},
                        uiEventFlow = emptyFlow(),
                        launchLocationPermissionRequest = {},
                        openAppSettings = {},
                        onPageSelected = {},
                        onSearchResultClick = {},
                        bottomSheetState = rememberBottomSheetScaffoldState(),
                        hideBottomSheet = {},
                        expandBottomSheet = {},
                    )
                }
            }

            waitForIdle()
            assertTrue(onPermissionNotGrantedCalled, "Expected onPermissionNotGranted() to be called")
        }

    @Test // this test now verifies Granted path
    fun `when permission granted triggers onPermissionGranted`() =
        runComposeUiTest {
            var onPermissionGrantedCalled = false

            setContent {
                CompositionLocalProvider(
                    LocalViewModelStoreOwner provides testViewModelStoreOwner,
                ) {
                    FindUi(
                        isProgressIndicatorVisible = false,
                        isErrorMessageVisible = false,
                        isNaughtyButtonVisible = false,
                        errorMessage = null,
                        permissionStatus = PermissionStatus.Granted,
                        onPermissionGranted = { onPermissionGrantedCalled = true },
                        onPermissionNotGranted = {},
                        onPermissionDenied = {},
                        onNaughtyButtonClick = {},
                        uiEventFlow = emptyFlow(),
                        launchLocationPermissionRequest = {},
                        openAppSettings = {},
                        onPageSelected = {},
                        onSearchResultClick = {},
                        bottomSheetState = rememberBottomSheetScaffoldState(),
                        hideBottomSheet = {},
                        expandBottomSheet = {},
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
                CompositionLocalProvider(
                    LocalViewModelStoreOwner provides testViewModelStoreOwner,
                ) {
                    FindUi(
                        isProgressIndicatorVisible = false,
                        isErrorMessageVisible = false,
                        isNaughtyButtonVisible = true,
                        errorMessage = null,
                        permissionStatus = PermissionStatus.Granted,
                        onPermissionGranted = {},
                        onPermissionNotGranted = {},
                        onPermissionDenied = {},
                        onNaughtyButtonClick = { naughtyButtonClickCalled = true },
                        uiEventFlow = emptyFlow(),
                        launchLocationPermissionRequest = {},
                        openAppSettings = {},
                        onPageSelected = {},
                        onSearchResultClick = {},
                        bottomSheetState = rememberBottomSheetScaffoldState(),
                        hideBottomSheet = {},
                        expandBottomSheet = {},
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
                CompositionLocalProvider(
                    LocalViewModelStoreOwner provides testViewModelStoreOwner,
                ) {
                    FindUi(
                        isProgressIndicatorVisible = false,
                        isErrorMessageVisible = true,
                        isNaughtyButtonVisible = false,
                        errorMessage = "Oops, something went wrong",
                        permissionStatus = PermissionStatus.Granted,
                        onPermissionGranted = {},
                        onPermissionNotGranted = {},
                        onPermissionDenied = {},
                        onNaughtyButtonClick = {},
                        uiEventFlow = emptyFlow(),
                        launchLocationPermissionRequest = {},
                        openAppSettings = {},
                        onPageSelected = {},
                        onSearchResultClick = {},
                        bottomSheetState = rememberBottomSheetScaffoldState(),
                        hideBottomSheet = {},
                        expandBottomSheet = {},
                    )
                }
            }

            onNodeWithTag(SCAFFOLD_TAG).assertIsDisplayed()
            onNodeWithTag(TOP_APP_BAR_TAG).assertIsDisplayed()
            onNodeWithTag(ERROR_TAG).assertIsDisplayed()
            onNodeWithTag(PROGRESS_TAG).assertDoesNotExist()
            onNodeWithTag(STATION_LIST_TAG).assertDoesNotExist()
        }

    @Test
    fun `loading state shows only progress indicator`() =
        runComposeUiTest {
            setContent {
                CompositionLocalProvider(
                    LocalViewModelStoreOwner provides testViewModelStoreOwner,
                ) {
                    FindUi(
                        isProgressIndicatorVisible = true,
                        isErrorMessageVisible = false,
                        isNaughtyButtonVisible = false,
                        errorMessage = null,
                        permissionStatus = PermissionStatus.Granted,
                        onPermissionGranted = {},
                        onPermissionNotGranted = {},
                        onPermissionDenied = {},
                        onNaughtyButtonClick = {},
                        uiEventFlow = emptyFlow(),
                        launchLocationPermissionRequest = {},
                        openAppSettings = {},
                        onPageSelected = {},
                        onSearchResultClick = {},
                        bottomSheetState = rememberBottomSheetScaffoldState(),
                        hideBottomSheet = {},
                        expandBottomSheet = {},
                    )
                }
            }

            onNodeWithTag(SCAFFOLD_TAG).assertIsDisplayed()
            onNodeWithTag(TOP_APP_BAR_TAG).assertIsDisplayed()
            onNodeWithTag(PROGRESS_TAG).assertIsDisplayed()
            onNodeWithTag(ERROR_TAG).assertDoesNotExist()
            onNodeWithTag(STATION_LIST_TAG).assertDoesNotExist()
        }

    @Test
    fun `scaffold and top app bar are always displayed`() =
        runComposeUiTest {
            setContent {
                CompositionLocalProvider(
                    LocalViewModelStoreOwner provides testViewModelStoreOwner,
                ) {
                    FindUi(
                        isProgressIndicatorVisible = false,
                        isErrorMessageVisible = false,
                        isNaughtyButtonVisible = false,
                        errorMessage = null,
                        permissionStatus = PermissionStatus.Granted,
                        onPermissionGranted = {},
                        onPermissionNotGranted = {},
                        onPermissionDenied = {},
                        onNaughtyButtonClick = {},
                        uiEventFlow = emptyFlow(),
                        launchLocationPermissionRequest = {},
                        openAppSettings = {},
                        onPageSelected = {},
                        onSearchResultClick = {},
                        bottomSheetState = rememberBottomSheetScaffoldState(),
                        hideBottomSheet = {},
                        expandBottomSheet = {},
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
                CompositionLocalProvider(
                    LocalViewModelStoreOwner provides testViewModelStoreOwner,
                ) {
                    FindUi(
                        isProgressIndicatorVisible = false,
                        isErrorMessageVisible = false,
                        isNaughtyButtonVisible = false,
                        errorMessage = null,
                        permissionStatus = PermissionStatus.Denied(shouldShowRationale = true),
                        onPermissionGranted = {},
                        onPermissionNotGranted = { onPermissionNotGrantedCalled = true },
                        onPermissionDenied = {},
                        onNaughtyButtonClick = {},
                        uiEventFlow = emptyFlow(),
                        launchLocationPermissionRequest = {},
                        openAppSettings = {},
                        onPageSelected = {},
                        onSearchResultClick = {},
                        bottomSheetState = rememberBottomSheetScaffoldState(),
                        hideBottomSheet = {},
                        expandBottomSheet = {},
                    )
                }
            }

            waitForIdle()
            assertTrue(onPermissionNotGrantedCalled, "Expected onPermissionNotGranted() to be called due to condition order")
        }
}
