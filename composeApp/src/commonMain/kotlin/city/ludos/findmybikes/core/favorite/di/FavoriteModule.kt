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
import city.ludos.findmybikes.core.favorite.domain.usecase.DiscardPendingFavoriteChangesUseCase
import city.ludos.findmybikes.core.favorite.domain.usecase.GetFavoriteByIdFlowUseCase
import city.ludos.findmybikes.core.favorite.domain.usecase.GetFavoriteListFlowUseCase
import city.ludos.findmybikes.core.favorite.domain.usecase.GetPendingFavoriteChangesUseCase
import city.ludos.findmybikes.core.favorite.domain.usecase.HasPendingFavoriteChangesUseCase
import city.ludos.findmybikes.core.favorite.domain.usecase.IsFavoriteDestinationFlowUseCase
import city.ludos.findmybikes.core.favorite.domain.usecase.SavePendingFavoriteChangesUseCase
import city.ludos.findmybikes.core.favorite.domain.usecase.SetPendingFavoriteChangesUseCase
import org.koin.dsl.module

@KoverExclude
fun favoriteModule() =
    module {
        single<FavoriteRepositoryInterface> { FavoriteRepository(favoriteDataSource = get()) }

        single { AddFavoriteUseCase(repository = get()) }
        single { IsFavoriteDestinationFlowUseCase(repository = get()) }
        single { GetFavoriteByIdFlowUseCase(repository = get()) }
        single { GetFavoriteListFlowUseCase(repository = get()) }
        single { SetPendingFavoriteChangesUseCase(repository = get()) }
        single { GetPendingFavoriteChangesUseCase(repository = get()) }
        single { HasPendingFavoriteChangesUseCase(repository = get()) }
        single { DiscardPendingFavoriteChangesUseCase(repository = get()) }
        single {
            SavePendingFavoriteChangesUseCase(
                repository = get(),
                getFavoriteListFlowUseCase = get(),
                getCurrentMobilityNetworkDetailsFlowUseCase = get(),
                getPendingFavoriteChangesUseCase = get(),
            )
        }
    }
