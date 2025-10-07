/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on August 23, 2025 by nackko.
 */

package city.ludos.findmybikes.framework.database.appstate.di

import city.ludos.findmybikes.core.annotation.KoverExclude
import city.ludos.findmybikes.core.appstate.data.datasource.AppStateDataSource
import city.ludos.findmybikes.core.appstate.data.datasource.DependencyDataSource
import city.ludos.findmybikes.framework.database.appstate.datasource.SqlDelightAppStateDataSource
import city.ludos.findmybikes.framework.dataparser.dependency.datasource.AboutLibrariesDependencyDataSource
import org.koin.dsl.module

@KoverExclude
fun appStateModule() =
    module {
        single<AppStateDataSource> {
            SqlDelightAppStateDataSource(
                database = get(),
                scope = get(),
            )
        }
        single<DependencyDataSource> {
            AboutLibrariesDependencyDataSource(
                scope = get(),
            )
        }
    }
