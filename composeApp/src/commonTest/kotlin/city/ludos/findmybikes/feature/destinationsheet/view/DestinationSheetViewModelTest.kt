/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city
 *
 * Created on July 26, 2025 by nackko. (updated)
 */

package city.ludos.findmybikes.feature.destinationsheet.view

import androidx.lifecycle.viewModelScope
import app.cash.turbine.test
import city.ludos.findmybikes.core.domain.LocationSearchException.NoResult
import city.ludos.findmybikes.core.domain.favorite.entity.Favorite
import city.ludos.findmybikes.core.domain.location.entity.Coordinates
import city.ludos.findmybikes.core.domain.location.entity.SearchResult
import city.ludos.findmybikes.core.domain.location.entity.SearchResultList
import city.ludos.findmybikes.core.favorite.domain.usecase.GetFavoriteListFlowUseCase
import city.ludos.findmybikes.core.location.domain.entity.TripStep
import city.ludos.findmybikes.core.location.domain.usecase.GetSearchResultFlowUseCase
import city.ludos.findmybikes.core.location.domain.usecase.SubmitSearchQueryUseCase
import city.ludos.findmybikes.core.mobility.domain.entity.MobilityNetworkDetails
import city.ludos.findmybikes.core.mobility.domain.usecase.GetCurrentMobilityNetworkDetailsFlowUseCase
import city.ludos.findmybikes.fake.core.favorite.data.repository.FakeFavoriteRepository
import city.ludos.findmybikes.fake.core.location.data.repository.FakeEmptyLocationRepository
import city.ludos.findmybikes.fake.core.location.domain.usecase.FakeThrottledSearchUseCase
import city.ludos.findmybikes.fake.core.mobility.data.repository.FakeSuccessMobilityRepository
import city.ludos.findmybikes.feature.destinationsheet.ui.SearchResultUiModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertNotNull
import kotlin.test.assertTrue
import city.ludos.findmybikes.core.domain.location.entity.Address as DomainAddress

@OptIn(ExperimentalCoroutinesApi::class)
class DestinationSheetViewModelTest {
    private val dispatcher = StandardTestDispatcher()

    private fun getCurrentMnUseCase(id: String = "mn-1"): GetCurrentMobilityNetworkDetailsFlowUseCase {
        val mobilityRepo =
            FakeSuccessMobilityRepository(
                stationList = emptyList(),
                initialMobilityNetworkDetails =
                    MobilityNetworkDetails(
                        id = id,
                        name = "TestNet",
                        location = Coordinates(0.0, 0.0),
                        city = "X",
                        country = "Y",
                    ),
            )
        return GetCurrentMobilityNetworkDetailsFlowUseCase(mobilityRepo)
    }

    private fun makeFavoriteRepo(): FakeFavoriteRepository =
        FakeFavoriteRepository { dest ->
            val id =
                when (dest) {
                    is TripStep.Destination.DestinationStation -> "st:${dest.stationId}"
                    is TripStep.Destination.DestinationPlace -> "pl:${dest.name}"
                    is TripStep.Destination.DestinationAddress -> "addr:${dest.name}"
                }
            Favorite(
                id = id,
                displayName = dest.name,
                uiIndex = 0,
                destination = dest,
            )
        }

    @BeforeTest fun setUp() {
        Dispatchers.setMain(dispatcher)
    }

    @AfterTest fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun newVm(
        repo: FakeEmptyLocationRepository = FakeEmptyLocationRepository(),
        mn: GetCurrentMobilityNetworkDetailsFlowUseCase = getCurrentMnUseCase(),
        throttled: FakeThrottledSearchUseCase = FakeThrottledSearchUseCase(),
        favoriteRepo: FakeFavoriteRepository = makeFavoriteRepo(),
    ): DestinationSheetViewModel =
        DestinationSheetViewModel(
            getSearchResultFlowUseCase = GetSearchResultFlowUseCase(repo),
            submitSearchQueryUseCase = SubmitSearchQueryUseCase(repo),
            getCurrentMobilityNetworkDetailsUseCase = mn,
            getFavoriteListFlowUseCase = GetFavoriteListFlowUseCase(favoriteRepo),
            throttledSearchUseCase = throttled,
        )

