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
import city.ludos.findmybikes.core.mobility.domain.usecase.GetCurrentMobilityNetworkDetailsFlowUseCase
import city.ludos.findmybikes.core.mobility.domain.usecase.GetCurrentMobilityNetworkIdUseCase
import city.ludos.findmybikes.core.mobility.domain.usecase.GetCurrentMobilityNetworkStationListFlowUseCase
import city.ludos.findmybikes.core.mobility.domain.usecase.GetMobilityNetworkListUseCase
import city.ludos.findmybikes.core.mobility.domain.usecase.GetNearestMobilityNetworkDetailsUseCase
import city.ludos.findmybikes.core.mobility.domain.usecase.GetStationStatusByIdFlowUseCase
import city.ludos.findmybikes.core.mobility.domain.usecase.LoadNearestMobilityNetworkStatusUseCase
import city.ludos.findmybikes.core.mobility.domain.usecase.OpenNavigationAppUseCase
import city.ludos.findmybikes.core.mobility.domain.usecase.RefreshMobilityNetworkStatusUseCase
import city.ludos.findmybikes.core.mobility.domain.usecase.SetCurrentMobilityNetworkUseCase
import org.koin.core.module.Module
import org.koin.dsl.module

@KoverExclude
fun mobilityModule(): Module =
    module {
        single<MobilityRepositoryInterface> {
            MobilityRepository(
                remoteDataSource = get(),
                localDataSource = get(),
            )
        }

        single { GetCurrentMobilityNetworkStationListFlowUseCase(repository = get()) }
        single {
            RefreshMobilityNetworkStatusUseCase(
                mobilityRepository = get(),
                appStateRepository = get(),
                scope = get(),
            )
        }
        single {
            GetMobilityNetworkListUseCase(
                mobilityRepository = get(),
                appStateRepository = get(),
            )
        }
        single { OpenNavigationAppUseCase() }
        single { GetCurrentMobilityNetworkDetailsFlowUseCase(repository = get()) }
        single { SetCurrentMobilityNetworkUseCase(repository = get()) }
        single { GetStationStatusByIdFlowUseCase(repository = get()) }
        single { GetCurrentMobilityNetworkIdUseCase(repository = get()) }
        single { GetNearestMobilityNetworkDetailsUseCase() }
        single {
            LoadNearestMobilityNetworkStatusUseCase(
                getLocationUseCase = get(),
                getMobilityNetworkListUseCase = get(),
                getNearestMobilityNetworkDetailsUseCase = get(),
                setCurrentMobilityNetworkUseCase = get(),
                refreshMobilityNetworkStatusUseCase = get(),
            )
        }
    }
