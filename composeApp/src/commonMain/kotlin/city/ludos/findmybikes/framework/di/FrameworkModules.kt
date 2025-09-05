/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 08, 2025 by nackko.
 */

package city.ludos.findmybikes.framework.di

import city.ludos.findmybikes.core.annotation.KoverExclude
import city.ludos.findmybikes.framework.database.di.databaseModule
import city.ludos.findmybikes.framework.device.di.deviceModule
import city.ludos.findmybikes.framework.network.di.networkModule

@KoverExclude
fun frameworkModules() =
    listOf(
        databaseModule(),
        deviceModule(),
        networkModule(),
    )
