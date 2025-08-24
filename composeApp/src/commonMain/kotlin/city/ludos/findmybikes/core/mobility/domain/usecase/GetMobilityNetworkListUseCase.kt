/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 07, 2025 by nackko.
 */

package city.ludos.findmybikes.core.mobility.domain.usecase

import city.ludos.findmybikes.BuildKonfig
import city.ludos.findmybikes.core.domain.appstate.repository.AppStateRepositoryInterface
import city.ludos.findmybikes.core.mobility.domain.repository.MobilityRepositoryInterface
import co.touchlab.kermit.Logger
import kotlin.time.Clock
import kotlin.time.ExperimentalTime

class GetMobilityNetworkListUseCase(
    private val mobilityRepository: MobilityRepositoryInterface,
    private val appStateRepository: AppStateRepositoryInterface,
) {
    @OptIn(ExperimentalTime::class)
    suspend operator fun invoke() =
        mobilityRepository
            .getMobilityNetworkList(
                allowLocalData =
                    appStateRepository
                        .getMobilityNetworkListLastUpdated()
                        ?.let { lastUpdatedInstant ->
                            val dataAge = Clock.System.now() - lastUpdatedInstant
                            Logger.d("dataAge: $dataAge")
                            dataAge.inWholeSeconds < BuildKonfig.MOBILITY_NETWORK_LIST_TTL_SECONDS
                        } ?: false,
            ).onSuccess { _ ->
                appStateRepository.setMobilityNetworkListLastUpdatedAsNow()
            }
}
