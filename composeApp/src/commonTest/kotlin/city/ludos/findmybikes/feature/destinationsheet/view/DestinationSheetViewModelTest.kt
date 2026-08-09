/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city
 *
 * Created on July 26, 2025 by nackko.
 */

package city.ludos.findmybikes.feature.destinationsheet.view

import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.runtime.snapshots.Snapshot
import androidx.lifecycle.viewModelScope
import city.ludos.findmybikes.core.appstate.domain.usecase.GetEditingFavoriteIdUseCase
import city.ludos.findmybikes.core.appstate.domain.usecase.IsFavoriteListInEditModeUseCase
import city.ludos.findmybikes.core.appstate.domain.usecase.SetEditingFavoriteIdUseCase
import city.ludos.findmybikes.core.design.theme.Alpha.OPAQUE
import city.ludos.findmybikes.core.design.theme.Alpha.TWENTY_FIVE_PERCENT
import city.ludos.findmybikes.core.domain.favorite.entity.Favorite
import city.ludos.findmybikes.core.domain.location.entity.Coordinates
import city.ludos.findmybikes.core.domain.location.entity.SearchResult
import city.ludos.findmybikes.core.favorite.domain.usecase.AddFavoriteUseCase
import city.ludos.findmybikes.core.favorite.domain.usecase.GetFavoriteListFlowUseCase
import city.ludos.findmybikes.core.favorite.domain.usecase.HasPendingFavoriteChangesUseCase
import city.ludos.findmybikes.core.favorite.domain.usecase.SetPendingFavoriteChangesUseCase
import city.ludos.findmybikes.core.location.domain.entity.SearchState
import city.ludos.findmybikes.core.location.domain.entity.TripStep
import city.ludos.findmybikes.core.location.domain.usecase.GetSearchStateFlowUseCase
import city.ludos.findmybikes.core.location.domain.usecase.SubmitSearchQueryUseCase
import city.ludos.findmybikes.core.mobility.domain.usecase.GetCurrentMobilityNetworkDetailsFlowUseCase
import city.ludos.findmybikes.fake.core.appstate.data.repository.FakeEmptyAppStateRepository
import city.ludos.findmybikes.fake.core.favorite.data.repository.FakeFavoriteRepository
import city.ludos.findmybikes.fake.core.location.data.repository.FakeEmptyLocationRepository
import city.ludos.findmybikes.fake.core.mobility.data.repository.FakeSuccessMobilityRepository
import city.ludos.findmybikes.feature.destinationsheet.ui.SearchResultUiModel
import city.ludos.findmybikes.feature.destinationsheet.ui.component.FavoriteId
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
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.time.ExperimentalTime
import city.ludos.findmybikes.core.domain.location.entity.Address as DomainAddress

@OptIn(ExperimentalCoroutinesApi::class, ExperimentalTime::class)
class DestinationSheetViewModelTest {
    private val dispatcher = StandardTestDispatcher()

