/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on September 05, 2025 by nackko.
 */

package city.ludos.findmybikes.framework.database.favorite.di

import city.ludos.findmybikes.core.annotation.KoverExclude
import city.ludos.findmybikes.core.favorite.data.datasource.FavoriteDataSource
import city.ludos.findmybikes.framework.database.favorite.data.datasource.SqlDelightFavoriteDataSource
import org.koin.dsl.module

@KoverExclude
fun favoriteModule() =
    module {
        single<FavoriteDataSource> {
            SqlDelightFavoriteDataSource(
                database = get(),
                scope = get(),
            )
        }
    }
