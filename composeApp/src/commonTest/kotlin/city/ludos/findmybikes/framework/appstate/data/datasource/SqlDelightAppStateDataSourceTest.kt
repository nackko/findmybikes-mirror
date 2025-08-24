/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on August 23, 2025 by nackko.
 */

package city.ludos.findmybikes.framework.appstate.data.datasource

import city.ludos.findmybikes.core.data.database.newTestDatabase
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class SqlDelightAppStateDataSourceTest {
    /** Builds a fresh in-memory DB for each test. */
    private fun newDb() = newTestDatabase()

    @Test
    fun `getMobilityNetworkListLastUpdated returns null when no row`() =
        runTest {
            val db = newDb()
            val ds = SqlDelightAppStateDataSource(db)

            val result = ds.getMobilityNetworkListLastUpdated()

            assertNull(result, "Expected null before any value has been written")
        }

    @Test
    fun `setMobilityNetworkListLastUpdated writes value retrievable by get`() =
        runTest {
            val db = newDb()
            val ds = SqlDelightAppStateDataSource(db)

            val ts = 123_456L
            ds.setMobilityNetworkListLastUpdated(ts)

            val result = ds.getMobilityNetworkListLastUpdated()
            assertEquals(ts, result, "Expected to read back the value written via upsert")
        }

    @Test
    fun `setMobilityNetworkListLastUpdated overwrites previous value (upsert semantics)`() =
        runTest {
            val db = newDb()
            val ds = SqlDelightAppStateDataSource(db)

            ds.setMobilityNetworkListLastUpdated(111L)
            ds.setMobilityNetworkListLastUpdated(222L)

            val result = ds.getMobilityNetworkListLastUpdated()
            assertEquals(222L, result, "Expected the latest value to overwrite the previous one")
        }
}
