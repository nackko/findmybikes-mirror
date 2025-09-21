/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on September 20, 2025 by nackko.
 */

package city.ludos.findmybikes.data.local.database.di

import city.ludos.findmybikes.core.annotation.KoverExclude
import city.ludos.findmybikes.core.data.database.FindmybikesDatabase
import city.ludos.findmybikes.data.local.database.buildDatabaseDriver
import org.koin.dsl.module

@KoverExclude
fun databaseModule(platformContext: Any?) =
    module {
        single<FindmybikesDatabase> {
            FindmybikesDatabase(
                driver =
                    buildDatabaseDriver(
                        platformContext = platformContext,
                        databaseName = "findmybikes_database.db", // todo: FMB-151 -- flavor specific name
                    ),
                favorite_baseAdapter = get(),
                favorite_addressAdapter = get(),
                favorite_placeAdapter = get(),
            )
        }
    }
