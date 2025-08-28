/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 07, 2025 by nackko.
 */

package city.ludos.findmybikes.core.mobility.data.repository

import city.ludos.findmybikes.core.domain.MobilityNetworkException
import city.ludos.findmybikes.core.mobility.domain.entity.Station
import city.ludos.findmybikes.core.mobility.domain.repository.DataSource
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
    fun `refresh with allowLocalData=true emits local when present and returns LOCAL (no remote, no local writes)`() =
        runTest {
            val localStations: List<Station> = dummyMobilityNetworkMultipleStations().stationList
            val local =
                FakeInMemoryLocalMobilityDataSource(
                    initialStationsByNetwork = mapOf(testNetworkId to localStations),
                )
            val remoteStations: List<Station> = dummyMobilityNetworkSingleStation().stationList
            val remote =
                FakeSuccessRemoteMobilityDataSource(
                    stationList = remoteStations,
                    networkDetailsList = dummyMobilityNetworkDetailsList(),
                )

            val repo = MobilityRepository(remoteDataSource = remote, localDataSource = local)

            val origin = repo.refreshMobilityNetworkStationList(allowLocalData = true, mobilityNetworkId = testNetworkId)
            val result = repo.currentMobilityNetworkStationListFlow.first()

            assertTrue(origin.isSuccess)
            assertEquals(DataSource.LOCAL, origin.getOrNull())

            assertTrue(result.isSuccess)
            assertEquals(localStations, result.getOrNull())

            assertTrue(local.markedStationsForNetworks.isEmpty())
            assertTrue(local.upsertedStationsByNetwork.isEmpty())
            assertTrue(local.deletedStationsForNetworks.isEmpty())
        }

    @Test
    fun `refresh with allowLocalData=true and empty local fetches remote, persists, emits remote, returns REMOTE`() =
        runTest {
            val remoteStations: List<Station> = dummyMobilityNetworkMultipleStations().stationList
            val local = FakeInMemoryLocalMobilityDataSource()
            val remote =
                FakeSuccessRemoteMobilityDataSource(
                    stationList = remoteStations,
                    networkDetailsList = dummyMobilityNetworkDetailsList(),
                )

            val repo = MobilityRepository(remoteDataSource = remote, localDataSource = local)

            val origin = repo.refreshMobilityNetworkStationList(allowLocalData = true, mobilityNetworkId = testNetworkId)
            val result = repo.currentMobilityNetworkStationListFlow.first()

            assertTrue(origin.isSuccess)
            assertEquals(DataSource.REMOTE, origin.getOrNull())

            assertTrue(result.isSuccess)
            assertEquals(remoteStations, result.getOrNull())

            assertEquals(listOf(testNetworkId), local.markedStationsForNetworks)
            assertEquals(remoteStations, local.upsertedStationsByNetwork[testNetworkId])
            assertEquals(listOf(testNetworkId), local.deletedStationsForNetworks)
        }

    @Test
    fun `refresh with allowLocalData=false fetches remote, persists, emits remote, returns REMOTE`() =
        runTest {
            val remoteStations: List<Station> = dummyMobilityNetworkSingleStation().stationList
            val local = FakeInMemoryLocalMobilityDataSource()
            val remote =
                FakeSuccessRemoteMobilityDataSource(
                    stationList = remoteStations,
                    networkDetailsList = dummyMobilityNetworkDetailsList(),
                )

            val repo = MobilityRepository(remoteDataSource = remote, localDataSource = local)

            val origin = repo.refreshMobilityNetworkStationList(allowLocalData = false, mobilityNetworkId = testNetworkId)
            val result = repo.currentMobilityNetworkStationListFlow.first()

            assertTrue(origin.isSuccess)
            assertEquals(DataSource.REMOTE, origin.getOrNull())

            assertTrue(result.isSuccess)
            assertEquals(remoteStations, result.getOrNull())

            assertEquals(listOf(testNetworkId), local.markedStationsForNetworks)
            assertEquals(remoteStations, local.upsertedStationsByNetwork[testNetworkId])
            assertEquals(listOf(testNetworkId), local.deletedStationsForNetworks)
        }

    @Test
    fun `refresh returns failure when mobilityNetworkId is null and does not change flow`() =
        runTest {
            val local = FakeInMemoryLocalMobilityDataSource()
            val remote =
                FakeSuccessRemoteMobilityDataSource(
                    stationList = dummyMobilityNetworkSingleStation().stationList,
                    networkDetailsList = dummyMobilityNetworkDetailsList(),
                )
            val repo = MobilityRepository(remoteDataSource = remote, localDataSource = local)

            val origin = repo.refreshMobilityNetworkStationList(allowLocalData = true, mobilityNetworkId = null)
            val flowResult = repo.currentMobilityNetworkStationListFlow.first()

            assertTrue(origin.isFailure)
            assertTrue(origin.exceptionOrNull() is MobilityNetworkException.NullId)

            assertTrue(flowResult.isFailure)
            assertEquals(MobilityNetworkException.NotLoaded, flowResult.exceptionOrNull())
        }

    @Test
    fun `refresh returns failure on remote failure and does not change flow`() =
        runTest {
            val error = RuntimeException("network down")
            val local = FakeInMemoryLocalMobilityDataSource()
            val remote = FakeFailureRemoteMobilityDataSource(error)
            val repo = MobilityRepository(remoteDataSource = remote, localDataSource = local)

            val origin = repo.refreshMobilityNetworkStationList(allowLocalData = true, mobilityNetworkId = testNetworkId)
            val flowResult = repo.currentMobilityNetworkStationListFlow.first()

            assertTrue(origin.isFailure)
            assertEquals(error, origin.exceptionOrNull())

            assertTrue(flowResult.isFailure)
            assertEquals(MobilityNetworkException.NotLoaded, flowResult.exceptionOrNull())
        }

    @Test
    fun `refresh wraps thrown exception as failure and does not change flow`() =
        runTest {
            val error = IllegalStateException("boom!")
            val local = FakeInMemoryLocalMobilityDataSource()
            val remote = FakeThrowingRemoteMobilityDataSource(error)
            val repo = MobilityRepository(remoteDataSource = remote, localDataSource = local)

            val origin = repo.refreshMobilityNetworkStationList(allowLocalData = true, mobilityNetworkId = testNetworkId)
            val flowResult = repo.currentMobilityNetworkStationListFlow.first()

            assertTrue(origin.isFailure)
            assertEquals(error, origin.exceptionOrNull())

            assertTrue(flowResult.isFailure)
            assertEquals(MobilityNetworkException.NotLoaded, flowResult.exceptionOrNull())
        }

    @Test
    fun `getMobilityNetworkList returns local when present (no remote, no local writes)`() =
        runTest {
            val localList = dummyMobilityNetworkDetailsList()
            val local = FakeInMemoryLocalMobilityDataSource(initialNetworkList = localList)
            val remote =
                FakeSuccessRemoteMobilityDataSource(
                    stationList = dummyMobilityNetworkSingleStation().stationList,
                    networkDetailsList = listOf(),
                )
            val repo = MobilityRepository(remoteDataSource = remote, localDataSource = local)

            val result = repo.getMobilityNetworkList(allowLocalData = true)

            assertTrue(result.isSuccess)
            assertEquals(localList, result.getOrNull())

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

            assertEquals(1, local.markAllNetworksCalledCount)
            assertEquals(remoteList, local.upsertedNetworkList)
            assertEquals(1, local.deleteUntouchedNetworksCalledCount)
        }
}
