/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 */

package city.ludos.findmybikes.core.data.database

import app.cash.sqldelight.driver.jdbc.sqlite.JdbcSqliteDriver
import city.ludos.findmybikes.framework.database.adapter.AddressAdapter
import city.ludos.findmybikes.framework.database.adapter.FavoriteTypeAdapter

actual fun newTestDatabase(): FindmybikesDatabase {
    val driver = JdbcSqliteDriver(JdbcSqliteDriver.IN_MEMORY)
    FindmybikesDatabase.Schema.create(driver)

    return FindmybikesDatabase(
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
