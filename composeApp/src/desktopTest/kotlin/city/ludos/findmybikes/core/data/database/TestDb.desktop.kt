/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on August 23, 2025 by nackko.
 */

package city.ludos.findmybikes.core.data.database

import app.cash.sqldelight.driver.jdbc.sqlite.JdbcSqliteDriver

actual fun newTestDatabase(): city.ludos.findmybikes.core.data.database.FindmybikesDatabase {
    val driver = JdbcSqliteDriver(JdbcSqliteDriver.IN_MEMORY)
    FindmybikesDatabase.Schema.create(driver)
    return FindmybikesDatabase(driver)
}
