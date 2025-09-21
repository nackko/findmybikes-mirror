/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 20, 2025 by nackko.
 */

package city.ludos.findmybikes.core.location.di

import city.ludos.findmybikes.core.annotation.KoverExclude
import city.ludos.findmybikes.core.domain.location.repository.LocationRepositoryInterface
import city.ludos.findmybikes.core.location.data.UserLocationUpdateStarter
import city.ludos.findmybikes.core.location.data.repository.LocationRepository
import city.ludos.findmybikes.core.location.domain.usecase.AutoSelectTripOriginStationUseCase
import city.ludos.findmybikes.core.location.domain.usecase.Get20BestTripListUseCaseFlow
import city.ludos.findmybikes.core.location.domain.usecase.GetSearchResultFlowUseCase
import city.ludos.findmybikes.core.location.domain.usecase.GetTripDestinationFlowUseCase
import city.ludos.findmybikes.core.location.domain.usecase.GetTripDestinationStationFlowUseCase
import city.ludos.findmybikes.core.location.domain.usecase.GetTripFlowUseCase
import city.ludos.findmybikes.core.location.domain.usecase.GetTripOriginStationFlowUseCase
import city.ludos.findmybikes.core.location.domain.usecase.SetOptimalTripUseCase
import city.ludos.findmybikes.core.location.domain.usecase.SetTripDestinationStationUseCase
import city.ludos.findmybikes.core.location.domain.usecase.SetTripDestinationUseCase
import city.ludos.findmybikes.core.location.domain.usecase.SetTripOriginStationUseCase
import city.ludos.findmybikes.core.location.domain.usecase.SubmitSearchQueryUseCase
import city.ludos.findmybikes.core.location.domain.usecase.ThrottledSearchUseCase
import city.ludos.findmybikes.core.location.domain.usecase.ThrottledSearchUseCaseInterface
import city.ludos.findmybikes.core.mobility.domain.usecase.GetUserOriginFlowUseCase
import city.ludos.findmybikes.core.mobility.domain.usecase.LocationUpdateStarterInterface
import city.ludos.findmybikes.core.mobility.domain.usecase.StartLocationUpdateUseCase
import org.koin.dsl.module

@KoverExclude
fun locationModule() =
    module {
        single<LocationRepositoryInterface> {
            LocationRepository(
                userLocationDataSource = get(),
                remoteSearchLocationDataSource = get(),
                localSearchLocationDataSourceInterface = get(),
                scope = get(),
            )
        }

        single<LocationUpdateStarterInterface> { UserLocationUpdateStarter(dataSource = get()) }

        single<ThrottledSearchUseCaseInterface> { ThrottledSearchUseCase() }

        single {
            AutoSelectTripOriginStationUseCase(
                getUserLocationFlowUseCase = get(),
                getCurrentMobilityNetworkStationListFlowUseCase = get(),
                getTripOriginStationFlowUseCase = get(),
                setTripOriginStationUseCase = get(),
            )
        }

        single { GetUserOriginFlowUseCase(repository = get()) }

        single { StartLocationUpdateUseCase(starter = get()) }

        single { GetTripOriginStationFlowUseCase(repository = get()) }

        single { SetTripOriginStationUseCase(repository = get()) }

        single { GetTripDestinationFlowUseCase(repository = get()) }

        single { GetTripDestinationStationFlowUseCase(repository = get()) }

        single { SetTripDestinationStationUseCase(repository = get()) }

        single { SetTripDestinationUseCase(repository = get()) }

        single {
            Get20BestTripListUseCaseFlow(
                getUserOriginFlowUseCase = get(),
                getCurrentMobilityNetworkStationListFlowUseCase = get(),
                getTripDestinationUseCase = get(),
                scope = get(),
            )
        }

        single {
            SetOptimalTripUseCase(
                setTripOriginStationUseCase = get(),
                setTripDestinationStationUseCase = get(),
                get20BestTripListUseCaseFlow = get(),
                getStationStatusByIdFlowUseCase = get(),
                scope = get(),
            )
        }

        single {
            GetTripFlowUseCase(
                getUserOriginFlowUseCase = get(),
                getTripOriginStationFlowUseCase = get(),
                getTripDestinationStationFlowUseCase = get(),
                getTripDestinationFlowUseCase = get(),
            )
        }

        single { GetSearchResultFlowUseCase(repository = get()) }

        single { SubmitSearchQueryUseCase(repository = get()) }
    }
