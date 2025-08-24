/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 07, 2025 by nackko.
 */

package city.ludos.findmybikes.core.mobility.data.repository

import city.ludos.findmybikes.core.domain.MobilityNetworkException
import city.ludos.findmybikes.core.mobility.domain.entity.Station
import city.ludos.findmybikes.fake.core.mobility.domain.entity.dummyMobilityNetworkDetailsList
import city.ludos.findmybikes.fake.core.mobility.domain.entity.dummyMobilityNetworkMultipleStations
import city.ludos.findmybikes.fake.core.mobility.domain.entity.dummyMobilityNetworkSingleStation
import city.ludos.findmybikes.fake.mobility.data.datasource.FakeFailureRemoteMobilityDataSource
import city.ludos.findmybikes.fake.mobility.data.datasource.FakeInMemoryLocalMobilityDataSource
import city.ludos.findmybikes.fake.mobility.data.datasource.FakeSuccessRemoteMobilityDataSource
import city.ludos.findmybikes.fake.mobility.data.datasource.FakeThrowingRemoteMobilityDataSource
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class MobilityRepositoryTest {
    private val testNetworkId = "bixi-montreal"

    @Test
    fun `refresh with allowLocalData=true emits local when present (no remote, no local writes)`() =
        runTest {
            // Local has data
            val localStations: List<Station> = dummyMobilityNetworkMultipleStations().stationList
            val local =
                FakeInMemoryLocalMobilityDataSource(
                    initialStationsByNetwork = mapOf(testNetworkId to localStations),
                )
            // Remote has different data to detect any unwanted remote usage
            val remoteStations: List<Station> = dummyMobilityNetworkSingleStation().stationList
            val remote =
                FakeSuccessRemoteMobilityDataSource(
                    stationList = remoteStations,
                    networkDetailsList = dummyMobilityNetworkDetailsList(),
                )

            val repo = MobilityRepository(remoteDataSource = remote, localDataSource = local)

            repo.refreshMobilityNetworkStationList(allowLocalData = true, mobilityNetworkId = testNetworkId)
            val result = repo.currentMobilityNetworkStationListFlow.first()

            assertTrue(result.isSuccess)
            assertEquals(localStations, result.getOrNull())
            // No cache writes expected
            assertTrue(local.markedStationsForNetworks.isEmpty())
            assertTrue(local.upsertedStationsByNetwork.isEmpty())
            assertTrue(local.deletedStationsForNetworks.isEmpty())
        }

    @Test
    fun `refresh with allowLocalData=true and empty local fetches remote AND persists, then emits remote`() =
        runTest {
            val remoteStations: List<Station> = dummyMobilityNetworkMultipleStations().stationList
            val local = FakeInMemoryLocalMobilityDataSource()
            val remote =
                FakeSuccessRemoteMobilityDataSource(
                    stationList = remoteStations,
                    networkDetailsList = dummyMobilityNetworkDetailsList(),
                )

            val repo = MobilityRepository(remoteDataSource = remote, localDataSource = local)

            repo.refreshMobilityNetworkStationList(allowLocalData = true, mobilityNetworkId = testNetworkId)
            val result = repo.currentMobilityNetworkStationListFlow.first()

            assertTrue(result.isSuccess)
            assertEquals(remoteStations, result.getOrNull())

            // Cache writes expected
            assertEquals(listOf(testNetworkId), local.markedStationsForNetworks)
            assertEquals(remoteStations, local.upsertedStationsByNetwork[testNetworkId])
            assertEquals(listOf(testNetworkId), local.deletedStationsForNetworks)
        }

    @Test
    fun `refresh with allowLocalData=false fetches remote AND persists, then emits remote (desired behavior)`() =
        runTest {
            val remoteStations: List<Station> = dummyMobilityNetworkSingleStation().stationList
            val local = FakeInMemoryLocalMobilityDataSource()
            val remote =
                FakeSuccessRemoteMobilityDataSource(
                    stationList = remoteStations,
                    networkDetailsList = dummyMobilityNetworkDetailsList(),
                )

            val repo = MobilityRepository(remoteDataSource = remote, localDataSource = local)

            repo.refreshMobilityNetworkStationList(allowLocalData = false, mobilityNetworkId = testNetworkId)
            val result = repo.currentMobilityNetworkStationListFlow.first()

            assertTrue(result.isSuccess)
            assertEquals(remoteStations, result.getOrNull())

            // Per your note, production should PERSIST even when local is disallowed.
            // These assertions will FAIL until the bug is fixed in production.
            assertEquals(listOf(testNetworkId), local.markedStationsForNetworks)
            assertEquals(remoteStations, local.upsertedStationsByNetwork[testNetworkId])
            assertEquals(listOf(testNetworkId), local.deletedStationsForNetworks)
        }

    @Test
    fun `refresh publishes failure when mobilityNetworkId is null`() =
        runTest {
            val local = FakeInMemoryLocalMobilityDataSource()
            val remote =
                FakeSuccessRemoteMobilityDataSource(
                    stationList = dummyMobilityNetworkSingleStation().stationList,
                    networkDetailsList = dummyMobilityNetworkDetailsList(),
                )
            val repo = MobilityRepository(remoteDataSource = remote, localDataSource = local)

            repo.refreshMobilityNetworkStationList(allowLocalData = true, mobilityNetworkId = null)
            val result = repo.currentMobilityNetworkStationListFlow.first()

            assertTrue(result.isFailure)
            assertTrue(result.exceptionOrNull() is MobilityNetworkException.NullId)
        }

    @Test
    fun `refresh publishes failure on remote failure`() =
        runTest {
            val error = RuntimeException("network down")
            val local = FakeInMemoryLocalMobilityDataSource()
            val remote = FakeFailureRemoteMobilityDataSource(error)
            val repo = MobilityRepository(remoteDataSource = remote, localDataSource = local)

            repo.refreshMobilityNetworkStationList(allowLocalData = true, mobilityNetworkId = testNetworkId)
            val result = repo.currentMobilityNetworkStationListFlow.first()

            assertTrue(result.isFailure)
            assertEquals(error, result.exceptionOrNull())
        }

    @Test
    fun `refresh wraps thrown exception as failure`() =
        runTest {
            val error = IllegalStateException("boom!")
            val local = FakeInMemoryLocalMobilityDataSource()
            val remote = FakeThrowingRemoteMobilityDataSource(error)
            val repo = MobilityRepository(remoteDataSource = remote, localDataSource = local)

            repo.refreshMobilityNetworkStationList(allowLocalData = true, mobilityNetworkId = testNetworkId)
            val result = repo.currentMobilityNetworkStationListFlow.first()

            assertTrue(result.isFailure)
            assertEquals(error, result.exceptionOrNull())
        }

    // --- Mobility network list ---

    @Test
    fun `getMobilityNetworkList returns local when present (no remote, no local writes)`() =
        runTest {
            val localList = dummyMobilityNetworkDetailsList()
            val local = FakeInMemoryLocalMobilityDataSource(initialNetworkList = localList)
            val remote =
                FakeSuccessRemoteMobilityDataSource(
                    stationList = dummyMobilityNetworkSingleStation().stationList,
                    networkDetailsList = listOf(), // different to detect misuse
                )
            val repo = MobilityRepository(remoteDataSource = remote, localDataSource = local)

            val result = repo.getMobilityNetworkList(allowLocalData = true)

            assertTrue(result.isSuccess)
            assertEquals(localList, result.getOrNull())
            // No cache writes expected
            assertEquals(0, local.markAllNetworksCalledCount)
            assertEquals(0, local.deleteUntouchedNetworksCalledCount)
            assertEquals(null, local.upsertedNetworkList)
        }

    @Test
    fun `getMobilityNetworkList with allowLocalData=true and empty local fetches remote, persists, and returns remote`() =
        runTest {
            val remoteList = dummyMobilityNetworkDetailsList()
            val local = FakeInMemoryLocalMobilityDataSource()
            val remote =
                FakeSuccessRemoteMobilityDataSource(
                    stationList = dummyMobilityNetworkSingleStation().stationList,
                    networkDetailsList = remoteList,
                )
            val repo = MobilityRepository(remoteDataSource = remote, localDataSource = local)

            val result = repo.getMobilityNetworkList(allowLocalData = true)

            assertTrue(result.isSuccess)
            assertEquals(remoteList, result.getOrNull())
            // Cache writes expected (via fetchAndCache)
            assertEquals(1, local.markAllNetworksCalledCount)
            assertEquals(remoteList, local.upsertedNetworkList)
            assertEquals(1, local.deleteUntouchedNetworksCalledCount)
        }

    @Test
    fun `getMobilityNetworkList with allowLocalData=false fetches remote, persists, and returns remote`() =
        runTest {
            val remoteList = dummyMobilityNetworkDetailsList()
            val local = FakeInMemoryLocalMobilityDataSource()
            val remote =
                FakeSuccessRemoteMobilityDataSource(
                    stationList = dummyMobilityNetworkSingleStation().stationList,
                    networkDetailsList = remoteList,
                )
            val repo = MobilityRepository(remoteDataSource = remote, localDataSource = local)

            val result = repo.getMobilityNetworkList(allowLocalData = false)

            assertTrue(result.isSuccess)
            assertEquals(remoteList, result.getOrNull())
            // Cache writes expected (via fetchAndCache)
            assertEquals(1, local.markAllNetworksCalledCount)
            assertEquals(remoteList, local.upsertedNetworkList)
            assertEquals(1, local.deleteUntouchedNetworksCalledCount)
        }
}