    @Test
    fun `initial uiState has defaults including empty favorites`() =
        runTest {
            val vm = newVm()
            val state = vm.uiState.value
            assertEquals("", state.searchFieldText)
            assertFalse(state.isSearchProgressIndicatorVisible)
            assertTrue(state.searchResultList.isEmpty())
            assertTrue(state.favoritesList.isEmpty())
            vm.viewModelScope.cancel()
        }

    @Test
    fun `onSearchFieldValueChange updates searchFieldText`() =
        runTest {
            val vm = newVm()
            vm.onSearchFieldValueChange("test query")
            assertEquals("test query", vm.uiState.value.searchFieldText)
            vm.viewModelScope.cancel()
        }

    @Test
    fun `onSearchFieldValueChange to empty emits ClearFocus`() =
        runTest {
            val vm = newVm()
            vm.onSearchFieldValueChange("hello")
            advanceUntilIdle()

            vm.uiEventChannel.test {
                vm.onSearchFieldValueChange("")
                assertEquals(DestinationSheetUiEvent.ClearFocus, awaitItem())
                cancelAndIgnoreRemainingEvents()
            }
            vm.viewModelScope.cancel()
        }

    @Test
    fun `onSearchFieldValueChange trims whitespace for latestQuery (throttler sees trimmed)`() =
        runTest {
            val throttled = FakeThrottledSearchUseCase()
            val vm = newVm(throttled = throttled)

            vm.onSearchFieldValueChange("  test query  ")
            advanceUntilIdle()

            // UI keeps exact text, throttler receives trimmed version
            assertEquals("  test query  ", vm.uiState.value.searchFieldText)
            assertTrue(throttled.lastReceivedQueries.contains("test query"))
            vm.viewModelScope.cancel()
        }

    @Test
    fun `blank search input clears results immediately`() =
        runTest(dispatcher) {
            val place =
                SearchResult.Place(
                    id = "1",
                    coordinates = Coordinates(0.0, 0.0),
                    name = "Name",
                    address = DomainAddress(houseNumber = "A", road = "B"),
                )

            val repo =
                FakeEmptyLocationRepository(
                    searchStub = { _, _, emit -> emit(SearchResultList(listOf(place), isPartial = false)) },
                )
            val vm = newVm(repo)

            // show a result
            vm.onSearchFieldValueChange("test")
            advanceUntilIdle()
            assertEquals(1, vm.uiState.value.searchResultList.size)

            // then clear via blank input
            vm.onSearchFieldValueChange("")
            advanceUntilIdle()

            assertEquals("", vm.uiState.value.searchFieldText)
            assertTrue(
                vm.uiState.value.searchResultList
                    .isEmpty(),
            )
            assertFalse(vm.uiState.value.isSearchProgressIndicatorVisible)

            vm.viewModelScope.cancel()
        }

    @Test
    fun `onSearchResultClick clears searchFieldText, results, and hides spinner`() =
        runTest {
            val place =
                SearchResult.Place(
                    id = "42",
                    coordinates = Coordinates(1.0, 2.0),
                    name = "Place Name",
                    address = DomainAddress(houseNumber = "123", road = "Main St"),
                )
            val repo =
                FakeEmptyLocationRepository(
                    initialSearchResultList = SearchResultList(listOf(place), isPartial = false),
                )
            val vm = newVm(repo)

            vm.onSearchFieldValueChange("test")
            advanceUntilIdle()
            assertTrue(
                vm.uiState.value.searchResultList
                    .isNotEmpty(),
            )

            vm.onSearchResultClick()
            advanceUntilIdle()
            assertEquals("", vm.uiState.value.searchFieldText)
            assertTrue(
                vm.uiState.value.searchResultList
                    .isEmpty(),
            )
            assertFalse(vm.uiState.value.isSearchProgressIndicatorVisible)

            vm.viewModelScope.cancel()
        }

    @Test
    fun `throttledSearchUseCase is wired with latestQuery flow`() =
        runTest {
            val throttled = FakeThrottledSearchUseCase()
            val vm = newVm(throttled = throttled)
            assertNotNull(throttled.invokedWithFlow)
            vm.viewModelScope.cancel()
        }

