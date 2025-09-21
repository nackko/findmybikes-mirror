/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on September 06, 2025 by nackko.
 */

package city.ludos.findmybikes.data.local.database

import app.cash.sqldelight.db.SqlDriver

actual fun buildPlatformDatabaseDriver(
    platformContext: Any?,
    databaseName: String,
): SqlDriver {
    TODO("Not yet implemented")
    // support added in 2.1.0
    // for foreign key constraint, here is some guidance https://github.com/sqldelight/sqldelight/issues/3707#issuecomment-2634832294
}
