/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 07, 2025 by nackko.
 */

package city.ludos.findmybikes.feature.vehiclelist.di

import city.ludos.findmybikes.core.annotation.KoverExclude
import city.ludos.findmybikes.feature.vehiclelist.data.DefaultRowStylingStrategy
import city.ludos.findmybikes.feature.vehiclelist.domain.usecase.GetRowStylingUseCase
import city.ludos.findmybikes.feature.vehiclelist.domain.usecase.RowStylingStrategy
import org.koin.dsl.module

@KoverExclude
fun vehicleListModule() =
    module {
        single<RowStylingStrategy> { DefaultRowStylingStrategy() }
        single { GetRowStylingUseCase(stylingStrategy = get()) }
    }
