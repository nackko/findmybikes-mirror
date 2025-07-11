/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 11, 2025 by nackko.
 */

package city.ludos.findmybikes.feature.vehiclelist.di

import city.ludos.findmybikes.core.annotation.KoverExclude
import city.ludos.findmybikes.feature.vehiclelist.view.VehicleListViewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

@KoverExclude
fun vehicleListModule() =
    module {
        viewModelOf(constructor = ::VehicleListViewModel)
    }
