/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on October 06, 2025 by nackko.
 */

package city.ludos.findmybikes.core.appstate.data.datasource

import city.ludos.findmybikes.core.domain.appstate.entity.Dependency

interface DependencyDataSource {
    suspend fun fetchDependencies(): List<Dependency>

    suspend fun fetchOdblLicense(): String

    suspend fun fetchApache2License(): String
}
