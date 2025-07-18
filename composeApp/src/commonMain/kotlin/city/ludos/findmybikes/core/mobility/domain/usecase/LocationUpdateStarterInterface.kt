/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 17, 2025 by nackko.
 */

package city.ludos.findmybikes.core.mobility.domain.usecase

fun interface LocationUpdateStarterInterface {
    suspend fun startLocationUpdate(intervalMillis: Long)
}
