/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 28, 2025 by nackko.
 */

package city.ludos.findmybikes.core.location.data.repository

import city.ludos.findmybikes.core.domain.MobilityNetworkException
import city.ludos.findmybikes.core.domain.location.entity.Coordinates
import city.ludos.findmybikes.core.domain.location.entity.SearchResult
import city.ludos.findmybikes.core.domain.location.entity.SearchResultList
import city.ludos.findmybikes.core.location.data.datasource.LocalSearchLocationDataSource
import city.ludos.findmybikes.core.location.data.datasource.UserLocationDataSource
import city.ludos.findmybikes.core.location.data.datasource.dto.SearchResponseDto
import city.ludos.findmybikes.core.mobility.domain.entity.Station
import city.ludos.findmybikes.fake.core.location.data.datasource.FakeRemoteSearchLocationDataSource
import city.ludos.findmybikes.fake.core.location.data.datasource.FakeUserLocationDataSource
import city.ludos.findmybikes.fake.core.location.data.datasource.dto.dummySearchResponseDto
import city.ludos.findmybikes.fake.core.location.data.datasource.dto.dummySearchResultAddressDto
import city.ludos.findmybikes.fake.core.location.data.datasource.dto.dummySearchResultLocationDto
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.test.fail
import city.ludos.findmybikes.core.domain.location.entity.Address as DomainAddress

private const val MN_ID = "mn-1"

/** Minimal local DS stub for these tests: always returns empty, so no partial emission. */
private class EmptyLocalSearchLocationDataSource : LocalSearchLocationDataSource {
    override suspend fun searchStationByNameContains(
        networkId: String,
        query: String,
    ): List<Station> = emptyList()
}

@OptIn(ExperimentalCoroutinesApi::class)
class LocationRepositorySearchTest {
    private val userDs: UserLocationDataSource = FakeUserLocationDataSource(emptyFlow())
    private val localDs: LocalSearchLocationDataSource = EmptyLocalSearchLocationDataSource()

    @Test
    fun `searchResultListFlow initial state is null`() =
        runTest {
            val remoteDs = FakeRemoteSearchLocationDataSource()
            val repo =
                LocationRepository(
                    userLocationDataSource = userDs,
                    remoteSearchLocationDataSource = remoteDs,
                    localSearchLocationDataSource = localDs,
                    scope = this,
                )

            val initial = repo.searchResultListFlow.value
            assertNull(initial, "Initial state should be null (no search yet)")
        }

    @Test
    fun `blank query clears the flow to null`() =
        runTest {
            // Arrange a successful remote response first to set a non-null value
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
            val remoteDs = FakeRemoteSearchLocationDataSource { Result.success(dummySearchResponseDto(dto)) }
            val repo =
                LocationRepository(
                    userLocationDataSource = userDs,
                    remoteSearchLocationDataSource = remoteDs,
                    localSearchLocationDataSource = localDs,
                    scope = this,
                )

            // Non-blank first → becomes non-null
            repo.submitSearchQuery(MN_ID, "foo")
            advanceUntilIdle()
            assertNotNull(repo.searchResultListFlow.value)

            // Blank query clears to null
            repo.submitSearchQuery(MN_ID, "")
            advanceUntilIdle()
            assertNull(repo.searchResultListFlow.value, "Blank query should reset state to null")
        }

    @Test
    fun `null mobilityNetworkId throws MobilityNetworkException_NullId and leaves flow unchanged`() =
        runTest {
            val remoteDs = FakeRemoteSearchLocationDataSource()
            val repo =
                LocationRepository(
                    userLocationDataSource = userDs,
                    remoteSearchLocationDataSource = remoteDs,
                    localSearchLocationDataSource = localDs,
                    scope = this,
                )

            assertNull(repo.searchResultListFlow.value, "Precondition: starts null")

            assertFailsWith<MobilityNetworkException.NullId> {
                repo.submitSearchQuery(null, "x")
            }
            advanceUntilIdle()

            assertNull(repo.searchResultListFlow.value, "Flow remains null after NullId error")
        }

