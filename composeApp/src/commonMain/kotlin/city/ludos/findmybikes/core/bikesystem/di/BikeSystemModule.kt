/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 07, 2025 by nackko.
 */

package city.ludos.findmybikes.core.bikesystem.di

import city.ludos.findmybikes.core.annotation.KoverExclude
import city.ludos.findmybikes.core.bikesystem.data.repository.BikeSystemRepository
import city.ludos.findmybikes.core.bikesystem.domain.repository.BikeSystemRepositoryInterface
import city.ludos.findmybikes.core.bikesystem.domain.usecase.GetBikeSystemStatusUseCase
import org.koin.core.module.dsl.bind
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.module

@KoverExclude
fun bikeSystemModule() =
    module {
        singleOf(constructor = ::BikeSystemRepository) { bind<BikeSystemRepositoryInterface>() }

        single {
            GetBikeSystemStatusUseCase(
                getStatus = { get<BikeSystemRepository>().getStatus() },
            )
        }
    }
