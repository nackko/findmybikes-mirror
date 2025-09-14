/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025
 *
 * Created on September 14, 2025 by nackko.
 */

package city.ludos.findmybikes.core.favorite.domain.usecase

import city.ludos.findmybikes.core.domain.favorite.entity.Favorite
import city.ludos.findmybikes.core.domain.location.entity.Coordinates
import city.ludos.findmybikes.core.location.domain.entity.TripStep
import city.ludos.findmybikes.core.mobility.domain.entity.MobilityNetworkDetails
import city.ludos.findmybikes.core.mobility.domain.usecase.GetCurrentMobilityNetworkDetailsFlowUseCase
import city.ludos.findmybikes.fake.core.appstate.data.repository.FakeEmptyAppStateRepository
import city.ludos.findmybikes.fake.core.favorite.data.repository.FakeFavoriteRepository
import city.ludos.findmybikes.fake.core.mobility.data.repository.FakeSuccessMobilityRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.time.ExperimentalTime

@OptIn(ExperimentalCoroutinesApi::class, ExperimentalTime::class)
class SavePendingFavoriteChangesUseCaseTest {
    // region helpers

    private fun place(name: String) =
        TripStep.Destination.DestinationPlace(
            coordinates = Coordinates(0.0, 0.0),
            name = name,
            address = null,
        )

    private fun favorite(
        id: String,
        name: String,
        uiIndex: Int,
    ) = Favorite(
        id = id,
        displayName = name,
        uiIndex = uiIndex,
        destination = place(name),
    )

    private fun newSutWithNetwork(
        networkId: String?,
    ): Triple<SavePendingFavoriteChangesUseCase, FakeFavoriteRepository, FakeEmptyAppStateRepository> {
        val mobilityRepo =
            FakeSuccessMobilityRepository(
                stationList = emptyList(),
                initialMobilityNetworkDetails =
                    networkId?.let {
                        MobilityNetworkDetails(
                            id = it,
                            name = "Net",
                            location = Coordinates(0.0, 0.0),
                            city = "X",
                            country = "Y",
                        )
                    },
            )
        val favRepo =
            FakeFavoriteRepository(
                toFavorite = { dest ->
                    // not used by these tests (we seed lists directly), but required ctor
                    Favorite(
                        id = "auto-${dest.name}",
                        displayName = dest.name,
                        uiIndex = 0,
                        destination = dest,
                    )
                },
            )
        val appStateRepo = FakeEmptyAppStateRepository()

        val sut =
            SavePendingFavoriteChangesUseCase(
                repository = favRepo,
                getFavoriteListFlowUseCase = GetFavoriteListFlowUseCase(favRepo),
                getPendingFavoriteChangesUseCase = GetPendingFavoriteChangesUseCase(appStateRepo),
                getCurrentMobilityNetworkDetailsFlowUseCase = GetCurrentMobilityNetworkDetailsFlowUseCase(mobilityRepo),
            )

        return Triple(sut, favRepo, appStateRepo)
    }

    // endregion

    @Test
    fun `deletes favorites missing from pending list`() =
        runTest {
            val (sut, favRepo, appState) = newSutWithNetwork(networkId = "mn-1")

            // current: [A, B]
            val a = favorite(id = "A", name = "Home", uiIndex = 0)
            val b = favorite(id = "B", name = "Work", uiIndex = 1)
            favRepo.setFavoritesForNetwork("mn-1", listOf(a, b))

            // pending: [A] (B omitted -> should be deleted)
            appState.setPendingFavoriteChanges(listOf(a.copy()))

            // act
            sut()

            // assert
            val final = favRepo.getFavoriteList("mn-1").first()
            assertEquals(listOf("A"), final.map { it.id })
            assertEquals("Home", final.first().displayName)
            assertEquals(0, final.first().uiIndex)
        }

