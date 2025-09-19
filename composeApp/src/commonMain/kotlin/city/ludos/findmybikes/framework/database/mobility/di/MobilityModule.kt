/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on September 05, 2025 by nackko.
 */

package city.ludos.findmybikes.framework.database.mobility.di

import city.ludos.findmybikes.core.annotation.KoverExclude
import city.ludos.findmybikes.core.mobility.data.datasource.LocalMobilityDataSource
import city.ludos.findmybikes.framework.database.mobility.datasource.SqlDelightMobilityDataSource
import org.koin.dsl.module

@KoverExclude
fun mobilityModule() =
    module {
        single<LocalMobilityDataSource> {
            SqlDelightMobilityDataSource(
                database = get(),
                scope = get(),
            )
        }
    }
