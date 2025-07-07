/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 07, 2025 by nackko.
 */

package city.ludos.findmybikes.core.bikesystem.data.repository

import city.ludos.findmybikes.core.bikesystem.domain.repository.BikeSystemRepositoryInterface

class BikeSystemRepository : BikeSystemRepositoryInterface {
    override suspend fun getStatus(): String = "{}"
}
