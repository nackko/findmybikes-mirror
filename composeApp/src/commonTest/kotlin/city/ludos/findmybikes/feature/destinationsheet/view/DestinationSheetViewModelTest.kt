/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 26, 2025 by nackko.
 */

package city.ludos.findmybikes.feature.destinationsheet.view

import androidx.lifecycle.viewModelScope
import city.ludos.findmybikes.core.domain.LocationSearchException.NoQuery
import city.ludos.findmybikes.core.domain.LocationSearchException.NoResult
import city.ludos.findmybikes.core.domain.location.entity.Address
import city.ludos.findmybikes.core.domain.location.entity.Coordinates
import city.ludos.findmybikes.core.location.domain.usecase.GetSearchResultFlowUseCase
import city.ludos.findmybikes.core.location.domain.usecase.SubmitSearchQueryUseCase
import city.ludos.findmybikes.fake.core.location.data.repository.FakeEmptyLocationRepository
import city.ludos.findmybikes.fake.core.location.domain.usecase.FakeThrottledSearchUseCase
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
import city.ludos.findmybikes.core.domain.location.entity.SearchResult as DomainSearchResult

@OptIn(ExperimentalCoroutinesApi::class)
class DestinationSheetViewModelTest {
    private val dispatcher = StandardTestDispatcher()

    @BeforeTest
    fun setUp() {
        Dispatchers.setMain(dispatcher)
    }

    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `initial uiState has defaults`() =
        runTest {
            val stubRepo = FakeEmptyLocationRepository()
            val getUseCase = GetSearchResultFlowUseCase(stubRepo)
            val submitUseCase = SubmitSearchQueryUseCase(stubRepo)
            val throttledSearchUseCase = FakeThrottledSearchUseCase()
            val viewModel =
                DestinationSheetViewModel(
                    getUseCase,
                    submitUseCase,
                    throttledSearchUseCase,
                )

            val state = viewModel.uiState.value
            assertEquals("", state.searchFieldText)
            assertFalse(state.isSearchProgressIndicatorVisible)
            assertTrue(state.searchResultList.isEmpty())

            viewModel.viewModelScope.cancel()
        }

    @Test
    fun `onSearchFieldValueChange updates searchFieldText`() =
        runTest {
            val stubRepo = FakeEmptyLocationRepository()
            val getUseCase = GetSearchResultFlowUseCase(stubRepo)
            val submitUseCase = SubmitSearchQueryUseCase(stubRepo)
            val throttledSearchUseCase = FakeThrottledSearchUseCase()
            val viewModel =
                DestinationSheetViewModel(
                    getUseCase,
                    submitUseCase,
                    throttledSearchUseCase,
                )

            viewModel.onSearchFieldValueChange("test query")
            assertEquals("test query", viewModel.uiState.value.searchFieldText)
            viewModel.viewModelScope.cancel()
        }

    @Test
    fun `onSearchFieldValueChange trims whitespace for latestQuery`() =
        runTest {
            val stubRepo = FakeEmptyLocationRepository()
            val getUseCase = GetSearchResultFlowUseCase(stubRepo)
            val submitUseCase = SubmitSearchQueryUseCase(stubRepo)
            val throttledSearchUseCase = FakeThrottledSearchUseCase()
            val viewModel =
                DestinationSheetViewModel(
                    getUseCase,
                    submitUseCase,
                    throttledSearchUseCase,
                )

            viewModel.onSearchFieldValueChange("  test query  ")
            advanceUntilIdle()

            // the UI text retains surrounding spaces
            assertEquals("  test query  ", viewModel.uiState.value.searchFieldText)
            // but the trimmed query lands in the throttled use-case
            assertTrue(throttledSearchUseCase.lastReceivedQueries.contains("test query"))
            viewModel.viewModelScope.cancel()
        }

    @Test
    fun `blank search input clears results immediately`() =
        runTest(dispatcher) {
            val domainResult =
                DomainSearchResult(
                    id = "1",
                    coordinates = Coordinates(0.0, 0.0),
                    name = "Name",
                    address = Address("Address"),
                )
            val stubRepo =
                FakeEmptyLocationRepository(
                    searchStub = { _ -> Result.success(listOf(domainResult)) },
                )
            val getUseCase = GetSearchResultFlowUseCase(stubRepo)
            val submitUseCase = SubmitSearchQueryUseCase(stubRepo)
            val throttledSearchUseCase = FakeThrottledSearchUseCase()
            val viewModel =
                DestinationSheetViewModel(
                    getUseCase,
                    submitUseCase,
                    throttledSearchUseCase,
                )

            // first show a result
            viewModel.onSearchFieldValueChange("test")
            advanceUntilIdle()
            assertEquals(1, viewModel.uiState.value.searchResultList.size)

            // then clear via blank input
            viewModel.onSearchFieldValueChange("")
            advanceUntilIdle()

            assertEquals("", viewModel.uiState.value.searchFieldText)
            assertTrue(
                viewModel.uiState.value.searchResultList
                    .isEmpty(),
            )
            // **spinner must also be hidden**
            assertFalse(viewModel.uiState.value.isSearchProgressIndicatorVisible)

            viewModel.viewModelScope.cancel()
        }

