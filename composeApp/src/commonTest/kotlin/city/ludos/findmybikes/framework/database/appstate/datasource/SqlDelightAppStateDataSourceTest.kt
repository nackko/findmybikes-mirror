/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on Sept 03, 2025 by nackko.
 */

package city.ludos.findmybikes.framework.database.appstate.datasource

import city.ludos.findmybikes.data.local.database.newTestDatabase
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class SqlDelightAppStateDataSourceTest {
    /** Builds a fresh in-memory DB for each test. */
    private fun newDb() = newTestDatabase()

    // --- Mobility Network LIST lastUpdated ---

    @Test
    fun `getMobilityNetworkListLastUpdated returns null when no row`() =
        runTest {
            val db = newDb()
            val ds = SqlDelightAppStateDataSource(db, this)

            val result = ds.getMobilityNetworkListLastUpdated()
            assertNull(result, "Expected null before any value has been written")
        }

    @Test
    fun `setMobilityNetworkListLastUpdated writes value retrievable by get`() =
        runTest {
            val db = newDb()
            val ds = SqlDelightAppStateDataSource(db, this)

            val ts = 123_456L
            ds.setMobilityNetworkListLastUpdated(ts)

            val result = ds.getMobilityNetworkListLastUpdated()
            assertEquals(ts, result, "Expected to read back the value written via upsert")
        }

    @Test
    fun `setMobilityNetworkListLastUpdated overwrites previous value (upsert semantics)`() =
        runTest {
            val db = newDb()
            val ds = SqlDelightAppStateDataSource(db, this)

            ds.setMobilityNetworkListLastUpdated(111L)
            ds.setMobilityNetworkListLastUpdated(222L)

            val result = ds.getMobilityNetworkListLastUpdated()
            assertEquals(222L, result, "Expected the latest value to overwrite the previous one")
        }

    // --- Mobility Network STATION list lastUpdated (Flow) ---

    @Test
    fun `getMobilityNetworkStationListLastUpdated returns null when no row`() =
        runTest {
            val db = newDb()
            val ds = SqlDelightAppStateDataSource(db, this)

            val result = ds.getMobilityNetworkStationListLastUpdated().first()
            assertNull(result, "Expected null before any value has been written")
        }

    @Test
    fun `setMobilityNetworkStationListLastUpdated writes value retrievable by get`() =
        runTest {
            val db = newDb()
            val ds = SqlDelightAppStateDataSource(db, this)

            val ts = 987_654L
            ds.setMobilityNetworkStationListLastUpdated(ts)

            val result = ds.getMobilityNetworkStationListLastUpdated().first()
            assertEquals(ts, result, "Expected to read back the value written via upsert")
        }

    @Test
    fun `setMobilityNetworkStationListLastUpdated overwrites previous value (upsert semantics)`() =
        runTest {
            val db = newDb()
            val ds = SqlDelightAppStateDataSource(db, this)

            ds.setMobilityNetworkStationListLastUpdated(10L)
            ds.setMobilityNetworkStationListLastUpdated(20L)

            val result = ds.getMobilityNetworkStationListLastUpdated().first()
            assertEquals(20L, result, "Expected the latest value to overwrite the previous one")
        }

    // --- Independence between the two values ---

    @Test
    fun `setting network list lastUpdated does not affect station list lastUpdated`() =
        runTest {
            val db = newDb()
            val ds = SqlDelightAppStateDataSource(db, this)

            ds.setMobilityNetworkListLastUpdated(100L)

            // stations lastUpdated should still be null
            val stationTs = ds.getMobilityNetworkStationListLastUpdated().first()
            assertNull(stationTs, "Stations lastUpdated should be unaffected by network list update")
        }

    @Test
    fun `setting station list lastUpdated does not affect network list lastUpdated`() =
        runTest {
            val db = newDb()
            val ds = SqlDelightAppStateDataSource(db, this)

            ds.setMobilityNetworkStationListLastUpdated(300L)

            // network list lastUpdated should still be null
            val networkTs = ds.getMobilityNetworkListLastUpdated()
            assertNull(networkTs, "Network list lastUpdated should be unaffected by stations update")
        }

    @Test
    fun `both values can coexist and be read independently`() =
        runTest {
            val db = newDb()
            val ds = SqlDelightAppStateDataSource(db, this)

            ds.setMobilityNetworkListLastUpdated(111L)
            ds.setMobilityNetworkStationListLastUpdated(222L)

            val networkTs = ds.getMobilityNetworkListLastUpdated()
            val stationTs = ds.getMobilityNetworkStationListLastUpdated().first()
            assertEquals(111L, networkTs)
            assertEquals(222L, stationTs)
        }

    @Test
    fun `overwriting one value leaves the other unchanged`() =
        runTest {
            val db = newDb()
            val ds = SqlDelightAppStateDataSource(db, this)

            ds.setMobilityNetworkListLastUpdated(100L)
            ds.setMobilityNetworkStationListLastUpdated(200L)

            // overwrite network list only
            ds.setMobilityNetworkListLastUpdated(999L)

            val networkTs = ds.getMobilityNetworkListLastUpdated()
            val stationTs = ds.getMobilityNetworkStationListLastUpdated().first()

            assertEquals(999L, networkTs, "Network list lastUpdated should reflect overwrite")
            assertEquals(200L, stationTs, "Stations lastUpdated should remain unchanged")
        }
}
