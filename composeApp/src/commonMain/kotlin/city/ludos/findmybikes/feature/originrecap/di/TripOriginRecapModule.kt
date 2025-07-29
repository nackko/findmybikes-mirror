/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 28, 2025 by nackko.
 */

package city.ludos.findmybikes.feature.originrecap.di

import city.ludos.findmybikes.core.annotation.KoverExclude
import city.ludos.findmybikes.feature.originrecap.data.DefaultTripOriginRecapStylingStrategy
import city.ludos.findmybikes.feature.originrecap.domain.usecase.GetTripOriginRecapStylingUseCase
import city.ludos.findmybikes.feature.originrecap.domain.usecase.TripOriginRecapStylingStrategy
import org.koin.dsl.module

@KoverExclude
fun tripOriginRecapModule() =
    module {
        single<TripOriginRecapStylingStrategy> { DefaultTripOriginRecapStylingStrategy() }
        single { GetTripOriginRecapStylingUseCase(stylingStrategy = get()) }
    }