    @Test
    fun `updates display name when it changed`() =
        runTest {
            val (sut, favRepo, appState) = newSutWithNetwork(networkId = "mn-1")

            val x = favorite(id = "X", name = "Home", uiIndex = 0)
            favRepo.setFavoritesForNetwork("mn-1", listOf(x))

            // pending: same id, new displayName
            val xUpdated = x.copy(displayName = "Casa")
            appState.setPendingFavoriteChanges(listOf(xUpdated))

            sut()

            val final = favRepo.getFavoriteList("mn-1").first()
            assertEquals(1, final.size)
            assertEquals("X", final.first().id)
            assertEquals("Casa", final.first().displayName)
            assertEquals(0, final.first().uiIndex) // unchanged
        }

    @Test
    fun `updates uiIndex for reorder`() =
        runTest {
            val (sut, favRepo, appState) = newSutWithNetwork(networkId = "mn-1")

            val a = favorite("A", "A", 0)
            val b = favorite("B", "B", 1)
            val c = favorite("C", "C", 2)
            favRepo.setFavoritesForNetwork("mn-1", listOf(a, b, c))

            // pending new order indices: B(0), C(1), A(2)
            val pend =
                listOf(
                    b.copy(uiIndex = 0),
                    c.copy(uiIndex = 1),
                    a.copy(uiIndex = 2),
                )
            appState.setPendingFavoriteChanges(pend)

            sut()

            val final = favRepo.getFavoriteList("mn-1").first().associateBy { it.id }
            assertEquals(0, final.getValue("B").uiIndex)
            assertEquals(1, final.getValue("C").uiIndex)
            assertEquals(2, final.getValue("A").uiIndex)
            // Note: repository stores list order separately; we validate indices, not list position.
        }

    @Test
    fun `no current mobility network details leads to no changes applied`() =
        runTest {
            val (sut, favRepo, appState) = newSutWithNetwork(networkId = null)

            val a = favorite("A", "Home", 0)
            val b = favorite("B", "Work", 1)
            favRepo.setFavoritesForNetwork("mn-1", listOf(a, b))

            // pending would normally delete B and rename A — but MN is null, so nothing should happen
            appState.setPendingFavoriteChanges(listOf(a.copy(displayName = "Casa")))

            sut()

            val final = favRepo.getFavoriteList("mn-1").first()
            assertEquals(listOf("A", "B"), final.map { it.id })
            assertEquals("Home", final.first { it.id == "A" }.displayName)
        }

    @Test
    fun `unchanged pending list results in no state difference`() =
        runTest {
            val (sut, favRepo, appState) = newSutWithNetwork(networkId = "mn-1")

            val a = favorite("A", "Home", 0)
            val b = favorite("B", "Work", 1)
            favRepo.setFavoritesForNetwork("mn-1", listOf(a, b))

            // pending is identical
            appState.setPendingFavoriteChanges(listOf(a.copy(), b.copy()))

            sut()

            val final = favRepo.getFavoriteList("mn-1").first()
            assertEquals(listOf("A", "B"), final.map { it.id })
            assertEquals("Home", final.first { it.id == "A" }.displayName)
            assertEquals(0, final.first { it.id == "A" }.uiIndex)
            assertEquals("Work", final.first { it.id == "B" }.displayName)
            assertEquals(1, final.first { it.id == "B" }.uiIndex)
        }

    @Test
    fun `pending includes a new favorite id not in current leads to no add performed`() =
        runTest {
            val (sut, favRepo, appState) = newSutWithNetwork(networkId = "mn-1")

            val a = favorite("A", "Home", 0)
            favRepo.setFavoritesForNetwork("mn-1", listOf(a))

            // pending includes unknown C (should NOT be added by SavePendingFavoriteChangesUseCase)
            val c = favorite("C", "Gym", 1)
            appState.setPendingFavoriteChanges(listOf(a.copy(), c))

            sut()

            val final = favRepo.getFavoriteList("mn-1").first()
            assertEquals(listOf("A"), final.map { it.id })
        }
}