    private fun getCurrentMnUseCase(id: String = "mn-1"): GetCurrentMobilityNetworkDetailsFlowUseCase {
        val mobilityRepo =
            FakeSuccessMobilityRepository(
                stationList = emptyList(),
                initialMobilityNetworkId = id,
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

    // TextFieldState edits happen outside composition in VM tests; snapshotFlow only
    // emits once a snapshot is applied (R4). An explicit mutable snapshot notifies
    // apply observers synchronously, unlike sendApplyNotifications which races with
    // concurrent global-snapshot advances from previously-run UI tests.
    private fun DestinationSheetViewModel.setSearchText(text: String) {
        Snapshot.withMutableSnapshot {
            searchFieldState.setTextAndPlaceCursorAtEnd(text)
        }
    }

    @AfterTest fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun newVm(
        repo: FakeEmptyLocationRepository = FakeEmptyLocationRepository(),
        mn: GetCurrentMobilityNetworkDetailsFlowUseCase = getCurrentMnUseCase(),
        favoriteRepo: FakeFavoriteRepository = makeFavoriteRepo(),
        appStateRepo: FakeEmptyAppStateRepository = FakeEmptyAppStateRepository(),
    ): DestinationSheetViewModel =
        DestinationSheetViewModel(
            submitSearchQueryUseCase = SubmitSearchQueryUseCase(repo),
            getCurrentMobilityNetworkDetailsUseCase = mn,
            getFavoriteListFlowUseCase = GetFavoriteListFlowUseCase(favoriteRepo),
            isFavoriteListInEditModeUseCase = IsFavoriteListInEditModeUseCase(appStateRepo),
            setEditingFavoriteIdUseCase = SetEditingFavoriteIdUseCase(appStateRepo),
            setPendingFavoriteChangesUseCase = SetPendingFavoriteChangesUseCase(appStateRepo),
            hasPendingFavoriteChangesUseCase = HasPendingFavoriteChangesUseCase(appStateRepo),
            addToFavoriteUseCase = AddFavoriteUseCase(favoriteRepo),
            getSearchStateFlowUseCase = GetSearchStateFlowUseCase(repo),
            getEditingFavoriteIdUseCase = GetEditingFavoriteIdUseCase(appStateRepo),
        )

    @Test
    fun `initial uiState has defaults including empty favorites and edit-mode off`() =
        runTest {
            val vm = newVm()
            val state = vm.uiState.value
            assertEquals("", vm.searchFieldState.text.toString())
            assertFalse(state.isSearchProgressIndicatorVisible)
            assertTrue(state.searchResultList.isEmpty())
            assertTrue(state.favoritesList.isEmpty())
            assertFalse(state.isFavoriteListInEditMode)
            vm.viewModelScope.cancel()
        }

    @Test
    fun `onSearchFieldClearButtonClick clears search field text`() =
        runTest {
            val vm = newVm()
            vm.setSearchText("test query")
            assertEquals("test query", vm.searchFieldState.text.toString())

            vm.onSearchFieldClearButtonClick()

            assertEquals("", vm.searchFieldState.text.toString())
            vm.viewModelScope.cancel()
        }

    @Test
    fun `search field input trims whitespace for latestQuery (repo sees trimmed)`() =
        runTest {
            val seen = mutableListOf<String>()
            val repo =
                FakeEmptyLocationRepository(
                    onSubmit = { _, _, q -> seen += q },
                    // return a single Idle so VM clears spinner if needed
                    searchStub = { _, _, _, emit -> emit(SearchState.Idle) },
                )
            val vm = newVm(repo = repo)

            vm.setSearchText("  test query  ")
            advanceUntilIdle()

            assertEquals(listOf("test query"), seen)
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

            val repo = FakeEmptyLocationRepository()
            val vm = newVm(repo)

            // Next submit will emit a Success
            repo.enqueueSearchStates(
                SearchState.Success(
                    resultList = listOf(place),
                    isLoadingMore = false,
                ),
            )

            // show a result
            vm.setSearchText("test")
            advanceUntilIdle()
            assertEquals(1, vm.uiState.value.searchResultList.size)

            // then clear via blank input
            vm.setSearchText("")
            advanceUntilIdle()

            assertEquals("", vm.searchFieldState.text.toString())
            assertTrue(
                vm.uiState.value.searchResultList
                    .isEmpty(),
            )
            assertFalse(vm.uiState.value.isSearchProgressIndicatorVisible)

            vm.viewModelScope.cancel()
        }

    @Test
    fun `onSearchResultClick clears search field text, results, and hides spinner`() =
        runTest {
            val place =
                SearchResult.Place(
                    id = "42",
                    coordinates = Coordinates(1.0, 2.0),
                    name = "Place Name",
                    address = DomainAddress(houseNumber = "123", road = "Main St"),
                )

            // Fake repo now queues SearchState emissions per submit
            val repo =
                FakeEmptyLocationRepository().apply {
                    enqueueSearchStates(
                        SearchState.Success(
                            resultList = listOf(place),
                            isLoadingMore = false,
                        ),
                    )
                }
            val vm = newVm(repo)

            // Trigger a search so the queued Success is emitted and rendered
            vm.setSearchText("test")
            advanceUntilIdle()
            assertTrue(
                vm.uiState.value.searchResultList
                    .isNotEmpty(),
            )

            // Clicking a result clears text, results, and hides spinner
            vm.onSearchResultClick()
            advanceUntilIdle()

            assertEquals("", vm.searchFieldState.text.toString())
            assertTrue(
                vm.uiState.value.searchResultList
                    .isEmpty(),
            )
            assertFalse(vm.uiState.value.isSearchProgressIndicatorVisible)

            vm.viewModelScope.cancel()
        }

    @Test
    fun `blank or whitespace queries do not call repository`() =
        runTest(dispatcher) {
            val submitted = mutableListOf<String>()
            val repo =
                FakeEmptyLocationRepository(
                    onSubmit = { _, _, q -> submitted += q },
                    searchStub = { _, _, _, _ -> }, // no-op
                )
            val vm = newVm(repo)

            vm.setSearchText("")
            vm.setSearchText("   ")
            advanceUntilIdle()

            assertTrue(submitted.isEmpty())
            vm.viewModelScope.cancel()
        }

    @Test
    fun `typing a non-blank query triggers repository submit once`() =
        runTest(dispatcher) {
            var count = 0
            val repo =
                FakeEmptyLocationRepository(
                    onSubmit = { _, _, _ -> count++ },
                    searchStub = { _, _, _, emit -> emit(SearchState.Idle) },
                )
            val vm = newVm(repo)

            vm.setSearchText("test query")
            advanceUntilIdle()

            assertEquals(1, count)
            vm.viewModelScope.cancel()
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
            val repo = FakeEmptyLocationRepository()
            val vm = newVm(repo)

            // Next submit emits Success with our place
            repo.enqueueSearchStates(
                SearchState.Success(
                    resultList = listOf(place),
                    isLoadingMore = false,
                ),
            )

            vm.setSearchText("test")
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
    fun `Address result uses complete display string as title`() =
        runTest(dispatcher) {
            val addr =
                SearchResult.Address(
                    id = "123",
                    coordinates = Coordinates(1.0, 2.0),
                    address = DomainAddress(houseNumber = "456", road = "Oak Ave"),
                )
            val repo = FakeEmptyLocationRepository()
            val vm = newVm(repo)

            repo.enqueueSearchStates(
                SearchState.Success(
                    resultList = listOf(addr),
                    isLoadingMore = false,
                ),
            )

            vm.setSearchText("test")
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
    fun `Station result maps to title-only UI model`() =
        runTest(dispatcher) {
            val st =
                SearchResult.Station(
                    id = "st-1",
                    coordinates = Coordinates(0.0, 0.0),
                    name = "Station A",
                )
            val repo = FakeEmptyLocationRepository()
            val vm = newVm(repo)

            repo.enqueueSearchStates(
                SearchState.Success(
                    resultList = listOf(st),
                    isLoadingMore = false,
                ),
            )

            vm.setSearchText("sta")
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
            val repo = FakeEmptyLocationRepository()
            val vm = newVm(repo)

            repo.enqueueSearchStates(
                SearchState.Success(
                    resultList = results,
                    isLoadingMore = false,
                ),
            )

            vm.setSearchText("test")
            advanceUntilIdle()

            val uiList = vm.uiState.value.searchResultList
            assertEquals(2, uiList.size)
            assertEquals("First Place", (uiList[0] as SearchResultUiModel.Result).title)
            assertEquals("Second Place", (uiList[1] as SearchResultUiModel.Result).title)

            vm.viewModelScope.cancel()
        }

    @Test
    fun `Idle and Loading map to spinner off or on`() =
        runTest(dispatcher) {
            val repo = FakeEmptyLocationRepository()
            val vm = newVm(repo)

            // For a short query (len < 3), use case returns Idle → spinner false, results untouched.
            vm.setSearchText("ab") // trimmed length 2
            advanceUntilIdle()
            assertFalse(vm.uiState.value.isSearchProgressIndicatorVisible)
            assertTrue(
                vm.uiState.value.searchResultList
                    .isEmpty(),
            )

            // Next submit: Loading then Success
            repo.enqueueSearchStates(
                SearchState.Loading,
                SearchState
                    .Success(emptyList(), isLoadingMore = false),
            )

            vm.setSearchText("longer")
            advanceUntilIdle()

            // After final Success(empty, final) → spinner false, list empty
            assertFalse(vm.uiState.value.isSearchProgressIndicatorVisible)
            assertTrue(
                vm.uiState.value.searchResultList
                    .isEmpty(),
            )

            vm.viewModelScope.cancel()
        }

    @Test
    fun `Error state maps to a single Result item with the exception message and hides spinner`() =
        runTest(dispatcher) {
            val repo = FakeEmptyLocationRepository()
            val vm = newVm(repo)

            repo.enqueueSearchStates(
                SearchState.Error(
                    exception = IllegalStateException("No result"),
                ),
            )

            vm.setSearchText("test")
            advanceUntilIdle()

            val list = vm.uiState.value.searchResultList
            assertEquals(1, list.size)
            val r = list.first() as SearchResultUiModel.Result
            assertEquals("No result", r.title)
            assertEquals("NO_ID", r.id)
            assertFalse(vm.uiState.value.isSearchProgressIndicatorVisible)

            vm.viewModelScope.cancel()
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

    // ---- NEW BEHAVIOR: edit-mode flow wiring ----

    @Test
    fun `isFavoriteListInEditMode flows into uiState`() =
        runTest {
            val appStateRepo = FakeEmptyAppStateRepository()
            val vm = newVm(appStateRepo = appStateRepo)

            // default is false
            assertFalse(vm.uiState.value.isFavoriteListInEditMode)

            // toggle to true
            appStateRepo.setIsFavoriteListInEditMode(true)
            advanceUntilIdle()
            assertTrue(vm.uiState.value.isFavoriteListInEditMode)

            // back to false
            appStateRepo.setIsFavoriteListInEditMode(false)
            advanceUntilIdle()
            assertFalse(vm.uiState.value.isFavoriteListInEditMode)

            vm.viewModelScope.cancel()
        }

    @Test
    fun `entering edit-mode makes per-item edit controls visible`() =
        runTest {
            val favoriteRepo = makeFavoriteRepo()
            val appStateRepo = FakeEmptyAppStateRepository()
            val vm = newVm(favoriteRepo = favoriteRepo, appStateRepo = appStateRepo)

            // Seed one favorite so we can check flags
            favoriteRepo.setFavoritesForNetwork(
                "mn-1",
                listOf(
                    Favorite(
                        id = "fav-1",
                        displayName = "Home",
                        uiIndex = 0,
                        destination =
                            TripStep.Destination.DestinationAddress(
                                coordinates = Coordinates(0.0, 0.0),
                                address = DomainAddress(road = "Main"),
                            ),
                    ),
                ),
            )
            advanceUntilIdle()

            appStateRepo.setIsFavoriteListInEditMode(true)
            advanceUntilIdle()

            val item =
                vm.uiState.value.favoritesList
                    .first()
            assertTrue(item.isEditButtonVisible)
            assertTrue(item.isDeleteButtonVisible)
            assertTrue(item.isDragHandleVisible)

            vm.viewModelScope.cancel()
        }

    // ---- NEW BEHAVIOR: local reordering ----

    @Test
    fun `onFavoriteListReorder moves item from index to index in current ui list`() =
        runTest {
            val favoriteRepo = makeFavoriteRepo()
            val mnUseCase = getCurrentMnUseCase(id = "mn-1")
            val vm = newVm(mn = mnUseCase, favoriteRepo = favoriteRepo)

            val favA =
                Favorite(
                    id = "A",
                    displayName = "A",
                    uiIndex = 0,
                    destination =
                        TripStep.Destination.DestinationPlace(
                            coordinates = Coordinates(0.0, 0.0),
                            name = "A",
                            address = null,
                        ),
                )
            val favB =
                Favorite(
                    id = "B",
                    displayName = "B",
                    uiIndex = 1,
                    destination =
                        TripStep.Destination.DestinationPlace(
                            coordinates = Coordinates(0.0, 0.0),
                            name = "B",
                            address = null,
                        ),
                )
            val favC =
                Favorite(
                    id = "C",
                    displayName = "C",
                    uiIndex = 2,
                    destination =
                        TripStep.Destination.DestinationPlace(
                            coordinates = Coordinates(0.0, 0.0),
                            name = "C",
                            address = null,
                        ),
                )

            // Seed initial order: [A, B, C]
            favoriteRepo.setFavoritesForNetwork("mn-1", listOf(favA, favB, favC))
            advanceUntilIdle()
            assertEquals(
                listOf("A", "B", "C"),
                vm.uiState.value.favoritesList
                    .map { it.id },
            )

            // Move A (0) to position 2 -> [B, C, A]
            vm.onFavoriteListReorder(fromIndex = 0, toIndex = 2)
            advanceUntilIdle()
            assertEquals(
                listOf("B", "C", "A"),
                vm.uiState.value.favoritesList
                    .map { it.id },
            )

            // Move C (currently at 1) to position 0 -> [C, B, A]
            vm.onFavoriteListReorder(fromIndex = 1, toIndex = 0)
            advanceUntilIdle()
            assertEquals(
                listOf("C", "B", "A"),
                vm.uiState.value.favoritesList
                    .map { it.id },
            )

            vm.viewModelScope.cancel()
        }

    // ---- NEW BEHAVIOR: per-item edit/confirm/discard interactions ----

    @Test
    fun `onFavoriteEditClick sets editing id and toggles per-item UI states`() =
        runTest {
            val favoriteRepo = makeFavoriteRepo()
            val appStateRepo = FakeEmptyAppStateRepository()
            val vm = newVm(favoriteRepo = favoriteRepo, appStateRepo = appStateRepo)

            // Seed [A, B, C]
            favoriteRepo.setFavoritesForNetwork(
                "mn-1",
                listOf(
                    Favorite("A", "A", 0, TripStep.Destination.DestinationPlace(Coordinates(0.0, 0.0), "A", null)),
                    Favorite("B", "B", 1, TripStep.Destination.DestinationPlace(Coordinates(0.0, 0.0), "B", null)),
                    Favorite("C", "C", 2, TripStep.Destination.DestinationPlace(Coordinates(0.0, 0.0), "C", null)),
                ),
            )
            advanceUntilIdle()

            // Click edit on "B"
            val target: FavoriteId = "B"
            vm.onFavoriteEditClick(target)
            advanceUntilIdle()

            // repo editing id set
            assertEquals(target, appStateRepo.editingFavoriteId.first())

            val items =
                vm.uiState.value.favoritesList
                    .associateBy { it.id }

            // Clicked item "B"
            val b = items.getValue("B")
            assertFalse(b.isEditButtonVisible)
            assertFalse(b.isDeleteButtonVisible)
            assertFalse(b.isDragHandleVisible)
            assertTrue(b.isConfirmButtonVisible)
            assertTrue(b.isDiscardButtonVisible)
            assertEquals(OPAQUE, b.nameAlpha)
            assertFalse(b.isEditButtonEnable)
            assertFalse(b.isDeleteButtonEnable)

            // Non-clicked items are dimmed, controls hidden/disabled as per VM logic
            for (id in listOf("A", "C")) {
                val it = items.getValue(id)
                assertTrue(it.isEditButtonVisible)
                assertTrue(it.isDeleteButtonVisible)
                assertFalse(it.isDragHandleVisible)
                assertFalse(it.isConfirmButtonVisible)
                assertFalse(it.isDiscardButtonVisible)
                assertEquals(TWENTY_FIVE_PERCENT, it.nameAlpha)
                assertFalse(it.isEditButtonEnable)
                assertFalse(it.isDeleteButtonEnable)
            }

            vm.viewModelScope.cancel()
        }

    @Test
    fun `onFavoriteDiscardClick clears editing id and reinitializes per-item UI`() =
        runTest {
            val favoriteRepo = makeFavoriteRepo()
            val appStateRepo = FakeEmptyAppStateRepository()
            val vm = newVm(favoriteRepo = favoriteRepo, appStateRepo = appStateRepo)

            // Seed
            favoriteRepo.setFavoritesForNetwork(
                "mn-1",
                listOf(
                    Favorite("X", "X", 0, TripStep.Destination.DestinationPlace(Coordinates(0.0, 0.0), "X", null)),
                    Favorite("Y", "Y", 1, TripStep.Destination.DestinationPlace(Coordinates(0.0, 0.0), "Y", null)),
                ),
            )
            advanceUntilIdle()

            // Enter editing on X, then discard
            vm.onFavoriteEditClick("X")
            advanceUntilIdle()
            vm.onFavoriteDiscardClick("X")
            advanceUntilIdle()

            assertNull(appStateRepo.editingFavoriteId.first())

            // All items reset
            vm.uiState.value.favoritesList.forEach { item ->
                assertEquals(OPAQUE, item.nameAlpha)
                assertTrue(item.isEditButtonVisible)
                assertTrue(item.isEditButtonEnable)
                assertTrue(item.isDeleteButtonVisible)
                assertTrue(item.isDeleteButtonEnable)
                assertTrue(item.isDragHandleVisible)
                assertFalse(item.isConfirmButtonVisible)
                assertFalse(item.isDiscardButtonVisible)
            }

            vm.viewModelScope.cancel()
        }

    @Test
    fun `onFavoriteConfirmClick clears editing id and reinitializes per-item UI`() =
        runTest {
            val favoriteRepo = makeFavoriteRepo()
            val appStateRepo = FakeEmptyAppStateRepository()
            val vm = newVm(favoriteRepo = favoriteRepo, appStateRepo = appStateRepo)

            favoriteRepo.setFavoritesForNetwork(
                "mn-1",
                listOf(
                    Favorite("P", "P", 0, TripStep.Destination.DestinationPlace(Coordinates(0.0, 0.0), "P", null)),
                    Favorite("Q", "Q", 1, TripStep.Destination.DestinationPlace(Coordinates(0.0, 0.0), "Q", null)),
                ),
            )
            advanceUntilIdle()

            vm.onFavoriteEditClick("Q")
            advanceUntilIdle()
            vm.onFavoriteConfirmClick()
            advanceUntilIdle()

            assertNull(appStateRepo.editingFavoriteId.first())

            vm.uiState.value.favoritesList.forEach { item ->
                assertEquals(OPAQUE, item.nameAlpha)
                assertTrue(item.isEditButtonVisible)
                assertTrue(item.isEditButtonEnable)
                assertTrue(item.isDeleteButtonVisible)
                assertTrue(item.isDeleteButtonEnable)
                assertTrue(item.isDragHandleVisible)
                assertFalse(item.isConfirmButtonVisible)
                assertFalse(item.isDiscardButtonVisible)
            }

            vm.viewModelScope.cancel()
        }

    @Test
    fun `reorder sets pending favorite changes to new UI order`() =
        runTest {
            val favoriteRepo = makeFavoriteRepo()
            val appStateRepo = FakeEmptyAppStateRepository()
            val vm = newVm(favoriteRepo = favoriteRepo, appStateRepo = appStateRepo)

            // Seed [A, B, C]
            favoriteRepo.setFavoritesForNetwork(
                "mn-1",
                listOf(
                    Favorite("A", "A", 0, TripStep.Destination.DestinationPlace(Coordinates(0.0, 0.0), "A", null)),
                    Favorite("B", "B", 1, TripStep.Destination.DestinationPlace(Coordinates(0.0, 0.0), "B", null)),
                    Favorite("C", "C", 2, TripStep.Destination.DestinationPlace(Coordinates(0.0, 0.0), "C", null)),
                ),
            )
            advanceUntilIdle()

            // Move A (0) to 2 => [B, C, A]
            vm.onFavoriteListReorder(fromIndex = 0, toIndex = 2)
            advanceUntilIdle()

            // Pending must exist and reflect [B, C, A] with uiIndex 0,1,2
            assertTrue(HasPendingFavoriteChangesUseCase(appStateRepo)().first())
            val pending = appStateRepo.getPendingFavoriteChanges().first()
            assertNotNull(pending)
            assertEquals(listOf("B", "C", "A"), pending.map { it.id })
            assertEquals(listOf(0, 1, 2), pending.map { it.uiIndex })

            vm.viewModelScope.cancel()
        }

    @Test
    fun `confirm sets pending favorite changes from edited names`() =
        runTest {
            val favoriteRepo = makeFavoriteRepo()
            val appStateRepo = FakeEmptyAppStateRepository()
            val vm = newVm(favoriteRepo = favoriteRepo, appStateRepo = appStateRepo)

            // Seed [P, Q]
            favoriteRepo.setFavoritesForNetwork(
                "mn-1",
                listOf(
                    Favorite("P", "P", 0, TripStep.Destination.DestinationPlace(Coordinates(0.0, 0.0), "P", null)),
                    Favorite("Q", "Q", 1, TripStep.Destination.DestinationPlace(Coordinates(0.0, 0.0), "Q", null)),
                ),
            )
            advanceUntilIdle()

            // Edit Q's name, then confirm
            vm.onFavoriteEditClick("Q")
            vm.onFavoriteNameChange("Q", "Q2")
            advanceUntilIdle()

            vm.onFavoriteConfirmClick()
            advanceUntilIdle()

            assertTrue(HasPendingFavoriteChangesUseCase(appStateRepo)().first())
            val pending = appStateRepo.getPendingFavoriteChanges().first()
            assertNotNull(pending)
            val q2 = pending.first { it.id == "Q" }
            assertEquals("Q2", q2.displayName)
            // order unchanged -> uiIndex should still be [0,1]
            assertEquals(listOf(0, 1), pending.sortedBy { it.uiIndex }.map { it.uiIndex })

            vm.viewModelScope.cancel()
        }

    // ---- NEW BEHAVIOR: Add-to-Favorite from search results ----

    @Test
    fun `search result UI marks add-to-favorite visible when not already favorite`() =
        runTest {
            val repo = FakeEmptyLocationRepository()
            val vm = newVm(repo = repo)

            val r =
                SearchResult.Place(
                    id = "r-1",
                    coordinates = Coordinates(0.0, 0.0),
                    name = "Nice Place",
                    address = DomainAddress(houseNumber = "10", road = "Bike Rd"),
                )

            repo.enqueueSearchStates(
                SearchState.Success(
                    resultList = listOf(r),
                    isLoadingMore = false,
                ),
            )

            vm.setSearchText("nice")
            advanceUntilIdle()

            val ui =
                vm.uiState.value.searchResultList
                    .first() as SearchResultUiModel.Result
            // Since favorites list is empty, the add button should be visible
            assertTrue(ui.isAddToFavoriteButtonVisible)

            vm.viewModelScope.cancel()
        }

    @Test
    fun `onAddSearchResultToFavoriteClick hides the button and adds a favorite in current network`() =
        runTest {
            val favoriteRepo = makeFavoriteRepo()
            val repo = FakeEmptyLocationRepository()
            val vm = newVm(repo = repo, favoriteRepo = favoriteRepo)

            val r =
                SearchResult.Place(
                    id = "res-123",
                    coordinates = Coordinates(0.0, 0.0),
                    name = "Fav Me",
                    address = DomainAddress(houseNumber = "55", road = "Cycle Ave"),
                )

            repo.enqueueSearchStates(
                SearchState.Success(
                    resultList = listOf(r),
                    isLoadingMore = false,
                ),
            )

            // Trigger search to show result
            vm.setSearchText("fav")
            advanceUntilIdle()

            // Click add-to-favorite on that result
            vm.onAddSearchResultToFavoriteClick("res-123")
            advanceUntilIdle()

            // UI button hidden for that item
            val ui =
                vm.uiState.value.searchResultList
                    .first() as SearchResultUiModel.Result
            assertFalse(ui.isAddToFavoriteButtonVisible)

            // Favorite should be added to current network (mn-1 by default)
            val added = GetFavoriteListFlowUseCase(favoriteRepo)("mn-1").first()
            assertEquals(1, added.size)
            assertEquals("Fav Me", added.first().displayName)

            vm.viewModelScope.cancel()
        }
}
