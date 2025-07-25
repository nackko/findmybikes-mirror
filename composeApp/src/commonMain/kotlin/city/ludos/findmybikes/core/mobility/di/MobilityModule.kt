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
import city.ludos.findmybikes.core.mobility.domain.usecase.GetCurrentMobilityNetworkIdFlowUseCase
import city.ludos.findmybikes.core.mobility.domain.usecase.GetMobilityNetworkListUseCase
import city.ludos.findmybikes.core.mobility.domain.usecase.GetMobilityNetworkStatusFlowUseCase
import city.ludos.findmybikes.core.mobility.domain.usecase.GetNearestMobilityNetworkIdUseCase
import city.ludos.findmybikes.core.mobility.domain.usecase.LoadNearestMobilityNetworkStatusUseCase
import city.ludos.findmybikes.core.mobility.domain.usecase.RefreshMobilityNetworkStatusUseCase
import city.ludos.findmybikes.core.mobility.domain.usecase.SetCurrentMobilityNetworkIdUseCase
import org.koin.dsl.module

@KoverExclude
fun mobilityModule() =
    module {
        single<MobilityRepositoryInterface> { MobilityRepository(dataSource = get()) }

        single { GetMobilityNetworkStatusFlowUseCase(repository = get()) }
        single { RefreshMobilityNetworkStatusUseCase(repository = get()) }
        single { GetMobilityNetworkListUseCase(repository = get()) }
        single { GetCurrentMobilityNetworkIdFlowUseCase(repository = get()) }
        single { SetCurrentMobilityNetworkIdUseCase(repository = get()) }
        single { GetNearestMobilityNetworkIdUseCase() }
        single {
            LoadNearestMobilityNetworkStatusUseCase(
                getLocationUseCase = get(),
                getMobilityNetworkListUseCase = get(),
                getNearestMobilityNetworkIdUseCase = get(),
                setCurrentMobilityNetworkIdUseCase = get(),
                refreshMobilityNetworkStatusUseCase = get(),
            )
        }
    }
