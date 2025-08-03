/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 25, 2025 by nackko.
 */

package city.ludos.findmybikes.core.mobility.domain.usecase

import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first

class LoadNearestMobilityNetworkStatusUseCase(
    private val getLocationUseCase: GetUserOriginFlowUseCase,
    private val getMobilityNetworkListUseCase: GetMobilityNetworkListUseCase,
    private val getNearestMobilityNetworkIdUseCase: GetNearestMobilityNetworkIdUseCase,
    private val setCurrentMobilityNetworkIdUseCase: SetCurrentMobilityNetworkIdUseCase,
    private val refreshMobilityNetworkStatusUseCase: RefreshMobilityNetworkStatusUseCase,
) {
    suspend operator fun invoke(): Result<Unit> =
        runCatching {
            coroutineScope {
                val locationDeferred =
                    async {
                        getLocationUseCase()
                            .filterNotNull()
                            .first { result -> result.isSuccess }
                            .getOrThrow()
                    }

                val networkListResultDeferred =
                    async {
                        getMobilityNetworkListUseCase()
                    }

                val originUser = locationDeferred.await()
                val networkListResult = networkListResultDeferred.await()

                networkListResult.fold(
                    onSuccess = { networkList ->
                        val nearestId =
                            getNearestMobilityNetworkIdUseCase(
                                networkList = networkList,
                                userCoordinates = originUser.coordinates,
                            )
                        setCurrentMobilityNetworkIdUseCase(
                            mobilityNetworkId = nearestId,
                        )
                        refreshMobilityNetworkStatusUseCase(mobilityNetworkId = nearestId)
                    },
                    onFailure = { exception ->
                        throw exception
                    },
                )
            }
        }
}
