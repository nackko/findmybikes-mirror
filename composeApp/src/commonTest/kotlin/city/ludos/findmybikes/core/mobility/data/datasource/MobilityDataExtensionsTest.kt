/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 09, 2025 by nackko.
 */

package city.ludos.findmybikes.core.mobility.data.datasource

import city.ludos.findmybikes.core.data.database.Mobility_network
import city.ludos.findmybikes.core.domain.location.entity.Coordinates
import city.ludos.findmybikes.core.mobility.data.datasource.dto.MobilityNetworkStatusDto
import city.ludos.findmybikes.core.mobility.data.datasource.dto.StationDto
import city.ludos.findmybikes.core.mobility.data.datasource.dto.StationExtraDto
import city.ludos.findmybikes.core.mobility.data.datasource.dto.VehicleDto
import city.ludos.findmybikes.core.mobility.data.datasource.dto.VehicleExtraDto
import city.ludos.findmybikes.core.mobility.data.toDomain
import city.ludos.findmybikes.core.mobility.domain.entity.VehicleType
import city.ludos.findmybikes.fake.core.mobility.data.datasource.dto.dummyMobilityNetworkDto
import city.ludos.findmybikes.fake.core.mobility.data.datasource.dto.dummyMobilityNetworkListResponseDto
import city.ludos.findmybikes.fake.core.mobility.data.datasource.dto.dummyMobilityNetworkStatusDto
import city.ludos.findmybikes.fake.core.mobility.data.datasource.dto.dummyMobilityNetworkStatusResponseDto
import city.ludos.findmybikes.fake.core.mobility.data.datasource.dto.dummyStationDto
import city.ludos.findmybikes.fake.core.mobility.data.datasource.dto.dummyVehicleDto
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertTrue
import kotlin.time.ExperimentalTime
import kotlin.time.Instant
import city.ludos.findmybikes.core.data.database.Station as DatabaseStation

@Suppress("FunctionNaming")
class MappingExtensionsTest {
    @OptIn(ExperimentalTime::class)
    @Test
    fun `StationDto toDomain`() {
        val dto = dummyStationDto()
        val st = dto.toDomain()

        assertEquals("st-1", st.id)
        assertEquals("Station One", st.name)
        assertEquals(Coordinates(3.0, 4.0), st.coordinates)
        assertEquals(5, st.availability.freeBikeCount)
        assertEquals(15, st.availability.totalSlotCount)
        // hasEbike removed in new domain
        assertEquals(2, st.availability.availableEbikeCount)
        // dummy extra.lastUpdated == 0 -> epoch
        assertEquals(Instant.fromEpochMilliseconds(0), st.lastUpdatedRemote)
    }

    @OptIn(ExperimentalTime::class)
    @Test
    fun `VehicleDto toDomain`() {
        val dto = dummyVehicleDto()
        val vh = dto.toDomain()

        assertEquals("veh-1", vh.id)
        assertEquals(Coordinates(5.0, 6.0), vh.coordinates)
        assertEquals(VehicleType.Bike, vh.type)
        assertTrue(vh.isOnline)
        assertEquals(Instant.parse("1970-01-01T00:00:00Z"), vh.lastUpdated)
    }

    @Test
    fun `MobilityNetworkStatusDto toDomain`() {
        val dto = dummyMobilityNetworkStatusDto()
        val net = dto.toDomain()

        assertEquals("id", net.id)
        assertEquals(1, net.stationList.size)
        assertEquals(1, net.freeFloatingVehicleList.size)
    }

    @Test
    fun `MobilityNetworkDto toDomain`() {
        val dto = dummyMobilityNetworkDto()
        val net = dto.toDomain()

        assertEquals("id1", net.id)
        assertEquals("name1", net.name)
        assertEquals(514.0, net.location.latitude)
        assertEquals(514.0, net.location.longitude)
        assertEquals("Mtl", net.city)
        // href removed in new domain
    }

    @Test
    fun `StatusResponseDto toDomain`() {
        val dto = dummyMobilityNetworkStatusResponseDto()
        val net = dto.toDomain()
        assertEquals(dto.network.id, net.id)
    }

    @Test
    fun `ListResponseDto toDomain`() {
        val dto = dummyMobilityNetworkListResponseDto()
        val net = dto.toDomain()
        assertEquals(dto.networkList.map { it.toDomain() }, net)
    }

