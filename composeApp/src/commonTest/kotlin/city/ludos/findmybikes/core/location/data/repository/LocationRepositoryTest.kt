/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 28, 2025 by nackko.
 */

package city.ludos.findmybikes.core.location.data.repository

import city.ludos.findmybikes.core.domain.LocationSearchException
import city.ludos.findmybikes.core.domain.location.entity.Address
import city.ludos.findmybikes.core.domain.location.entity.Coordinates
import city.ludos.findmybikes.core.domain.location.entity.SearchResult
import city.ludos.findmybikes.core.location.data.datasource.UserLocationDataSource
import city.ludos.findmybikes.fake.core.location.data.datasource.FakeSearchLocationDataSource
import city.ludos.findmybikes.fake.core.location.data.datasource.FakeUserLocationDataSource
import city.ludos.findmybikes.fake.core.location.data.datasource.dto.dummySearchResponseDto
import city.ludos.findmybikes.fake.core.location.data.datasource.dto.dummySearchResultAddressDto
import city.ludos.findmybikes.fake.core.location.data.datasource.dto.dummySearchResultLocationDto
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertSame
import kotlin.test.assertTrue

class LocationRepositorySearchTest {
    private val userDs: UserLocationDataSource = FakeUserLocationDataSource(emptyFlow())

    @Test
    fun `searchResultFlow initial state is NoQuery failure`() =
        runTest {
            val searchDs = FakeSearchLocationDataSource()
            val repo =
                LocationRepository(
                    userLocationDataSource = userDs,
                    searchLocationDataSource = searchDs,
                    scope = this,
                )

            val initial = repo.searchResultFlow.value
            assertTrue(initial.isFailure)
            assertTrue(initial.exceptionOrNull() is LocationSearchException.NoQuery)
        }

    @Test
    fun `submitSearchQuery emits success when dataSource returns non-empty list`() =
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
            val searchDs =
                FakeSearchLocationDataSource { query ->
                    assertEquals("foo", query) // ensure correct query passed
                    Result.success(dummySearchResponseDto(dto))
                }
            val repo =
                LocationRepository(
                    userLocationDataSource = userDs,
                    searchLocationDataSource = searchDs,
                    scope = this,
                )

            // Act
            repo.submitSearchQuery("foo")
            val result = repo.searchResultFlow.value

            // Assert
            assertTrue(result.isSuccess)
            val list = result.getOrThrow()
            assertEquals(1, list.size)
            val sr = list.single()
            assertEquals(Coordinates(45.0, -73.0), sr.coordinates)
            assertEquals("Test Place", sr.name)
            // address: joins non-null fields in order
            assertEquals(
                Address(
                    houseNumber = "123",
                    road = "Main St",
                    city = "Ville",
                    country = "Pays",
                ),
                sr.address,
            )
        }

    @Test
    fun `submitSearchQuery emits NoResult when dataSource returns empty list`() =
        runTest {
            val searchDs = FakeSearchLocationDataSource { Result.success(emptyList()) }
            val repo =
                LocationRepository(
                    userLocationDataSource = userDs,
                    searchLocationDataSource = searchDs,
                    scope = this,
                )

            repo.submitSearchQuery("anything")
            val result = repo.searchResultFlow.value

            assertTrue(result.isFailure)
            assertTrue(result.exceptionOrNull() is LocationSearchException.NoResult)
        }

    @Test
    fun `submitSearchQuery propagates exception when dataSource fails`() =
        runTest {
            val ex = IllegalStateException("boom")
            val searchDs = FakeSearchLocationDataSource { _ -> Result.failure(ex) }
            val repo =
                LocationRepository(
                    userLocationDataSource = userDs,
                    searchLocationDataSource = searchDs,
                    scope = this,
                )

            repo.submitSearchQuery("bar")
            val result = repo.searchResultFlow.value

            assertTrue(result.isFailure)
            assertSame(ex, result.exceptionOrNull())
        }

    @Test
    fun `submitSearchQuery applies custom mapper when provided`() =
        runTest {
            // stub always returns two DTOs
            val dtos =
                dummySearchResponseDto(
                    dummySearchResultLocationDto(name = "A"),
                    dummySearchResultLocationDto(name = "B"),
                )
            val searchDs = FakeSearchLocationDataSource { Result.success(dtos) }

            // custom mapper ignores DTOs and returns a singleton list
            val customMapper: (List<*>) -> List<SearchResult> = {
                listOf(
                    SearchResult("", Coordinates(9.9, 9.9), "X", Address(houseNumber = "Y")),
                )
            }
            val repo =
                LocationRepository(
                    userLocationDataSource = userDs,
                    searchLocationDataSource = searchDs,
                    searchResultListMapper = { customMapper(it) },
                    scope = this,
                )

            repo.submitSearchQuery("ignored")
            val result = repo.searchResultFlow.value

            assertTrue(result.isSuccess)
            val mapped = result.getOrThrow()
            assertEquals(1, mapped.size)
            assertEquals("X", mapped.first().name)
            assertEquals(Coordinates(9.9, 9.9), mapped.first().coordinates)
            assertEquals(Address(houseNumber = "Y"), mapped.first().address)
        }
}