    @Test
    fun `remote non-empty and local empty → final is non-partial with mapped results`() =
        runTest {
            // Arrange: one DTO with a full address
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
                FakeRemoteSearchLocationDataSource { query ->
                    assertEquals("foo", query, "Repository must forward the query to remote DS")
                    Result.success(dummySearchResponseDto(dto))
                }
            val repo =
                LocationRepository(
                    userLocationDataSource = userDs,
                    remoteSearchLocationDataSource = remoteDs,
                    localSearchLocationDataSource = localDs, // empty local
                    scope = this,
                )

            // Act
            repo.submitSearchQuery(MN_ID, "foo")
            advanceUntilIdle()
            val value: SearchResultList? = repo.searchResultListFlow.value

            // Assert
            assertNotNull(value, "Should emit a SearchResultList")
            assertFalse(value.isPartial, "Final emission must be non-partial when remote completes")
            val sr = value.resultList.single()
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
        }

    @Test
    fun `remote empty and local empty → final is non-partial with empty list`() =
        runTest {
            val remoteDs = FakeRemoteSearchLocationDataSource { Result.success(emptyList()) }
            val repo =
                LocationRepository(
                    userLocationDataSource = userDs,
                    remoteSearchLocationDataSource = remoteDs,
                    localSearchLocationDataSource = localDs, // empty local
                    scope = this,
                )

            repo.submitSearchQuery(MN_ID, "anything")
            advanceUntilIdle()
            val value = repo.searchResultListFlow.value

            assertNotNull(value, "Repository still emits a final value even if both sides are empty")
            assertFalse(value.isPartial, "Final emission must be non-partial")
            assertTrue(value.resultList.isEmpty(), "Result list should be empty when both local & remote are empty")
        }

    @Test
    fun `remote failure is tolerated → final is non-partial with empty list`() =
        runTest {
            val ex = IllegalStateException("boom")
            val remoteDs = FakeRemoteSearchLocationDataSource { Result.failure(ex) }
            val repo =
                LocationRepository(
                    userLocationDataSource = userDs,
                    remoteSearchLocationDataSource = remoteDs,
                    localSearchLocationDataSource = localDs, // empty local
                    scope = this,
                )

            repo.submitSearchQuery(MN_ID, "bar")
            advanceUntilIdle()
            val value = repo.searchResultListFlow.value

            assertNotNull(value, "Failures are swallowed and converted to an empty final result")
            assertFalse(value.isPartial)
            assertTrue(value.resultList.isEmpty())
        }

    @Test
    fun `custom mapper is applied to remote response`() =
        runTest {
            // Stub always returns two DTOs
            val dtos =
                dummySearchResponseDto(
                    dummySearchResultLocationDto(name = "A"),
                    dummySearchResultLocationDto(name = "B"),
                )
            val remoteDs = FakeRemoteSearchLocationDataSource { Result.success(dtos) }

            // custom mapper ignores DTOs and returns a singleton list as a SearchResult.Place
            val customMapper: (SearchResponseDto) -> List<SearchResult> = {
                listOf(
                    SearchResult.Place(
                        id = "",
                        coordinates = Coordinates(9.9, 9.9),
                        name = "X",
                        address = DomainAddress(houseNumber = "Y"),
                    ),
                )
            }

            val repo =
                LocationRepository(
                    userLocationDataSource = userDs,
                    remoteSearchLocationDataSource = remoteDs,
                    localSearchLocationDataSource = localDs, // empty local
                    remoteSearchResultListMapper = customMapper,
                    scope = this,
                )

            repo.submitSearchQuery(MN_ID, "ignored")
            advanceUntilIdle()
            val value = repo.searchResultListFlow.value

            assertNotNull(value)
            assertFalse(value.isPartial)
            val mapped = value.resultList
            assertEquals(1, mapped.size)
            val only = mapped.first()
            assertTrue(only is SearchResult.Place)
            only
            assertEquals("X", only.name)
            assertEquals(Coordinates(9.9, 9.9), only.coordinates)
            assertEquals(DomainAddress(houseNumber = "Y"), only.address)
        }
}
