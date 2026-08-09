/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 18, 2025 by nackko. (updated)
 */

package city.ludos.findmybikes.feature.find.ui.component

import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.runComposeUiTest
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.ViewModelStoreOwner
import androidx.lifecycle.viewmodel.compose.LocalViewModelStoreOwner
import city.ludos.findmybikes.core.appstate.domain.usecase.GetTabSelectionFlowUseCase
import city.ludos.findmybikes.core.appstate.domain.usecase.IsNetworkRequestInFlightUseCase
import city.ludos.findmybikes.core.appstate.domain.usecase.SetOriginStationFilterActiveUseCase
import city.ludos.findmybikes.core.domain.appstate.entity.TabSelection
import city.ludos.findmybikes.core.domain.appstate.entity.TabSelection.DESTINATION
import city.ludos.findmybikes.core.domain.appstate.entity.TabSelection.ORIGIN
import city.ludos.findmybikes.core.domain.appstate.repository.AppStateRepositoryInterface
import city.ludos.findmybikes.core.domain.favorite.repository.FavoriteRepositoryInterface
import city.ludos.findmybikes.core.domain.list.usecase.GetRowStylingUseCase
import city.ludos.findmybikes.core.domain.list.usecase.RowStylingStrategy
import city.ludos.findmybikes.core.domain.location.repository.LocationRepositoryInterface
import city.ludos.findmybikes.core.favorite.data.datasource.FavoriteDataSource
import city.ludos.findmybikes.core.favorite.data.repository.FavoriteRepository
import city.ludos.findmybikes.core.favorite.domain.usecase.GetFavoriteByIdFlowUseCase
import city.ludos.findmybikes.core.favorite.domain.usecase.IsFavoriteDestinationFlowUseCase
import city.ludos.findmybikes.core.list.data.DefaultRowStylingStrategy
import city.ludos.findmybikes.core.location.domain.usecase.Get20BestTripListUseCaseFlow
import city.ludos.findmybikes.core.location.domain.usecase.GetTripDestinationFlowUseCase
import city.ludos.findmybikes.core.location.domain.usecase.GetTripDestinationStationFlowUseCase
import city.ludos.findmybikes.core.location.domain.usecase.GetTripFlowUseCase
import city.ludos.findmybikes.core.location.domain.usecase.GetTripOriginStationFlowUseCase
import city.ludos.findmybikes.core.location.domain.usecase.SetTripDestinationStationUseCase
import city.ludos.findmybikes.core.location.domain.usecase.SetTripOriginStationUseCase
import city.ludos.findmybikes.core.mobility.domain.repository.MobilityRepositoryInterface
import city.ludos.findmybikes.core.mobility.domain.usecase.GetCurrentMobilityNetworkDetailsFlowUseCase
import city.ludos.findmybikes.core.mobility.domain.usecase.GetCurrentMobilityNetworkIdUseCase
import city.ludos.findmybikes.core.mobility.domain.usecase.GetCurrentMobilityNetworkStationListFlowUseCase
import city.ludos.findmybikes.core.mobility.domain.usecase.GetStationStatusByIdFlowUseCase
import city.ludos.findmybikes.core.mobility.domain.usecase.GetUserOriginFlowUseCase
import city.ludos.findmybikes.core.mobility.domain.usecase.RefreshMobilityNetworkStatusUseCase
import city.ludos.findmybikes.fake.core.appstate.data.repository.FakeEmptyAppStateRepository
import city.ludos.findmybikes.fake.core.favorite.data.datasource.FakeFavoriteDataSource
import city.ludos.findmybikes.fake.core.location.data.repository.FakeSuccessLocationRepository
import city.ludos.findmybikes.fake.core.mobility.data.repository.FakeSuccessMobilityRepository
import city.ludos.findmybikes.fake.core.mobility.domain.entity.dummyMobilityNetworkSingleStation
import city.ludos.findmybikes.feature.originlist.view.OriginListViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.test.TestScope
import org.koin.core.KoinApplication
import org.koin.core.context.startKoin
import org.koin.core.context.stopKoin
import org.koin.dsl.koinApplication
import org.koin.dsl.module
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.time.ExperimentalTime

@OptIn(ExperimentalTestApi::class, ExperimentalTime::class)
class FindHorizontalPagerTest {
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
                    single<RowStylingStrategy> { DefaultRowStylingStrategy() }

