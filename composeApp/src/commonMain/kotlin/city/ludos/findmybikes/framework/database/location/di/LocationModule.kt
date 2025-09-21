/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on September 05, 2025 by nackko.
 */

package city.ludos.findmybikes.framework.database.location.di

import city.ludos.findmybikes.core.annotation.KoverExclude
import city.ludos.findmybikes.core.location.data.datasource.LocalSearchLocationDataSourceInterface
import city.ludos.findmybikes.framework.database.location.datasource.SqlDelightLocalSearchLocationDataSource
import org.koin.dsl.module

@KoverExclude
fun locationModule() =
    module {
        single<LocalSearchLocationDataSourceInterface> {
            SqlDelightLocalSearchLocationDataSource(
                database = get(),
            )
        }
    }
