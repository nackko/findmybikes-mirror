/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on August 23, 2025 by nackko.
 */

package city.ludos.findmybikes.framework.appstate.di

import city.ludos.findmybikes.core.annotation.KoverExclude
import city.ludos.findmybikes.core.appstate.data.datasource.AppStateDataSource
import city.ludos.findmybikes.framework.appstate.data.datasource.SqlDelightAppStateDataSource
import org.koin.dsl.module

@KoverExclude
fun appStateModule() =
    module {
        single<AppStateDataSource> { SqlDelightAppStateDataSource(database = get()) }
    }
