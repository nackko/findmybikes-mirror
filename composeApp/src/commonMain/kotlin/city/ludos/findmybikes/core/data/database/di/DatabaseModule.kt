/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on August 21, 2025 by nackko.
 */

package city.ludos.findmybikes.core.data.database.di

import city.ludos.findmybikes.core.annotation.KoverExclude
import city.ludos.findmybikes.core.data.database.DatabaseDriverFactory
import city.ludos.findmybikes.core.data.database.FindmybikesDatabase
import org.koin.dsl.module

@KoverExclude
fun databaseModule() =
    module {
        single<FindmybikesDatabase> {
            FindmybikesDatabase(
                driver = get<DatabaseDriverFactory>().createDriver(),
            )
        }
    }