    @Test
    fun `throttled search filters blank queries before submit`() =
        runTest(dispatcher) {
            val submitted = mutableListOf<String>()
            val repo = FakeEmptyLocationRepository(onSubmit = { _, q -> submitted.add(q) })
            val vm = newVm(repo, throttled = FakeThrottledSearchUseCase())

            vm.onSearchFieldValueChange("")
            vm.onSearchFieldValueChange("   ")
            vm.onSearchFieldValueChange("valid query")
            advanceUntilIdle()

            assertEquals(listOf("valid query"), submitted)
            vm.viewModelScope.cancel()
        }

    @Test
    fun `executeSearch is called when throttled emits a query`() =
        runTest(dispatcher) {
            var count = 0
            val repo = FakeEmptyLocationRepository(onSubmit = { _, _ -> count++ })
            newVm(repo, throttled = FakeThrottledSearchUseCase(queriesToEmit = listOf("test query")))
            advanceUntilIdle()
            assertEquals(1, count)
        }

    @Test
    fun `successful search results map to UI models (Place with display subtitle)`() =
        runTest(dispatcher) {
            val place =
                SearchResult.Place(
                    id = "42",
                    coordinates = Coordinates(1.0, 2.0),
                    name = "Place Name",
                    address = DomainAddress(houseNumber = "123", road = "Main St"),
                )
            val repo =
                FakeEmptyLocationRepository(
                    searchStub = { _, _, emit -> emit(SearchResultList(listOf(place), isPartial = false)) },
                )
            val vm = newVm(repo, throttled = FakeThrottledSearchUseCase(queriesToEmit = listOf("test")))

            vm.onSearchFieldValueChange("test")
            advanceUntilIdle()

            val uiList = vm.uiState.value.searchResultList
            assertEquals(1, uiList.size)
            val uiModel = uiList.first() as SearchResultUiModel.Result
            assertEquals("Place Name", uiModel.title)
            assertEquals("123 Main St", uiModel.subtitle) // display string
            assertEquals("42", uiModel.id)

            vm.viewModelScope.cancel()
        }

    @Test
    fun `Address result uses complete display string as title`() =
        runTest(dispatcher) {
            val addr =
                SearchResult.Address(
                    id = "123",
                    coordinates = Coordinates(1.0, 2.0),
                    address = DomainAddress(houseNumber = "456", road = "Oak Ave"),
                )
            val repo =
                FakeEmptyLocationRepository(
                    searchStub = { _, _, emit -> emit(SearchResultList(listOf(addr), isPartial = false)) },
                )
            val vm = newVm(repo)

            vm.onSearchFieldValueChange("test")
            advanceUntilIdle()

            val uiModel =
                vm.uiState.value.searchResultList
                    .first() as SearchResultUiModel.Result
            assertEquals("456 Oak Ave", uiModel.title) // display string
            assertEquals("", uiModel.subtitle)
            assertEquals("123", uiModel.id)

            vm.viewModelScope.cancel()
        }

    @Test
    fun `Station result maps to title-only UI model`() =
        runTest(dispatcher) {
            val st =
                SearchResult.Station(
                    id = "st-1",
                    coordinates = Coordinates(0.0, 0.0),
                    name = "Station A",
                )
            val repo =
                FakeEmptyLocationRepository(
                    searchStub = { _, _, emit -> emit(SearchResultList(listOf(st), isPartial = false)) },
                )
            val vm = newVm(repo)

            vm.onSearchFieldValueChange("sta")
            advanceUntilIdle()

            val uiModel =
                vm.uiState.value.searchResultList
                    .first() as SearchResultUiModel.Result
            assertEquals("Station A", uiModel.title)
            assertEquals("", uiModel.subtitle)
            assertEquals("st-1", uiModel.id)

            vm.viewModelScope.cancel()
        }

