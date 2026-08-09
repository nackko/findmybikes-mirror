/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 26, 2025 by nackko.
 */

package city.ludos.findmybikes.core.appstate.di

import city.ludos.findmybikes.core.annotation.KoverExclude
import city.ludos.findmybikes.core.appstate.data.repository.AppStateRepository
import city.ludos.findmybikes.core.appstate.domain.usecase.ClearTripUseCase
import city.ludos.findmybikes.core.appstate.domain.usecase.GetApache2LicenseUseCase
import city.ludos.findmybikes.core.appstate.domain.usecase.GetDependencyListUseCase
import city.ludos.findmybikes.core.appstate.domain.usecase.GetEditingFavoriteIdUseCase
import city.ludos.findmybikes.core.appstate.domain.usecase.GetMobilityNetworkStationListAgeDurationUseCase
import city.ludos.findmybikes.core.appstate.domain.usecase.GetMobilityNetworkStationListLastUpdatedInstantUseCase
import city.ludos.findmybikes.core.appstate.domain.usecase.GetOdblLicenseUseCase
import city.ludos.findmybikes.core.appstate.domain.usecase.GetOriginStationFilterActiveFlowUseCase
import city.ludos.findmybikes.core.appstate.domain.usecase.GetTabSelectionFlowUseCase
import city.ludos.findmybikes.core.appstate.domain.usecase.IsFavoriteListInEditModeUseCase
import city.ludos.findmybikes.core.appstate.domain.usecase.IsMobilityNetworkStatusOutdatedUseCase
import city.ludos.findmybikes.core.appstate.domain.usecase.IsNetworkRequestInFlightUseCase
import city.ludos.findmybikes.core.appstate.domain.usecase.SetEditingFavoriteIdUseCase
import city.ludos.findmybikes.core.appstate.domain.usecase.SetIsFavoriteListInEditModeUseCase
import city.ludos.findmybikes.core.appstate.domain.usecase.SetOriginStationFilterActiveUseCase
import city.ludos.findmybikes.core.appstate.domain.usecase.SetTabSelectionUseCase
import city.ludos.findmybikes.core.domain.appstate.repository.AppStateRepositoryInterface
import org.koin.dsl.module
import kotlin.time.ExperimentalTime

@OptIn(ExperimentalTime::class)
@KoverExclude
fun appStateModule() =
    module {
        single<AppStateRepositoryInterface> {
            AppStateRepository(
                appStateDataSource = get(),
                dependencyDataSource = get(),
                cityBikEsRequestCounter = get(),
                scope = get(),
            )
        }
        single { GetTabSelectionFlowUseCase(repository = get()) }
        single { IsFavoriteListInEditModeUseCase(repository = get()) }
        single { SetIsFavoriteListInEditModeUseCase(repository = get()) }
        single { SetEditingFavoriteIdUseCase(repository = get()) }
        single { GetEditingFavoriteIdUseCase(repository = get()) }
        single {
            GetMobilityNetworkStationListLastUpdatedInstantUseCase(
                appStateRepository = get(),
            )
        }
        single {
            GetMobilityNetworkStationListAgeDurationUseCase(
                appStateRepository = get(),
            )
        }
        single {
            IsNetworkRequestInFlightUseCase(
                appStateRepository = get(),
            )
        }
        single {
            IsMobilityNetworkStatusOutdatedUseCase(
                getMobilityNetworkStationListAgeDurationUseCase = get(),
            )
        }
        single { SetTabSelectionUseCase(repository = get()) }
        single { GetOriginStationFilterActiveFlowUseCase(repository = get()) }
        single { SetOriginStationFilterActiveUseCase(repository = get()) }
        single {
            ClearTripUseCase(
                setTripDestinationUseCase = get(),
                setTripDestinationStationUseCase = get(),
                setTripOriginStationUseCase = get(),
            )
        }
        single { GetDependencyListUseCase(appStateRepository = get()) }
        single { GetOdblLicenseUseCase(appStateRepository = get()) }
        single { GetApache2LicenseUseCase(appStateRepository = get()) }
    }
