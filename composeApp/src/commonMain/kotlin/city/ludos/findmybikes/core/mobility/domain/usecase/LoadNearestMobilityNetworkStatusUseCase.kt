/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 25, 2025 by nackko.
 */

package city.ludos.findmybikes.core.mobility.domain.usecase

import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.mapNotNull

class LoadNearestMobilityNetworkStatusUseCase(
    private val getLocationUseCase: GetUserOriginFlowUseCase,
    private val getMobilityNetworkListUseCase: GetMobilityNetworkListUseCase,
    private val getNearestMobilityNetworkDetailsUseCase: GetNearestMobilityNetworkDetailsUseCase,
    private val setCurrentMobilityNetworkDetailsUseCase: SetCurrentMobilityNetworkDetailsUseCase,
    private val refreshMobilityNetworkStatusUseCase: RefreshMobilityNetworkStatusUseCase,
) {
    suspend operator fun invoke(): Result<Unit> =
        runCatching {
            coroutineScope {
                val locationDeferred =
                    async {
                        getLocationUseCase()
                            .mapNotNull { it.getOrNull() }
                            .first()
                    }

                val networkListResultDeferred =
                    async {
                        getMobilityNetworkListUseCase()
                    }

                val originUser = locationDeferred.await()
                val networkListResult = networkListResultDeferred.await()

                networkListResult.fold(
                    onSuccess = { networkList ->
                        val nearestMobilityNetwork =
                            getNearestMobilityNetworkDetailsUseCase(
                                networkList = networkList,
                                userCoordinates = originUser.coordinates,
                            )
                        setCurrentMobilityNetworkDetailsUseCase(
                            mobilityNetworkDetails = nearestMobilityNetwork,
                        )
                        refreshMobilityNetworkStatusUseCase(
                            allowLocalData = true,
                            mobilityNetworkId = nearestMobilityNetwork.id,
                        )
                    },
                    onFailure = { exception ->
                        throw exception
                    },
                )
            }
        }
}
