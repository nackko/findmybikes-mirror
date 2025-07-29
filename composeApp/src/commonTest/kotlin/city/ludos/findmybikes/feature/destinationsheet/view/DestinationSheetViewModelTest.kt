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
import city.ludos.findmybikes.core.domain.location.entity.Coordinates
import city.ludos.findmybikes.core.domain.location.repository.LocationRepositoryInterface
import city.ludos.findmybikes.core.location.domain.entity.TripStep
import city.ludos.findmybikes.core.location.domain.usecase.GetSearchResultFlowUseCase
import city.ludos.findmybikes.core.location.domain.usecase.SubmitSearchQueryUseCase
import city.ludos.findmybikes.fake.core.location.domain.usecase.FakeThrottledSearchUseCase
import city.ludos.findmybikes.feature.destinationsheet.ui.SearchResultUiModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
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

private class StubLocationRepository(
    initial: Result<List<DomainSearchResult>> = Result.success(emptyList()),
    private val onSubmit: suspend (String) -> Unit = {},
) : LocationRepositoryInterface {
    private val _searchResultFlow = MutableStateFlow(initial)
    override val searchResultFlow: StateFlow<Result<List<DomainSearchResult>>> = _searchResultFlow.asStateFlow()

    override suspend fun submitSearchQuery(query: String) {
        onSubmit(query)
    }

    fun updateSearchResults(result: Result<List<DomainSearchResult>>) {
        _searchResultFlow.value = result
    }

    private val _originUserFlow = MutableSharedFlow<Result<TripStep.OriginUser>>(replay = 1)
    override val originUserFlow = _originUserFlow.asSharedFlow()
    private val _originStationFlow = MutableStateFlow<TripStep.OriginStation?>(null)
    override val originStationFlow = _originStationFlow.asStateFlow()

    override fun setOriginStation(originStation: TripStep.OriginStation?) {
        _originStationFlow.tryEmit(originStation)
    }
}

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
        runTest(dispatcher) {
            val stubRepo = StubLocationRepository()
            val getUseCase = GetSearchResultFlowUseCase(stubRepo)
            val submitUseCase = SubmitSearchQueryUseCase(stubRepo)
            val throttledSearchUseCase = FakeThrottledSearchUseCase()
            val viewModel = DestinationSheetViewModel(getUseCase, submitUseCase, throttledSearchUseCase)

            val state = viewModel.uiState.value
            assertEquals("", state.searchFieldText)
            assertFalse(state.isSearchProgressIndicatorVisible)
            assertTrue(state.searchResultList.isEmpty())

            viewModel.viewModelScope.cancel()
        }

    @Test
    fun `onSearchFieldValueChange updates searchFieldText`() =
        runTest(dispatcher) {
            val stubRepo = StubLocationRepository()
            val getUseCase = GetSearchResultFlowUseCase(stubRepo)
            val submitUseCase = SubmitSearchQueryUseCase(stubRepo)
            val throttledSearchUseCase = FakeThrottledSearchUseCase()
            val viewModel = DestinationSheetViewModel(getUseCase, submitUseCase, throttledSearchUseCase)

            viewModel.onSearchFieldValueChange("test query")

            assertEquals("test query", viewModel.uiState.value.searchFieldText)

            viewModel.viewModelScope.cancel()
        }

    @Test
    fun `onSearchFieldValueChange trims whitespace for latestQuery`() =
        runTest(dispatcher) {
            val stubRepo = StubLocationRepository()
            val getUseCase = GetSearchResultFlowUseCase(stubRepo)
            val submitUseCase = SubmitSearchQueryUseCase(stubRepo)
            val throttledSearchUseCase = FakeThrottledSearchUseCase()
            val viewModel = DestinationSheetViewModel(getUseCase, submitUseCase, throttledSearchUseCase)

            viewModel.onSearchFieldValueChange("  test query  ")
            advanceUntilIdle()

            // searchFieldText should keep original text with spaces
            assertEquals("  test query  ", viewModel.uiState.value.searchFieldText)
            // latestQuery should be trimmed - we can verify this indirectly through the fake use case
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
                    address = "Address",
                )
            val stubRepo = StubLocationRepository()
            val getUseCase = GetSearchResultFlowUseCase(stubRepo)
            val submitUseCase = SubmitSearchQueryUseCase(stubRepo)
            val throttledSearchUseCase = FakeThrottledSearchUseCase()
            val viewModel = DestinationSheetViewModel(getUseCase, submitUseCase, throttledSearchUseCase)

            // First set non-empty search text to allow results to show
            viewModel.onSearchFieldValueChange("test")

            // Then update search results
            stubRepo.updateSearchResults(Result.success(listOf(domainResult)))
            advanceUntilIdle()
            assertEquals(1, viewModel.uiState.value.searchResultList.size)

            // Clear with blank input - should clear immediately via the filter flow
            viewModel.onSearchFieldValueChange("")
            advanceUntilIdle()

            assertEquals("", viewModel.uiState.value.searchFieldText)
            assertTrue(
                viewModel.uiState.value.searchResultList
                    .isEmpty(),
            )
            assertFalse(viewModel.uiState.value.isSearchProgressIndicatorVisible)

            viewModel.viewModelScope.cancel()
        }

    @Test
    fun `onSearchResultClick clears searchFieldText and results`() =
        runTest(dispatcher) {
            val stubRepo = StubLocationRepository()
            val getUseCase = GetSearchResultFlowUseCase(stubRepo)
            val submitUseCase = SubmitSearchQueryUseCase(stubRepo)
            val throttledSearchUseCase = FakeThrottledSearchUseCase()
            val viewModel = DestinationSheetViewModel(getUseCase, submitUseCase, throttledSearchUseCase)

            // Set some initial text
            viewModel.onSearchFieldValueChange("some text")
            assertEquals("some text", viewModel.uiState.value.searchFieldText)

            // Click result should clear text and results immediately
            viewModel.onSearchResultClick()

            assertEquals("", viewModel.uiState.value.searchFieldText)
            assertTrue(
                viewModel.uiState.value.searchResultList
                    .isEmpty(),
            )
            assertFalse(viewModel.uiState.value.isSearchProgressIndicatorVisible)

            viewModel.viewModelScope.cancel()
        }

    @Test
    fun `throttledSearchUseCase is called with latestQuery flow`() =
        runTest(dispatcher) {
            val stubRepo = StubLocationRepository()
            val getUseCase = GetSearchResultFlowUseCase(stubRepo)
            val submitUseCase = SubmitSearchQueryUseCase(stubRepo)
            val throttledSearchUseCase = FakeThrottledSearchUseCase()
            val viewModel = DestinationSheetViewModel(getUseCase, submitUseCase, throttledSearchUseCase)

            // UseCase should have been invoked with the latestQuery flow
            assertTrue(throttledSearchUseCase.invokedWithFlow != null)

            viewModel.viewModelScope.cancel()
        }

    @Test
    fun `throttled search filters blank queries`() =
        runTest(dispatcher) {
            val submittedQueries = mutableListOf<String>()
            val stubRepo =
                StubLocationRepository(
                    onSubmit = { query -> submittedQueries.add(query) },
                )
            val getUseCase = GetSearchResultFlowUseCase(stubRepo)
            val submitUseCase = SubmitSearchQueryUseCase(stubRepo)
            val throttledSearchUseCase = FakeThrottledSearchUseCase()
            val viewModel = DestinationSheetViewModel(getUseCase, submitUseCase, throttledSearchUseCase)

            // Enter blank and non-blank queries
            viewModel.onSearchFieldValueChange("")
            viewModel.onSearchFieldValueChange("   ") // Whitespace only
            viewModel.onSearchFieldValueChange("valid query")
            advanceUntilIdle()

            // Only non-blank queries should trigger search
            assertEquals(listOf("valid query"), submittedQueries)

            viewModel.viewModelScope.cancel()
        }

    @Test
    fun `executeSearch is called when throttledSearchUseCase emits query`() =
        runTest(dispatcher) {
            var submitCallCount = 0
            val stubRepo =
                StubLocationRepository(
                    onSubmit = { submitCallCount++ },
                )
            val getUseCase = GetSearchResultFlowUseCase(stubRepo)
            val submitUseCase = SubmitSearchQueryUseCase(stubRepo)
            val throttledSearchUseCase = FakeThrottledSearchUseCase(queriesToEmit = listOf("test query"))
            val viewModel = DestinationSheetViewModel(getUseCase, submitUseCase, throttledSearchUseCase)

            advanceUntilIdle()

            // executeSearch should have been called, which calls submitSearchQueryUseCase
            assertEquals(1, submitCallCount)

            viewModel.viewModelScope.cancel()
        }

    @Test
    fun `executeSearch shows and hides progress indicator on success`() =
        runTest(dispatcher) {
            val stubRepo =
                StubLocationRepository(
                    onSubmit = { /* successful submission */ },
                )
            val getUseCase = GetSearchResultFlowUseCase(stubRepo)
            val submitUseCase = SubmitSearchQueryUseCase(stubRepo)
            val throttledSearchUseCase = FakeThrottledSearchUseCase(queriesToEmit = listOf("test"))
            val viewModel = DestinationSheetViewModel(getUseCase, submitUseCase, throttledSearchUseCase)

            advanceUntilIdle()

            // Progress indicator should be hidden after successful search
            assertFalse(viewModel.uiState.value.isSearchProgressIndicatorVisible)

            viewModel.viewModelScope.cancel()
        }

    @Test
    fun `executeSearch handles exception and shows error result`() =
        runTest(dispatcher) {
            val stubRepo =
                StubLocationRepository(
                    onSubmit = { throw RuntimeException("Submit failed") },
                )
            val getUseCase = GetSearchResultFlowUseCase(stubRepo)
            val submitUseCase = SubmitSearchQueryUseCase(stubRepo)
            val throttledSearchUseCase = FakeThrottledSearchUseCase(queriesToEmit = listOf("test"))
            val viewModel = DestinationSheetViewModel(getUseCase, submitUseCase, throttledSearchUseCase)

            advanceUntilIdle()

            // Should show error result and hide progress indicator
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
                    address = "123 Main St",
                )
            val stubRepo = StubLocationRepository()
            val getUseCase = GetSearchResultFlowUseCase(stubRepo)
            val submitUseCase = SubmitSearchQueryUseCase(stubRepo)
            val throttledSearchUseCase = FakeThrottledSearchUseCase()
            val viewModel = DestinationSheetViewModel(getUseCase, submitUseCase, throttledSearchUseCase)

            // Set non-empty search text first
            viewModel.onSearchFieldValueChange("test")

            // Then update search results
            stubRepo.updateSearchResults(Result.success(listOf(domainResult)))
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
                    name = "", // Empty name
                    address = "456 Oak Ave",
                )
            val stubRepo = StubLocationRepository()
            val getUseCase = GetSearchResultFlowUseCase(stubRepo)
            val submitUseCase = SubmitSearchQueryUseCase(stubRepo)
            val throttledSearchUseCase = FakeThrottledSearchUseCase()
            val viewModel = DestinationSheetViewModel(getUseCase, submitUseCase, throttledSearchUseCase)

            // Set non-empty search text first
            viewModel.onSearchFieldValueChange("test")

            stubRepo.updateSearchResults(Result.success(listOf(domainResult)))
            advanceUntilIdle()

            val uiList = viewModel.uiState.value.searchResultList
            assertEquals(1, uiList.size)
            val uiModel = uiList.first() as SearchResultUiModel.Result
            assertEquals("456 Oak Ave", uiModel.title) // Address becomes title when name is empty
            assertEquals("", uiModel.subtitle) // Subtitle is empty when name is empty
            assertEquals("123", uiModel.id)

            viewModel.viewModelScope.cancel()
        }

    @Test
    fun `multiple search results are all mapped correctly`() =
        runTest(dispatcher) {
            val domainResults =
                listOf(
                    DomainSearchResult(
                        id = "1",
                        coordinates = Coordinates(1.0, 2.0),
                        name = "First Place",
                        address = "First Address",
                    ),
                    DomainSearchResult(
                        id = "2",
                        coordinates = Coordinates(3.0, 4.0),
                        name = "Second Place",
                        address = "Second Address",
                    ),
                )
            val stubRepo = StubLocationRepository()
            val getUseCase = GetSearchResultFlowUseCase(stubRepo)
            val submitUseCase = SubmitSearchQueryUseCase(stubRepo)
            val throttledSearchUseCase = FakeThrottledSearchUseCase()
            val viewModel = DestinationSheetViewModel(getUseCase, submitUseCase, throttledSearchUseCase)

            // Set non-empty search text first
            viewModel.onSearchFieldValueChange("test")

            stubRepo.updateSearchResults(Result.success(domainResults))
            advanceUntilIdle()

            val uiList = viewModel.uiState.value.searchResultList
            assertEquals(2, uiList.size)

            val firstUiModel = uiList[0] as SearchResultUiModel.Result
            assertEquals("First Place", firstUiModel.title)
            assertEquals("First Address", firstUiModel.subtitle)
            assertEquals("1", firstUiModel.id)

            val secondUiModel = uiList[1] as SearchResultUiModel.Result
            assertEquals("Second Place", secondUiModel.title)
            assertEquals("Second Address", secondUiModel.subtitle)
            assertEquals("2", secondUiModel.id)

            viewModel.viewModelScope.cancel()
        }

    @Test
    fun `search results are ignored when search field is empty`() =
        runTest(dispatcher) {
            val domainResult =
                DomainSearchResult(
                    id = "1",
                    coordinates = Coordinates(0.0, 0.0),
                    name = "Name",
                    address = "Address",
                )
            val stubRepo = StubLocationRepository()
            val getUseCase = GetSearchResultFlowUseCase(stubRepo)
            val submitUseCase = SubmitSearchQueryUseCase(stubRepo)
            val throttledSearchUseCase = FakeThrottledSearchUseCase()
            val viewModel = DestinationSheetViewModel(getUseCase, submitUseCase, throttledSearchUseCase)

            // Keep search field empty and try to update results
            stubRepo.updateSearchResults(Result.success(listOf(domainResult)))
            advanceUntilIdle()

            // Results should be ignored because searchFieldText is empty
            assertTrue(
                viewModel.uiState.value.searchResultList
                    .isEmpty(),
            )

            viewModel.viewModelScope.cancel()
        }

    @Test
    fun `NoResult exception shows NoResult UI model`() =
        runTest(dispatcher) {
            val stubRepo = StubLocationRepository()
            val getUseCase = GetSearchResultFlowUseCase(stubRepo)
            val submitUseCase = SubmitSearchQueryUseCase(stubRepo)
            val throttledSearchUseCase = FakeThrottledSearchUseCase()
            val viewModel = DestinationSheetViewModel(getUseCase, submitUseCase, throttledSearchUseCase)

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
            val stubRepo = StubLocationRepository()
            val getUseCase = GetSearchResultFlowUseCase(stubRepo)
            val submitUseCase = SubmitSearchQueryUseCase(stubRepo)
            val throttledSearchUseCase = FakeThrottledSearchUseCase()
            val viewModel = DestinationSheetViewModel(getUseCase, submitUseCase, throttledSearchUseCase)

            stubRepo.updateSearchResults(Result.failure(NoQuery))
            advanceUntilIdle()

            // NoQuery should be ignored (no-op), so list remains empty
            assertTrue(
                viewModel.uiState.value.searchResultList
                    .isEmpty(),
            )

            viewModel.viewModelScope.cancel()
        }

    @Test
    fun `other exceptions show error UI model with exception message`() =
        runTest(dispatcher) {
            val stubRepo = StubLocationRepository()
            val getUseCase = GetSearchResultFlowUseCase(stubRepo)
            val submitUseCase = SubmitSearchQueryUseCase(stubRepo)
            val throttledSearchUseCase = FakeThrottledSearchUseCase()
            val viewModel = DestinationSheetViewModel(getUseCase, submitUseCase, throttledSearchUseCase)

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

    @Test
    fun `DestinationSheetUiState has correct defaults`() {
        val uiState = DestinationSheetUiState()

        assertEquals("", uiState.searchFieldText)
        assertFalse(uiState.isSearchProgressIndicatorVisible)
        assertTrue(uiState.searchResultList.isEmpty())
    }

    @Test
    fun `DestinationSheetUiState copy works correctly`() {
        val uiState = DestinationSheetUiState()

        val updatedState =
            uiState.copy(
                searchFieldText = "test query",
                isSearchProgressIndicatorVisible = true,
                searchResultList = listOf(SearchResultUiModel.NoResult),
            )

        assertEquals("test query", updatedState.searchFieldText)
        assertTrue(updatedState.isSearchProgressIndicatorVisible)
        assertEquals(1, updatedState.searchResultList.size)
        assertTrue(updatedState.searchResultList.first() is SearchResultUiModel.NoResult)
    }

    @Test
    fun `DestinationSheetUiState partial copy maintains other values`() {
        val initialState =
            DestinationSheetUiState(
                searchFieldText = "initial",
                isSearchProgressIndicatorVisible = true,
                searchResultList = listOf(SearchResultUiModel.NoResult),
            )

        val updatedState = initialState.copy(searchFieldText = "updated")

        assertEquals("updated", updatedState.searchFieldText)
        assertTrue(updatedState.isSearchProgressIndicatorVisible) // Should remain true
        assertEquals(1, updatedState.searchResultList.size) // Should remain same
    }
}