    @Test
    fun `onSearchResultClick clears searchFieldText, results, and hides spinner`() =
        runTest {
            val domainResult =
                DomainSearchResult(
                    id = "42",
                    coordinates = Coordinates(1.0, 2.0),
                    name = "Place Name",
                    address =
                        Address(
                            houseNumber = "123",
                            road = "Main St",
                        ),
                )
            val stubRepo =
                FakeEmptyLocationRepository(
                    initialSearchResult = Result.success(listOf(domainResult)),
                )
            val getUseCase = GetSearchResultFlowUseCase(stubRepo)
            val submitUseCase = SubmitSearchQueryUseCase(stubRepo)
            val throttledSearchUseCase = FakeThrottledSearchUseCase()
            val viewModel =
                DestinationSheetViewModel(
                    getUseCase,
                    submitUseCase,
                    throttledSearchUseCase,
                )

            // simulate existing result
            viewModel.onSearchFieldValueChange("test")
            advanceUntilIdle()
            assertTrue(
                viewModel.uiState.value.searchResultList
                    .isNotEmpty(),
            )

            // now click
            viewModel.onSearchResultClick()
            advanceUntilIdle()

            // clears the text and results
            assertEquals("", viewModel.uiState.value.searchFieldText)
            assertTrue(
                viewModel.uiState.value.searchResultList
                    .isEmpty(),
            )
            // **and spinner is hidden**
            assertFalse(viewModel.uiState.value.isSearchProgressIndicatorVisible)

            viewModel.viewModelScope.cancel()
        }

    @Test
    fun `throttledSearchUseCase is called with latestQuery flow`() =
        runTest {
            val stubRepo = FakeEmptyLocationRepository()
            val getUseCase = GetSearchResultFlowUseCase(stubRepo)
            val submitUseCase = SubmitSearchQueryUseCase(stubRepo)
            val throttledSearchUseCase = FakeThrottledSearchUseCase()
            DestinationSheetViewModel(
                getUseCase,
                submitUseCase,
                throttledSearchUseCase,
            )

            assertTrue(throttledSearchUseCase.invokedWithFlow != null)
        }

    @Test
    fun `throttled search filters blank queries`() =
        runTest(dispatcher) {
            val submitted = mutableListOf<String>()
            val stubRepo = FakeEmptyLocationRepository(onSubmit = { q -> submitted.add(q) })
            val getUseCase = GetSearchResultFlowUseCase(stubRepo)
            val submitUseCase = SubmitSearchQueryUseCase(stubRepo)
            val throttledSearchUseCase = FakeThrottledSearchUseCase()
            val viewModel =
                DestinationSheetViewModel(
                    getUseCase,
                    submitUseCase,
                    throttledSearchUseCase,
                )

            viewModel.onSearchFieldValueChange("")
            viewModel.onSearchFieldValueChange("   ")
            viewModel.onSearchFieldValueChange("valid query")
            advanceUntilIdle()

            assertEquals(listOf("valid query"), submitted)
            viewModel.viewModelScope.cancel()
        }

    @Test
    fun `executeSearch is called when throttledSearchUseCase emits query`() =
        runTest(dispatcher) {
            var count = 0
            val stubRepo = FakeEmptyLocationRepository(onSubmit = { count++ })
            val getUseCase = GetSearchResultFlowUseCase(stubRepo)
            val submitUseCase = SubmitSearchQueryUseCase(stubRepo)
            val throttledSearchUseCase = FakeThrottledSearchUseCase(queriesToEmit = listOf("test query"))
            val viewModel =
                DestinationSheetViewModel(
                    getUseCase,
                    submitUseCase,
                    throttledSearchUseCase,
                )

            advanceUntilIdle()
            assertEquals(1, count)
            viewModel.viewModelScope.cancel()
        }

    @Test
    fun `executeSearch shows and hides progress indicator on success`() =
        runTest(dispatcher) {
            val stubRepo = FakeEmptyLocationRepository(onSubmit = { /* ok */ })
            val getUseCase = GetSearchResultFlowUseCase(stubRepo)
            val submitUseCase = SubmitSearchQueryUseCase(stubRepo)
            val throttledSearchUseCase = FakeThrottledSearchUseCase(queriesToEmit = listOf("test"))
            val viewModel =
                DestinationSheetViewModel(
                    getUseCase,
                    submitUseCase,
                    throttledSearchUseCase,
                )

            advanceUntilIdle()
            assertFalse(viewModel.uiState.value.isSearchProgressIndicatorVisible)
            viewModel.viewModelScope.cancel()
        }

