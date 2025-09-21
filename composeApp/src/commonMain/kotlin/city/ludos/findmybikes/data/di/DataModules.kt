/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on September 20, 2025 by nackko.
 */

package city.ludos.findmybikes.data.di

import city.ludos.findmybikes.core.annotation.KoverExclude
import city.ludos.findmybikes.data.local.database.di.databaseModule

@KoverExclude
fun dataModules(platformContext: Any?) =
    listOf(
        databaseModule(platformContext = platformContext),
    )