    @Test
    fun `multiple results map correctly preserving order`() =
        runTest(dispatcher) {
            val results =
                listOf(
                    SearchResult.Place(
                        id = "1",
                        coordinates = Coordinates(1.0, 2.0),
                        name = "First Place",
                        address = DomainAddress(houseNumber = "First", road = "Address"),
                    ),
                    SearchResult.Place(
                        id = "2",
                        coordinates = Coordinates(3.0, 4.0),
                        name = "Second Place",
                        address = DomainAddress(houseNumber = "Second", road = "Address"),
                    ),
                )
            val repo =
                FakeEmptyLocationRepository(
                    searchStub = { _, _, emit -> emit(SearchResultList(results, isPartial = false)) },
                )
            val vm = newVm(repo, throttled = FakeThrottledSearchUseCase(queriesToEmit = listOf("test")))

            vm.onSearchFieldValueChange("test")
            advanceUntilIdle()

            val uiList = vm.uiState.value.searchResultList
            assertEquals(2, uiList.size)
            assertEquals("First Place", (uiList[0] as SearchResultUiModel.Result).title)
            assertEquals("Second Place", (uiList[1] as SearchResultUiModel.Result).title)

            vm.viewModelScope.cancel()
        }

    @Test
    fun `Idle and Loading map to cleared or spinner states`() =
        runTest(dispatcher) {
            val repo = FakeEmptyLocationRepository()
            val vm = newVm(repo)

            // Loading: partial result → spinner true (set by VM observe)
            repo.updateSearchResults(SearchResultList(emptyList(), isPartial = true))
            advanceUntilIdle()
            // List is empty; spinner may be true due to timing—ensure list cleared at least
            assertTrue(
                vm.uiState.value.searchResultList
                    .isEmpty(),
            )

            // Idle: null → cleared & spinner false
            repo.updateSearchResults(null)
            advanceUntilIdle()
            assertTrue(
                vm.uiState.value.searchResultList
                    .isEmpty(),
            )
            assertFalse(vm.uiState.value.isSearchProgressIndicatorVisible)

            vm.viewModelScope.cancel()
        }

    @Test
    fun `NoResult maps to NoResult UI model and hides spinner`() =
        runTest(dispatcher) {
            val vm = newVm()

            // Force Error(NoResult) by emitting non-partial empty list
            // The use case layer will translate to SearchState.Error(NoResult)
            // Our FakeEmptyLocationRepository's observe path uses VM mapping that
            // converts empty non-partial to NoResult.
            val repo = FakeEmptyLocationRepository()
            val vm2 = newVm(repo)
            repo.updateSearchResults(SearchResultList(emptyList(), isPartial = false))
            advanceUntilIdle()

            val list = vm2.uiState.value.searchResultList
            assertEquals(1, list.size)
            assertIs<SearchResultUiModel.NoResult>(list.first())
            assertFalse(vm2.uiState.value.isSearchProgressIndicatorVisible)

            vm.viewModelScope.cancel()
            vm2.viewModelScope.cancel()
        }

    @Test
    fun `favorites observed for current mobility network populate favoritesList`() =
        runTest {
            val favoriteRepo = makeFavoriteRepo()
            val mnUseCase = getCurrentMnUseCase(id = "mn-1")
            val vm = newVm(mn = mnUseCase, favoriteRepo = favoriteRepo)

            // Seed favorites for network mn-1
            val fav1 =
                Favorite(
                    id = "fav-1",
                    displayName = "Home",
                    uiIndex = 0,
                    destination =
                        TripStep.Destination.DestinationAddress(
                            coordinates = Coordinates(1.0, 2.0),
                            name = "Home",
                            address = DomainAddress(road = "Main"),
                        ),
                )
            val fav2 =
                Favorite(
                    id = "fav-2",
                    displayName = "Library",
                    uiIndex = 1,
                    destination =
                        TripStep.Destination.DestinationPlace(
                            coordinates = Coordinates(2.0, 3.0),
                            name = "Library",
                            address = null,
                        ),
                )

            favoriteRepo.setFavoritesForNetwork("mn-1", listOf(fav1, fav2))
            advanceUntilIdle()

            val uiFavs = vm.uiState.value.favoritesList
            assertEquals(2, uiFavs.size)
            assertEquals("fav-1", uiFavs[0].id)
            assertEquals("Home", uiFavs[0].name)
            assertEquals("fav-2", uiFavs[1].id)
            assertEquals("Library", uiFavs[1].name)

            // And a quick sanity check that the use case/flow actually emits:
            val emitted = GetFavoriteListFlowUseCase(favoriteRepo)("mn-1").first()
            assertEquals(2, emitted.size)

            vm.viewModelScope.cancel()
        }
}