    @Test
    fun `executeSearch handles exception and shows error result`() =
        runTest(dispatcher) {
            val stubRepo = FakeEmptyLocationRepository(onSubmit = { throw RuntimeException("Submit failed") })
            val getUseCase = GetSearchResultFlowUseCase(stubRepo)
            val submitUseCase = SubmitSearchQueryUseCase(stubRepo)
            val throttledSearchUseCase = FakeThrottledSearchUseCase(queriesToEmit = listOf("test"))
            val viewModel =
                DestinationSheetViewModel(
                    getUseCase,
                    submitUseCase,
                    throttledSearchUseCase,
                )

            advanceUntilIdle()

            val list = viewModel.uiState.value.searchResultList
            assertEquals(1, list.size)
            val uiModel = list.first() as SearchResultUiModel.Result
            assertEquals("Submit failed", uiModel.title)
            assertEquals("NO_ID", uiModel.id)
            assertFalse(viewModel.uiState.value.isSearchProgressIndicatorVisible)

            viewModel.viewModelScope.cancel()
        }

    @Test
    fun `successful search results are mapped to UI models correctly when search field is not empty`() =
        runTest(dispatcher) {
            val domainResult =
                DomainSearchResult(
                    id = "42",
                    coordinates = Coordinates(1.0, 2.0),
                    name = "Place Name",
                    address =
                        Address(
                            houseNumber = "123",
                            road = "Main St",
                        ),
                )
            // Stub submitSearchQuery to return our single result
            val stubRepo =
                FakeEmptyLocationRepository(
                    searchStub = { _ -> Result.success(listOf(domainResult)) },
                )
            val getUseCase = GetSearchResultFlowUseCase(stubRepo)
            val submitUseCase = SubmitSearchQueryUseCase(stubRepo)
            // Make the throttler emit immediately for "test"
            val throttledSearchUseCase = FakeThrottledSearchUseCase(queriesToEmit = listOf("test"))
            val viewModel =
                DestinationSheetViewModel(
                    getUseCase,
                    submitUseCase,
                    throttledSearchUseCase,
                )

            // Trigger search
            viewModel.onSearchFieldValueChange("test")
            advanceUntilIdle()

            val uiList = viewModel.uiState.value.searchResultList
            assertEquals(1, uiList.size)
            val uiModel = uiList.first() as SearchResultUiModel.Result
            assertEquals("Place Name", uiModel.title)
            assertEquals("123 Main St", uiModel.subtitle)
            assertEquals("42", uiModel.id)

            viewModel.viewModelScope.cancel()
        }

    @Test
    fun `search result with empty name uses address as title`() =
        runTest(dispatcher) {
            val domainResult =
                DomainSearchResult(
                    id = "123",
                    coordinates = Coordinates(1.0, 2.0),
                    name = null,
                    address =
                        Address(
                            houseNumber = "456",
                            road = "Oak Ave",
                        ),
                )
            // stub submitSearchQuery to immediately produce our single result
            val stubRepo =
                FakeEmptyLocationRepository(
                    searchStub = { _ -> Result.success(listOf(domainResult)) },
                )
            val getUseCase = GetSearchResultFlowUseCase(stubRepo)
            val submitUseCase = SubmitSearchQueryUseCase(stubRepo)
            val throttledSearchUseCase = FakeThrottledSearchUseCase()
            val viewModel =
                DestinationSheetViewModel(
                    getUseCase,
                    submitUseCase,
                    throttledSearchUseCase,
                )

            // trigger the search
            viewModel.onSearchFieldValueChange("test")
            advanceUntilIdle()

            val uiList = viewModel.uiState.value.searchResultList
            assertEquals(1, uiList.size)
            val uiModel = uiList.first() as SearchResultUiModel.Result

            // since name is empty, address becomes the title
            assertEquals("456 Oak Ave", uiModel.title)
            assertEquals("", uiModel.subtitle)
            assertEquals("123", uiModel.id)

            viewModel.viewModelScope.cancel()
        }

