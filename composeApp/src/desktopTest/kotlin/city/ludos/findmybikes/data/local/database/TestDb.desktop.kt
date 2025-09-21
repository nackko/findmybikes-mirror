/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on August 23, 2025 by nackko.
 */

package city.ludos.findmybikes.data.local.database

import app.cash.sqldelight.driver.jdbc.sqlite.JdbcSqliteDriver
import city.ludos.findmybikes.core.data.database.Favorite_address
import city.ludos.findmybikes.core.data.database.Favorite_base
import city.ludos.findmybikes.core.data.database.Favorite_place
import city.ludos.findmybikes.core.data.database.FindmybikesDatabase
import city.ludos.findmybikes.framework.database.adapter.AddressAdapter
import city.ludos.findmybikes.framework.database.adapter.FavoriteTypeAdapter

actual fun newTestDatabase(): FindmybikesDatabase {
    val driver = JdbcSqliteDriver(JdbcSqliteDriver.IN_MEMORY)
    FindmybikesDatabase.Companion.Schema.create(driver)

    return FindmybikesDatabase.Companion(
        driver = driver,
        favorite_baseAdapter =
            Favorite_base.Adapter(
                typeAdapter = FavoriteTypeAdapter,
            ),
        favorite_addressAdapter =
            Favorite_address.Adapter(
                addressAdapter = AddressAdapter,
            ),
        favorite_placeAdapter =
            Favorite_place.Adapter(
                addressAdapter = AddressAdapter,
            ),
    )
}
