/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 08, 2025 by nackko.
 */

package city.ludos.findmybikes.feature.di

import city.ludos.findmybikes.core.annotation.KoverExclude
import city.ludos.findmybikes.feature.map.di.mapModule
import city.ludos.findmybikes.feature.originlist.di.originListModule
import city.ludos.findmybikes.feature.originrecap.di.tripOriginRecapModule

@KoverExclude
fun featureModules() =
    listOf(
        originListModule(),
        mapModule(),
        tripOriginRecapModule(),
    )