    @Test
    fun `multiple search results are all mapped correctly`() =
        runTest(dispatcher) {
            val domainResults =
                listOf(
                    DomainSearchResult("1", Coordinates(1.0, 2.0), "First Place", Address("First Address")),
                    DomainSearchResult("2", Coordinates(3.0, 4.0), "Second Place", Address("Second Address")),
                )
            // Stub submitSearchQuery to return our two results
            val stubRepo =
                FakeEmptyLocationRepository(
                    searchStub = { _ -> Result.success(domainResults) },
                )
            val getUseCase = GetSearchResultFlowUseCase(stubRepo)
            val submitUseCase = SubmitSearchQueryUseCase(stubRepo)
            // Have the throttler emit "test" so executeSearch runs
            val throttledSearchUseCase = FakeThrottledSearchUseCase(queriesToEmit = listOf("test"))
            val viewModel =
                DestinationSheetViewModel(
                    getUseCase,
                    submitUseCase,
                    throttledSearchUseCase,
                )

            viewModel.onSearchFieldValueChange("test")
            advanceUntilIdle()

            val uiList = viewModel.uiState.value.searchResultList
            assertEquals(2, uiList.size)
            assertEquals("First Place", (uiList[0] as SearchResultUiModel.Result).title)
            assertEquals("Second Place", (uiList[1] as SearchResultUiModel.Result).title)

            viewModel.viewModelScope.cancel()
        }

    @Test
    fun `search results are ignored when search field is empty`() =
        runTest(dispatcher) {
            val domainResult = DomainSearchResult("1", Coordinates(0.0, 0.0), "Name", Address("Address"))
            val stubRepo = FakeEmptyLocationRepository()
            val getUseCase = GetSearchResultFlowUseCase(stubRepo)
            val submitUseCase = SubmitSearchQueryUseCase(stubRepo)
            val throttledSearchUseCase = FakeThrottledSearchUseCase()
            val viewModel =
                DestinationSheetViewModel(
                    getUseCase,
                    submitUseCase,
                    throttledSearchUseCase,
                )

            stubRepo.updateSearchResults(Result.success(listOf(domainResult)))
            advanceUntilIdle()

            assertTrue(
                viewModel.uiState.value.searchResultList
                    .isEmpty(),
            )
            viewModel.viewModelScope.cancel()
        }

    @Test
    fun `NoResult exception shows NoResult UI model`() =
        runTest(dispatcher) {
            val stubRepo = FakeEmptyLocationRepository()
            val getUseCase = GetSearchResultFlowUseCase(stubRepo)
            val submitUseCase = SubmitSearchQueryUseCase(stubRepo)
            val throttledSearchUseCase = FakeThrottledSearchUseCase()
            val viewModel =
                DestinationSheetViewModel(
                    getUseCase,
                    submitUseCase,
                    throttledSearchUseCase,
                )

            stubRepo.updateSearchResults(Result.failure(NoResult))
            advanceUntilIdle()

            val list = viewModel.uiState.value.searchResultList
            assertEquals(1, list.size)
            assertTrue(list.first() is SearchResultUiModel.NoResult)

            viewModel.viewModelScope.cancel()
        }

    @Test
    fun `NoQuery exception is ignored and shows no results`() =
        runTest(dispatcher) {
            val stubRepo = FakeEmptyLocationRepository()
            val getUseCase = GetSearchResultFlowUseCase(stubRepo)
            val submitUseCase = SubmitSearchQueryUseCase(stubRepo)
            val throttledSearchUseCase = FakeThrottledSearchUseCase()
            val viewModel =
                DestinationSheetViewModel(
                    getUseCase,
                    submitUseCase,
                    throttledSearchUseCase,
                )

            stubRepo.updateSearchResults(Result.failure(NoQuery))
            advanceUntilIdle()

            assertTrue(
                viewModel.uiState.value.searchResultList
                    .isEmpty(),
            )
            viewModel.viewModelScope.cancel()
        }

    @Test
    fun `other exceptions show error UI model with exception message`() =
        runTest(dispatcher) {
            val stubRepo = FakeEmptyLocationRepository()
            val getUseCase = GetSearchResultFlowUseCase(stubRepo)
            val submitUseCase = SubmitSearchQueryUseCase(stubRepo)
            val throttledSearchUseCase = FakeThrottledSearchUseCase()
            val viewModel =
                DestinationSheetViewModel(
                    getUseCase,
                    submitUseCase,
                    throttledSearchUseCase,
                )

            val errorMessage = "Network error occurred"
            stubRepo.updateSearchResults(Result.failure(RuntimeException(errorMessage)))
            advanceUntilIdle()

            val list = viewModel.uiState.value.searchResultList
            assertEquals(1, list.size)
            val uiModel = list.first() as SearchResultUiModel.Result
            assertEquals(errorMessage, uiModel.title)
            assertEquals("", uiModel.subtitle)
            assertEquals("NO_ID", uiModel.id)
            assertFalse(viewModel.uiState.value.isSearchProgressIndicatorVisible)

            viewModel.viewModelScope.cancel()
        }
}
