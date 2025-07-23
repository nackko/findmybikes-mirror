/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 07, 2025 by nackko.
 */

package city.ludos.findmybikes.core.mobility.domain.repository

import city.ludos.findmybikes.core.mobility.domain.entity.MobilityNetwork
import kotlinx.coroutines.flow.StateFlow

interface MobilityRepositoryInterface {
    val statusFlow: StateFlow<Result<MobilityNetwork>>

    suspend fun refreshStatus()
}
