/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 07, 2025 by nackko.
 */

package city.ludos.findmybikes.core.mobility.di

import city.ludos.findmybikes.core.annotation.KoverExclude
import city.ludos.findmybikes.core.mobility.data.LocationUpdateStarter
import city.ludos.findmybikes.core.mobility.data.repository.LocationRepository
import city.ludos.findmybikes.core.mobility.data.repository.MobilityRepository
import city.ludos.findmybikes.core.mobility.domain.repository.LocationRepositoryInterface
import city.ludos.findmybikes.core.mobility.domain.repository.MobilityRepositoryInterface
import city.ludos.findmybikes.core.mobility.domain.usecase.GetLocationFlowUseCase
import city.ludos.findmybikes.core.mobility.domain.usecase.GetMobilityNetworkStatusUseCase
import city.ludos.findmybikes.core.mobility.domain.usecase.LocationUpdateStarterInterface
import city.ludos.findmybikes.core.mobility.domain.usecase.StartLocationUpdateUseCase
import org.koin.dsl.module

@KoverExclude
fun mobilityModule() =
    module {
        single<MobilityRepositoryInterface> { MobilityRepository(dataSource = get()) }

        single<LocationRepositoryInterface> { LocationRepository(dataSource = get()) }

        single<LocationUpdateStarterInterface> { LocationUpdateStarter(dataSource = get()) }

        single { GetMobilityNetworkStatusUseCase(repository = get()) }

        single { GetLocationFlowUseCase(repository = get()) }

        single { StartLocationUpdateUseCase(starter = get()) }
    }
