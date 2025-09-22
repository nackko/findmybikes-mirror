/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 28, 2025 by nackko.
 */

package city.ludos.findmybikes.core.location.data.repository

import app.cash.turbine.test
import city.ludos.findmybikes.core.domain.MobilityNetworkException
import city.ludos.findmybikes.core.domain.location.entity.Coordinates
import city.ludos.findmybikes.core.domain.location.entity.SearchResult
import city.ludos.findmybikes.core.location.data.datasource.LocalSearchLocationDataSourceInterface
import city.ludos.findmybikes.core.location.data.datasource.UserLocationDataSource
import city.ludos.findmybikes.core.location.domain.entity.SearchState
import city.ludos.findmybikes.core.mobility.domain.entity.Station
import city.ludos.findmybikes.data.remote.osmnominatim.dto.toDomain
import city.ludos.findmybikes.fake.core.location.data.datasource.FakeRemoteSearchLocationDataSource
import city.ludos.findmybikes.fake.core.location.data.datasource.FakeUserLocationDataSource
import city.ludos.findmybikes.fake.data.remote.nominatim.dto.dummySearchResponseDto
import city.ludos.findmybikes.fake.data.remote.nominatim.dto.dummySearchResultAddressDto
import city.ludos.findmybikes.fake.data.remote.nominatim.dto.dummySearchResultLocationDto
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertTrue
import kotlin.test.fail
import city.ludos.findmybikes.core.domain.location.entity.Address as DomainAddress

private const val MN_ID = "mn-1"
private val MN_COORDS = Coordinates(45.5017, -73.5673)

/** Local DS stub: always empty → no local hits. */
private class EmptyLocalSearchLocationDataSource : LocalSearchLocationDataSourceInterface {
    override suspend fun searchStationByNameContains(
        networkId: String,
        query: String,
    ): List<city.ludos.findmybikes.core.mobility.domain.entity.Station> = emptyList()
}

@OptIn(ExperimentalCoroutinesApi::class)
class LocationRepositorySearchTest {
    private val userDs: UserLocationDataSource = FakeUserLocationDataSource(emptyFlow())
    private val localDs: LocalSearchLocationDataSourceInterface = EmptyLocalSearchLocationDataSource()

    @Test
    fun `searchStateFlow emits Idle before any search`() =
        runTest {
            val remoteDs = FakeRemoteSearchLocationDataSource()
            val repo =
                LocationRepository(
                    userLocationDataSource = userDs,
                    remoteSearchLocationDataSource = remoteDs,
                    localSearchLocationDataSourceInterface = localDs,
                    scope = this,
                )

            repo.searchStateFlow.test {
                assertIs<SearchState.Idle>(awaitItem())
                cancelAndConsumeRemainingEvents()
            }
        }

    @Test
    fun `null mobilityNetworkId emits Error(NullId)`() =
        runTest {
            val remoteDs = FakeRemoteSearchLocationDataSource()
            val repo =
                LocationRepository(
                    userLocationDataSource = userDs,
                    remoteSearchLocationDataSource = remoteDs,
                    localSearchLocationDataSourceInterface = localDs,
                    scope = this,
                )

            repo.submitSearchQuery(null, MN_COORDS, "x").test {
                // First emission is still Loading
                assertIs<SearchState.Loading>(awaitItem())

                // Now the repository reports a validation failure as an Error with NullId
                val second = awaitItem()
                assertIs<SearchState.Error>(second)
                assertIs<MobilityNetworkException.NullId>(second.exception)

                // Don't wait for completion (shared/replayed flow)
                cancelAndIgnoreRemainingEvents()
            }
        }

    @Test
    fun `remote non-empty and local empty → Success with mapped results`() =
        runTest {
            val dto =
                dummySearchResultLocationDto(
                    lat = "45.0",
                    lon = "-73.0",
                    name = "Test Place",
                    address =
                        dummySearchResultAddressDto(
                            houseNumber = "123",
                            road = "Main St",
                            city = "Ville",
                            country = "Pays",
                        ),
                )
            val remoteDs =
                FakeRemoteSearchLocationDataSource { query, center ->
                    assertEquals("foo", query, "Query must be forwarded")
                    assertEquals(MN_COORDS, center, "narrowingCircleCenter must be forwarded")
                    dummySearchResponseDto(dto).map { it.toDomain() }
                }
            val repo =
                LocationRepository(
                    userLocationDataSource = userDs,
                    remoteSearchLocationDataSource = remoteDs,
                    localSearchLocationDataSourceInterface = localDs,
                    scope = this,
                )

            repo.submitSearchQuery(MN_ID, MN_COORDS, "foo").test {
                // 1) Initial UI state
                assertIs<SearchState.Loading>(awaitItem())

                // 2) Some repos emit an intermediate Success(empty) (local cache) before the remote result.
                //    Consume until we get a non-empty Success.
                val nonEmpty =
                    buildList {
                        var got: SearchState.Success? = null
                        while (got == null) {
                            when (val next = awaitItem()) {
                                is SearchState.Success ->
                                    if (next.resultList.isNotEmpty()) {
                                        got = next
                                    } // else keep looping
                                else -> { /* no op */ }
                            }
                        }
                        addAll(got!!.resultList)
                    }

                val sr = nonEmpty.singleOrNull() ?: fail("Expected exactly one result after remote mapping")
                when (sr) {
                    is SearchResult.Place -> {
                        assertEquals(Coordinates(45.0, -73.0), sr.coordinates)
                        assertEquals("Test Place", sr.name)
                        assertEquals(
                            DomainAddress(houseNumber = "123", road = "Main St", city = "Ville", country = "Pays"),
                            sr.address,
                        )
                    }
                    else -> fail("Expected a SearchResult.Place")
                }

                // Shared/replayed flows may not complete; stop here.
                cancelAndIgnoreRemainingEvents()
            }
        }

    @Test
    fun `remote empty and local empty → Success with empty list`() =
        runTest {
            val remoteDs = FakeRemoteSearchLocationDataSource { _, _ -> emptyList() }
            val repo =
                LocationRepository(
                    userLocationDataSource = userDs,
                    remoteSearchLocationDataSource = remoteDs,
                    localSearchLocationDataSourceInterface = localDs,
                    scope = this,
                )

            repo.submitSearchQuery(MN_ID, MN_COORDS, "anything").test {
                assertIs<SearchState.Loading>(awaitItem())
                val success = awaitItem()
                assertIs<SearchState.Success>(success)
                assertTrue((success as SearchState.Success).resultList.isEmpty())
                // Flow may not complete (shared/replayed); don't awaitComplete().
                cancelAndIgnoreRemainingEvents()
            }
        }

    @Test
    fun `remote failure is tolerated → Success with empty list`() =
        runTest {
            val ex = IllegalStateException("boom")
            val remoteDs = FakeRemoteSearchLocationDataSource { _, _ -> throw ex }
            val repo =
                LocationRepository(
                    userLocationDataSource = userDs,
                    remoteSearchLocationDataSource = remoteDs,
                    localSearchLocationDataSourceInterface = localDs,
                    scope = this,
                )

            repo.submitSearchQuery(MN_ID, MN_COORDS, "bar").test {
                assertIs<SearchState.Loading>(awaitItem())
                val success = awaitItem()
                assertIs<SearchState.Success>(success)
                assertTrue(
                    (success as SearchState.Success).resultList.isEmpty(),
                    "Failure should degrade to Success(empty)",
                )
                // The search stream can continue emitting (shared flow replays/updates),
                // so don't await completion here.
                cancelAndIgnoreRemainingEvents()
            }
        }
}
