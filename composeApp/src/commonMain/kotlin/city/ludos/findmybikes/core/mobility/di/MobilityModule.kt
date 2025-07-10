/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 07, 2025 by nackko.
 */

package city.ludos.findmybikes.core.mobility.di

import city.ludos.findmybikes.core.annotation.KoverExclude
import city.ludos.findmybikes.core.mobility.data.repository.MobilityRepository
import city.ludos.findmybikes.core.mobility.domain.repository.MobilityRepositoryInterface
import city.ludos.findmybikes.core.mobility.domain.usecase.GetMobilityNetworkStatusUseCase
import org.koin.dsl.module

@KoverExclude
fun mobilityModule() =
    module {
        single { MobilityRepository(dataSource = get()) }

        single<MobilityRepositoryInterface> { MobilityRepository(dataSource = get()) }

        single { GetMobilityNetworkStatusUseCase(repository = get()) }
    }