    @OptIn(ExperimentalTime::class)
    @Test
    fun `MobilityNetworkStatusDto maps null vehicleList to empty freeFloatingVehicleList`() {
        val dto =
            MobilityNetworkStatusDto(
                id = "net-x",
                stationList = emptyList(),
                vehicleList = null,
            )

        val domain = dto.toDomain()
        assertNotNull(domain.freeFloatingVehicleList)
        assertTrue(domain.freeFloatingVehicleList.isEmpty())
    }

    @OptIn(ExperimentalTime::class)
    @Test
    fun `StationDto with null extras fields uses defaults and timestamp fallback for lastUpdatedRemote`() {
        val extra =
            StationExtraDto(
                uid = null,
                renting = null,
                returning = null,
                lastUpdated = null,
                hasEbikes = null,
                ebikeCount = null,
                paymentMethodList = null,
                hasPaymentTerminal = null,
                totalSlotCount = null,
                rentalUris = null,
            )
        val dto =
            StationDto(
                id = "s1",
                name = "S1",
                latitude = 10.0,
                longitude = 20.0,
                timestamp = "2025-07-10T15:00:00+00:00Z",
                freeBikeCount = 0,
                emptySlotCount = 0,
                extra = extra,
            )

        val st = dto.toDomain()
        // defaults
        assertEquals(0, st.availability.totalSlotCount)
        assertEquals(0, st.availability.availableEbikeCount)

        // lastUpdatedRemote uses timestamp when extra.lastUpdated is null
        assertEquals(Instant.parse("2025-07-10T15:00:00Z"), st.lastUpdatedRemote)
    }

    @OptIn(ExperimentalTime::class)
    @Test
    fun `VehicleDto parses timestamp with offset-Z and maps online flag`() {
        val extra = VehicleExtraDto(uid = "u1", isOnline = false)
        val dto =
            VehicleDto(
                id = "v1",
                latitude = 30.0,
                longitude = 40.0,
                timestamp = "2025-07-10T12:34:56+02:00Z",
                extra = extra,
                kind = "scooter",
            )

        val vh = dto.toDomain()
        assertEquals("v1", vh.id)
        assertEquals(Coordinates(30.0, 40.0), vh.coordinates)
        assertEquals(VehicleType.Scooter, vh.type)
        assertFalse(vh.isOnline)

        val expectedInstant = Instant.parse("2025-07-10T10:34:56Z")
        assertEquals(expectedInstant, vh.lastUpdated)
    }

    @Test
    fun `Mobility_network toDomain maps all fields`() {
        val db =
            Mobility_network(
                id = "id-db1",
                name = "Name DB",
                city = "City",
                country = "Country",
                latitude = 1.23,
                longitude = 4.56,
                is_current = 1L,
            )

        val domain = db.toDomain()

        assertEquals("id-db1", domain.id)
        assertEquals("Name DB", domain.name)
        assertEquals("City", domain.city)
        assertEquals("Country", domain.country)
        assertEquals(Coordinates(1.23, 4.56), domain.location)
    }

    @OptIn(ExperimentalTime::class)
    @Test
    fun `Database Station toDomain maps coordinates counts and timestamp`() {
        val lastUpdated = 1720612345678L
        val db =
            DatabaseStation(
                network_id = "n1",
                station_id = "s1",
                name = "S One",
                name_folded = "S One folded",
                latitude = 10.5,
                longitude = -73.6,
                free_bike_count = 7L,
                empty_slot_count = 2L,
                total_slot_count = 16L,
                available_ebike_count = 3L,
                last_updated_remote = lastUpdated,
                is_current = 1L,
            )

        val st = db.toDomain()

        assertEquals("s1", st.id)
        assertEquals("S One", st.name)
        assertEquals(Coordinates(10.5, -73.6), st.coordinates)
        assertEquals(7, st.availability.freeBikeCount)
        assertEquals(2, st.availability.emptySlotCount)
        assertEquals(16, st.availability.totalSlotCount)
        assertEquals(3, st.availability.availableEbikeCount)
        assertEquals(Instant.fromEpochMilliseconds(lastUpdated), st.lastUpdatedRemote)
    }
}