                    // Mobility / location use cases
                    single { GetCurrentMobilityNetworkIdUseCase(repository = get()) }
                    single { GetCurrentMobilityNetworkDetailsFlowUseCase(repository = get()) }
                    single { GetCurrentMobilityNetworkStationListFlowUseCase(repository = get()) }
                    single { GetUserOriginFlowUseCase(repository = get()) }
                    single { GetRowStylingUseCase(stylingStrategy = get()) }
                    single {
                        RefreshMobilityNetworkStatusUseCase(
                            mobilityRepository = get(),
                            appStateRepository = get(),
                            scope = get(),
                        )
                    }
                    single { GetTripOriginStationFlowUseCase(repository = get()) }
                    single { SetTripOriginStationUseCase(repository = get()) }
                    single { GetTripDestinationFlowUseCase(repository = get()) }
                    single { SetTripDestinationStationUseCase(repository = get()) }
                    single { GetTripDestinationStationFlowUseCase(repository = get()) }
                    single { GetTabSelectionFlowUseCase(repository = get()) }
                    single {
                        Get20BestTripListUseCaseFlow(
                            getUserOriginFlowUseCase = get(),
                            getCurrentMobilityNetworkStationListFlowUseCase = get(),
                            getTripDestinationUseCase = get(),
                            scope = get(),
                        )
                    }
                    single { GetStationStatusByIdFlowUseCase(repository = get()) }

                    // Favorites
                    single<FavoriteDataSource> { FakeFavoriteDataSource() }
                    single<FavoriteRepositoryInterface> { FavoriteRepository(favoriteDataSource = get()) }
                    single { IsFavoriteDestinationFlowUseCase(repository = get()) } // kept for other UI bits if needed
                    single { GetFavoriteByIdFlowUseCase(repository = get()) }

                    // Trip aggregation (used elsewhere in pager content)
                    single {
                        GetTripFlowUseCase(
                            getUserOriginFlowUseCase = get(),
                            getTripOriginStationFlowUseCase = get(),
                            getTripDestinationStationFlowUseCase = get(),
                            getTripDestinationFlowUseCase = get(),
                        )
                    }
                    single { IsNetworkRequestInFlightUseCase(appStateRepository = get()) }
                    single { SetOriginStationFilterActiveUseCase(repository = get()) }

                    // Origin tab VM — updated constructor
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
    fun `renders root and pager for DESTINATION tab`() =
        runComposeUiTest {
            var selected: TabSelection? = null

            setContent {
                CompositionLocalProvider(
                    LocalViewModelStoreOwner provides testViewModelStoreOwner,
                ) {
                    val pagerState =
                        rememberPagerState(
                            initialPage = DESTINATION.ordinal,
                            pageCount = { FindTabResources.entries.size },
                        )
                    FindHorizontalPager(
                        onPageSelected = { selected = it },
                        currentTabSelection = DESTINATION,
                        pagerState = pagerState,
                        onListNameHeaderClick = { },
                    )
                }
            }

            assertEquals(DESTINATION, selected)
            onNodeWithTag(ROOT_COLUMN_TAG, useUnmergedTree = true).assertIsDisplayed()
            onNodeWithTag(HORIZONTAL_PAGER_TAG, useUnmergedTree = true).assertIsDisplayed()
            onNodeWithTag(ORIGIN_TAB_TAG, useUnmergedTree = true).assertDoesNotExist()
        }

    @Test
    fun `shows origin tab content when currentTabSelection is ORIGIN`() =
        runComposeUiTest {
            var selected: TabSelection? = null

            setContent {
                CompositionLocalProvider(
                    LocalViewModelStoreOwner provides testViewModelStoreOwner,
                ) {
                    val pagerState =
                        rememberPagerState(
                            initialPage = ORIGIN.ordinal,
                            pageCount = { FindTabResources.entries.size },
                        )
                    FindHorizontalPager(
                        onPageSelected = { selected = it },
                        currentTabSelection = ORIGIN,
                        pagerState = pagerState,
                        onListNameHeaderClick = { },
                    )
                }
            }

            assertEquals(ORIGIN, selected)
            onNodeWithTag(ROOT_COLUMN_TAG, useUnmergedTree = true).assertIsDisplayed()
            onNodeWithTag(HORIZONTAL_PAGER_TAG, useUnmergedTree = true).assertIsDisplayed()
            onNodeWithTag(ORIGIN_TAB_TAG, useUnmergedTree = true).assertIsDisplayed()
        }

    @Test
    fun `updates selected page when currentTabSelection changes`() =
        runComposeUiTest {
            var lastSelected: TabSelection? = null
            lateinit var current: MutableState<TabSelection>
            lateinit var pagerState: PagerState

            setContent {
                CompositionLocalProvider(LocalViewModelStoreOwner provides testViewModelStoreOwner) {
                    current = remember { mutableStateOf(ORIGIN) }
                    pagerState =
                        rememberPagerState(
                            initialPage = ORIGIN.ordinal,
                            pageCount = { FindTabResources.entries.size },
                        )
                    FindHorizontalPager(
                        onPageSelected = { lastSelected = it },
                        currentTabSelection = current.value,
                        pagerState = pagerState,
                        onListNameHeaderClick = { },
                    )
                }
            }

            runOnIdle { current.value = DESTINATION }

            waitUntil(null, 5_000) { lastSelected == DESTINATION && !pagerState.isScrollInProgress }

            assertEquals(DESTINATION, lastSelected)
            onNodeWithTag(HORIZONTAL_PAGER_TAG, useUnmergedTree = true).assertIsDisplayed()
        }
}
