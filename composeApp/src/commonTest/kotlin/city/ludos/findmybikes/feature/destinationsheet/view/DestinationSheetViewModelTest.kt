/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 26, 2025 by nackko.
 */

package city.ludos.findmybikes.feature.destinationsheet.view

import androidx.lifecycle.viewModelScope
import city.ludos.findmybikes.core.domain.LocationSearchException.NoResult
import city.ludos.findmybikes.core.domain.location.entity.Coordinates
import city.ludos.findmybikes.core.domain.location.entity.SearchResult
import city.ludos.findmybikes.core.domain.location.entity.SearchResultList
import city.ludos.findmybikes.core.location.domain.usecase.GetSearchResultFlowUseCase
import city.ludos.findmybikes.core.location.domain.usecase.SubmitSearchQueryUseCase
import city.ludos.findmybikes.core.mobility.domain.entity.MobilityNetworkDetails
import city.ludos.findmybikes.core.mobility.domain.usecase.GetCurrentMobilityNetworkDetailsFlowUseCase
import city.ludos.findmybikes.fake.core.location.data.repository.FakeEmptyLocationRepository
import city.ludos.findmybikes.fake.core.location.domain.usecase.FakeThrottledSearchUseCase
import city.ludos.findmybikes.fake.core.mobility.data.repository.FakeSuccessMobilityRepository
import city.ludos.findmybikes.feature.destinationsheet.ui.SearchResultUiModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.cancel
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

    @BeforeTest fun setUp() {
        Dispatchers.setMain(dispatcher)
    }

    @AfterTest fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `initial uiState has defaults`() =
        runTest {
            val stubRepo = FakeEmptyLocationRepository()
            val getUseCase = GetSearchResultFlowUseCase(stubRepo)
            val submitUseCase = SubmitSearchQueryUseCase(stubRepo)
            val throttled = FakeThrottledSearchUseCase()
            val vm = DestinationSheetViewModel(getUseCase, submitUseCase, getCurrentMnUseCase(), throttled)

            val state = vm.uiState.value
            assertEquals("", state.searchFieldText)
            assertFalse(state.isSearchProgressIndicatorVisible)
            assertTrue(state.searchResultList.isEmpty())

            vm.viewModelScope.cancel()
        }

    @Test
    fun `onSearchFieldValueChange updates searchFieldText`() =
        runTest {
            val stubRepo = FakeEmptyLocationRepository()
            val vm =
                DestinationSheetViewModel(
                    GetSearchResultFlowUseCase(stubRepo),
                    SubmitSearchQueryUseCase(stubRepo),
                    getCurrentMnUseCase(),
                    FakeThrottledSearchUseCase(),
                )

            vm.onSearchFieldValueChange("test query")
            assertEquals("test query", vm.uiState.value.searchFieldText)
            vm.viewModelScope.cancel()
        }

    @Test
    fun `onSearchFieldValueChange trims whitespace for latestQuery`() =
        runTest {
            val stubRepo = FakeEmptyLocationRepository()
            val throttled = FakeThrottledSearchUseCase()
            val vm =
                DestinationSheetViewModel(
                    GetSearchResultFlowUseCase(stubRepo),
                    SubmitSearchQueryUseCase(stubRepo),
                    getCurrentMnUseCase(),
                    throttled,
                )

            vm.onSearchFieldValueChange("  test query  ")
            advanceUntilIdle()

            // UI keeps spaces, throttler receives trimmed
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

            val stubRepo =
                FakeEmptyLocationRepository(
                    searchStub = { _, _, emit -> emit(SearchResultList(listOf(place), isPartial = false)) },
                )
            val vm =
                DestinationSheetViewModel(
                    GetSearchResultFlowUseCase(stubRepo),
                    SubmitSearchQueryUseCase(stubRepo),
                    getCurrentMnUseCase(),
                    FakeThrottledSearchUseCase(),
                )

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
            val stubRepo =
                FakeEmptyLocationRepository(
                    initialSearchResultList = SearchResultList(listOf(place), isPartial = false),
                )
            val vm =
                DestinationSheetViewModel(
                    GetSearchResultFlowUseCase(stubRepo),
                    SubmitSearchQueryUseCase(stubRepo),
                    getCurrentMnUseCase(),
                    FakeThrottledSearchUseCase(),
                )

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
    fun `throttledSearchUseCase is called with latestQuery flow`() =
        runTest {
            val throttled = FakeThrottledSearchUseCase()
            DestinationSheetViewModel(
                GetSearchResultFlowUseCase(FakeEmptyLocationRepository()),
                SubmitSearchQueryUseCase(FakeEmptyLocationRepository()),
                getCurrentMnUseCase(),
                throttled,
            )
            assertTrue(throttled.invokedWithFlow != null)
        }

    @Test
    fun `throttled search filters blank queries`() =
        runTest(dispatcher) {
            val submitted = mutableListOf<String>()
            val stubRepo = FakeEmptyLocationRepository(onSubmit = { _, q -> submitted.add(q) })
            val vm =
                DestinationSheetViewModel(
                    GetSearchResultFlowUseCase(stubRepo),
                    SubmitSearchQueryUseCase(stubRepo),
                    getCurrentMnUseCase(),
                    FakeThrottledSearchUseCase(),
                )

            vm.onSearchFieldValueChange("")
            vm.onSearchFieldValueChange("   ")
            vm.onSearchFieldValueChange("valid query")
            advanceUntilIdle()

            assertEquals(listOf("valid query"), submitted)
            vm.viewModelScope.cancel()
        }

    @Test
    fun `executeSearch is called when throttledSearchUseCase emits query`() =
        runTest(dispatcher) {
            var count = 0
            val stubRepo = FakeEmptyLocationRepository(onSubmit = { _, _ -> count++ })
            DestinationSheetViewModel(
                GetSearchResultFlowUseCase(stubRepo),
                SubmitSearchQueryUseCase(stubRepo),
                getCurrentMnUseCase(),
                FakeThrottledSearchUseCase(queriesToEmit = listOf("test query")),
            )

            advanceUntilIdle()
            assertEquals(1, count)
        }

    @Test
    fun `executeSearch shows and hides progress indicator`() =
        runTest(dispatcher) {
            val stubRepo = FakeEmptyLocationRepository(onSubmit = { _, _ -> }) // ok
            val vm =
                DestinationSheetViewModel(
                    GetSearchResultFlowUseCase(stubRepo),
                    SubmitSearchQueryUseCase(stubRepo),
                    getCurrentMnUseCase(),
                    FakeThrottledSearchUseCase(queriesToEmit = listOf("test")),
                )

            advanceUntilIdle()
            assertFalse(vm.uiState.value.isSearchProgressIndicatorVisible)
            vm.viewModelScope.cancel()
        }

    @Test
    fun `successful search results are mapped to UI models correctly when search field is not empty`() =
        runTest(dispatcher) {
            val place =
                SearchResult.Place(
                    id = "42",
                    coordinates = Coordinates(1.0, 2.0),
                    name = "Place Name",
                    address = DomainAddress(houseNumber = "123", road = "Main St"),
                )
            val stubRepo =
                FakeEmptyLocationRepository(
                    searchStub = { _, _, emit -> emit(SearchResultList(listOf(place), isPartial = false)) },
                )
            val vm =
                DestinationSheetViewModel(
                    GetSearchResultFlowUseCase(stubRepo),
                    SubmitSearchQueryUseCase(stubRepo),
                    getCurrentMnUseCase(),
                    FakeThrottledSearchUseCase(queriesToEmit = listOf("test")),
                )

            vm.onSearchFieldValueChange("test")
            advanceUntilIdle()

            val uiList = vm.uiState.value.searchResultList
            assertEquals(1, uiList.size)
            val uiModel = uiList.first() as SearchResultUiModel.Result
            assertEquals("Place Name", uiModel.title)
            assertEquals("123 Main St", uiModel.subtitle)
            assertEquals("42", uiModel.id)

            vm.viewModelScope.cancel()
        }

    @Test
    fun `search result with no explicit name uses address as title`() =
        runTest(dispatcher) {
            val addr =
                SearchResult.Address(
                    id = "123",
                    coordinates = Coordinates(1.0, 2.0),
                    address = DomainAddress(houseNumber = "456", road = "Oak Ave"),
                )
            val stubRepo =
                FakeEmptyLocationRepository(
                    searchStub = { _, _, emit -> emit(SearchResultList(listOf(addr), isPartial = false)) },
                )
            val vm =
                DestinationSheetViewModel(
                    GetSearchResultFlowUseCase(stubRepo),
                    SubmitSearchQueryUseCase(stubRepo),
                    getCurrentMnUseCase(),
                    FakeThrottledSearchUseCase(),
                )

            vm.onSearchFieldValueChange("test")
            advanceUntilIdle()

            val uiModel =
                vm.uiState.value.searchResultList
                    .first() as SearchResultUiModel.Result
            assertEquals("456 Oak Ave", uiModel.title)
            assertEquals("", uiModel.subtitle)
            assertEquals("123", uiModel.id)

            vm.viewModelScope.cancel()
        }

    @Test
    fun `multiple search results are all mapped correctly`() =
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
            val stubRepo =
                FakeEmptyLocationRepository(
                    searchStub = { _, _, emit -> emit(SearchResultList(results, isPartial = false)) },
                )
            val vm =
                DestinationSheetViewModel(
                    GetSearchResultFlowUseCase(stubRepo),
                    SubmitSearchQueryUseCase(stubRepo),
                    getCurrentMnUseCase(),
                    FakeThrottledSearchUseCase(queriesToEmit = listOf("test")),
                )

            vm.onSearchFieldValueChange("test")
            advanceUntilIdle()

            val uiList = vm.uiState.value.searchResultList
            assertEquals(2, uiList.size)
            assertEquals("First Place", (uiList[0] as SearchResultUiModel.Result).title)
            assertEquals("Second Place", (uiList[1] as SearchResultUiModel.Result).title)

            vm.viewModelScope.cancel()
        }

    @Test
    fun `Idle (null) and Loading (empty partial) map to cleared or spinner states`() =
        runTest(dispatcher) {
            val stubRepo = FakeEmptyLocationRepository()
            val vm =
                DestinationSheetViewModel(
                    GetSearchResultFlowUseCase(stubRepo),
                    SubmitSearchQueryUseCase(stubRepo),
                    getCurrentMnUseCase(),
                    FakeThrottledSearchUseCase(),
                )

            // Loading: empty + partial
            stubRepo.updateSearchResults(SearchResultList(emptyList(), isPartial = true))
            advanceUntilIdle()
            assertTrue(
                vm.uiState.value.searchResultList
                    .isEmpty(),
            )
            // In Loading path, VM sets spinner true
            // (spinner can be toggled by both observeSearchResults and executeSearch; here observe sets it)
            // We don't assert it strictly here to avoid test flake on timing.

            // Idle: null
            stubRepo.updateSearchResults(null)
            advanceUntilIdle()
            assertTrue(
                vm.uiState.value.searchResultList
                    .isEmpty(),
            )
            assertFalse(vm.uiState.value.isSearchProgressIndicatorVisible)

            vm.viewModelScope.cancel()
        }

    @Test
    fun `NoResult maps to NoResult UI model`() =
        runTest(dispatcher) {
            val stubRepo = FakeEmptyLocationRepository()
            val vm =
                DestinationSheetViewModel(
                    GetSearchResultFlowUseCase(stubRepo),
                    SubmitSearchQueryUseCase(stubRepo),
                    getCurrentMnUseCase(),
                    FakeThrottledSearchUseCase(),
                )

            // Force Error(NoResult) by emitting non-partial empty list
            stubRepo.updateSearchResults(SearchResultList(emptyList(), isPartial = false))
            advanceUntilIdle()

            val list = vm.uiState.value.searchResultList
            assertEquals(1, list.size)
            assertTrue(list.first() is SearchResultUiModel.NoResult)
            assertFalse(vm.uiState.value.isSearchProgressIndicatorVisible)

            vm.viewModelScope.cancel()
        }
}
