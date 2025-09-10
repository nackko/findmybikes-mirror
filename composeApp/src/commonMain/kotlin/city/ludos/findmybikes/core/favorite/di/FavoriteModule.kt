/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on September 06, 2025 by nackko.
 */

package city.ludos.findmybikes.core.favorite.di

import city.ludos.findmybikes.core.annotation.KoverExclude
import city.ludos.findmybikes.core.domain.favorite.repository.FavoriteRepositoryInterface
import city.ludos.findmybikes.core.favorite.data.repository.FavoriteRepository
import city.ludos.findmybikes.core.favorite.domain.usecase.AddFavoriteUseCase
import city.ludos.findmybikes.core.favorite.domain.usecase.GetFavoriteListFlowUseCase
import city.ludos.findmybikes.core.favorite.domain.usecase.IsFavoriteDestinationFlowUseCase
import org.koin.dsl.module

@KoverExclude
fun favoriteModule() =
    module {
        single<FavoriteRepositoryInterface> { FavoriteRepository(favoriteDataSource = get()) }

        single { AddFavoriteUseCase(repository = get()) }
        single { IsFavoriteDestinationFlowUseCase(repository = get()) }
        single { GetFavoriteListFlowUseCase(repository = get()) }
    }
