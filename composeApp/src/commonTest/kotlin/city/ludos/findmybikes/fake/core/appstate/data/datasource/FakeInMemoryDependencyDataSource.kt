/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on August 23, 2025 by nackko.
 */

package city.ludos.findmybikes.fake.core.appstate.data.datasource

import city.ludos.findmybikes.core.appstate.data.datasource.DependencyDataSource
import city.ludos.findmybikes.core.domain.appstate.entity.Dependency

internal class FakeInMemoryDependencyDataSource(
    val initialValue: List<Dependency> = emptyList(),
) : DependencyDataSource {
    override suspend fun fetchDependencies(): List<Dependency> = initialValue

    override suspend fun fetchOdblLicense(): String = ""

    override suspend fun fetchApache2License(): String = ""
}
