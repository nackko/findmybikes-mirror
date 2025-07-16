/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 15, 2025 by nackko.
 */

package city.ludos.findmybikes.core.mobility.domain.repository

import city.ludos.findmybikes.core.common.entity.Coordinates
import kotlinx.coroutines.flow.Flow

fun interface LocationRepositoryInterface {
    fun getLocationFlow(): Flow<Result<Coordinates>>
}
