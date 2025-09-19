/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 07, 2025 by nackko.
 */

package city.ludos.findmybikes.core.mobility.data.repository

import city.ludos.findmybikes.core.mobility.domain.entity.Station
import city.ludos.findmybikes.core.mobility.domain.repository.DataSource
import city.ludos.findmybikes.fake.core.mobility.domain.entity.dummyMobilityNetworkDetailsList
import city.ludos.findmybikes.fake.core.mobility.domain.entity.dummyMobilityNetworkMultipleStations
import city.ludos.findmybikes.fake.core.mobility.domain.entity.dummyMobilityNetworkSingleStation
import city.ludos.findmybikes.fake.mobility.data.datasource.FakeFailureRemoteMobilityDataSource
import city.ludos.findmybikes.fake.mobility.data.datasource.FakeInMemoryLocalMobilityDataSource
import city.ludos.findmybikes.fake.mobility.data.datasource.FakeSuccessRemoteMobilityDataSource
import city.ludos.findmybikes.fake.mobility.data.datasource.FakeThrowingRemoteMobilityDataSource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class MobilityRepositoryTest {
    private val testNetworkId = "bixi-montreal"

    @Test
    fun `refreshCurrent with allowLocalData=true emits local when present and returns LOCAL (no remote, no local writes)`() =
        runTest {
            val dispatcher = StandardTestDispatcher(testScheduler)
            Dispatchers.setMain(dispatcher)
            try {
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
                repo.setCurrentMobilityNetworkId(testNetworkId)
                advanceUntilIdle()

                val origin = repo.refreshCurrentMobilityNetworkStationList(allowLocalData = true)
                val result = repo.currentMobilityNetworkStationListFlow.first()

                assertTrue(origin.isSuccess)
                assertEquals(DataSource.LOCAL, origin.getOrNull())

                assertEquals(localStations, result)

                assertTrue(local.markedStationsForNetworks.isEmpty())
                assertTrue(local.upsertedStationsByNetwork.isEmpty())
                assertTrue(local.deletedStationsForNetworks.isEmpty())
            } finally {
                Dispatchers.resetMain()
            }
        }

    @Test
    fun `refreshCurrent with allowLocalData=true and empty local fetches remote, persists, emits remote, returns REMOTE`() =
        runTest {
            val dispatcher = StandardTestDispatcher(testScheduler)
            Dispatchers.setMain(dispatcher)
            try {
                val remoteStations: List<Station> = dummyMobilityNetworkMultipleStations().stationList
                val local = FakeInMemoryLocalMobilityDataSource()
                val remote =
                    FakeSuccessRemoteMobilityDataSource(
                        stationList = remoteStations,
                        networkDetailsList = dummyMobilityNetworkDetailsList(),
                    )

                val repo = MobilityRepository(remoteDataSource = remote, localDataSource = local)
                repo.setCurrentMobilityNetworkId(testNetworkId)
                advanceUntilIdle()

                val origin = repo.refreshCurrentMobilityNetworkStationList(allowLocalData = true)
                val result = repo.currentMobilityNetworkStationListFlow.first()

                assertTrue(origin.isSuccess)
                assertEquals(DataSource.REMOTE, origin.getOrNull())

                assertEquals(remoteStations, result)

                assertEquals(listOf(testNetworkId), local.markedStationsForNetworks)
                assertEquals(remoteStations, local.upsertedStationsByNetwork[testNetworkId])
                assertEquals(listOf(testNetworkId), local.deletedStationsForNetworks)
            } finally {
                Dispatchers.resetMain()
            }
        }

    @Test
    fun `refreshCurrent with allowLocalData=false fetches remote, persists, emits remote, returns REMOTE`() =
        runTest {
            val dispatcher = StandardTestDispatcher(testScheduler)
            Dispatchers.setMain(dispatcher)
            try {
                val remoteStations: List<Station> = dummyMobilityNetworkSingleStation().stationList
                val local = FakeInMemoryLocalMobilityDataSource()
                val remote =
                    FakeSuccessRemoteMobilityDataSource(
                        stationList = remoteStations,
                        networkDetailsList = dummyMobilityNetworkDetailsList(),
                    )

                val repo = MobilityRepository(remoteDataSource = remote, localDataSource = local)
                repo.setCurrentMobilityNetworkId(testNetworkId)
                advanceUntilIdle()

                val origin = repo.refreshCurrentMobilityNetworkStationList(allowLocalData = false)
                val result = repo.currentMobilityNetworkStationListFlow.first()

                assertTrue(origin.isSuccess)
                assertEquals(DataSource.REMOTE, origin.getOrNull())

                assertEquals(remoteStations, result)

                assertEquals(listOf(testNetworkId), local.markedStationsForNetworks)
                assertEquals(remoteStations, local.upsertedStationsByNetwork[testNetworkId])
                assertEquals(listOf(testNetworkId), local.deletedStationsForNetworks)
            } finally {
                Dispatchers.resetMain()
            }
        }

    @Test
    fun `refreshCurrent returns failure on remote failure and does not change local-derived flow`() =
        runTest {
            val dispatcher = StandardTestDispatcher(testScheduler)
            Dispatchers.setMain(dispatcher)
            try {
                val error = RuntimeException("network down")
                val local = FakeInMemoryLocalMobilityDataSource() // empty -> flow should remain empty on failure
                val remote = FakeFailureRemoteMobilityDataSource(error)
                val repo = MobilityRepository(remoteDataSource = remote, localDataSource = local)
                repo.setCurrentMobilityNetworkId(testNetworkId)
                advanceUntilIdle()

                val origin = repo.refreshCurrentMobilityNetworkStationList(allowLocalData = true)
                val flowResult = repo.currentMobilityNetworkStationListFlow.first()

                assertTrue(origin.isFailure)
                assertEquals(error, origin.exceptionOrNull())

                // With new API, flow is a plain List<Station>; it should remain whatever local has (empty here).
                assertTrue(flowResult.isEmpty())
            } finally {
                Dispatchers.resetMain()
            }
        }

    @Test
    fun `refreshCurrent wraps thrown exception as failure and does not change local-derived flow`() =
        runTest {
            val dispatcher = StandardTestDispatcher(testScheduler)
            Dispatchers.setMain(dispatcher)
            try {
                val error = IllegalStateException("boom!")
                val local = FakeInMemoryLocalMobilityDataSource() // empty -> stays empty on failure
                val remote = FakeThrowingRemoteMobilityDataSource(error)
                val repo = MobilityRepository(remoteDataSource = remote, localDataSource = local)
                repo.setCurrentMobilityNetworkId(testNetworkId)
                advanceUntilIdle()

                val origin = repo.refreshCurrentMobilityNetworkStationList(allowLocalData = true)
                val flowResult = repo.currentMobilityNetworkStationListFlow.first()

                assertTrue(origin.isFailure)
                assertEquals(error, origin.exceptionOrNull())
                assertTrue(flowResult.isEmpty())
            } finally {
                Dispatchers.resetMain()
            }
        }

    @Test
    fun `getMobilityNetworkList returns local when present (no remote, no local writes)`() =
        runTest {
            val dispatcher = StandardTestDispatcher(testScheduler)
            Dispatchers.setMain(dispatcher)
            try {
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
            } finally {
                Dispatchers.resetMain()
            }
        }

    @Test
    fun `getMobilityNetworkList with allowLocalData=true and empty local fetches remote, persists, and returns remote`() =
        runTest {
            val dispatcher = StandardTestDispatcher(testScheduler)
            Dispatchers.setMain(dispatcher)
            try {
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
            } finally {
                Dispatchers.resetMain()
            }
        }

    @Test
    fun `getMobilityNetworkList with allowLocalData=false fetches remote, persists, and returns remote`() =
        runTest {
            val dispatcher = StandardTestDispatcher(testScheduler)
            Dispatchers.setMain(dispatcher)
            try {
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
            } finally {
                Dispatchers.resetMain()
            }
        }
}
