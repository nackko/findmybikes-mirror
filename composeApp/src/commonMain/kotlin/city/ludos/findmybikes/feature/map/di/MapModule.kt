/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 22, 2025 by nackko.
 */

package city.ludos.findmybikes.feature.map.di

import city.ludos.findmybikes.core.annotation.KoverExclude
import city.ludos.findmybikes.feature.map.data.DefaultMarkerStylingStrategy
import city.ludos.findmybikes.feature.map.domain.usecase.GetMarkerStylingUseCase
import city.ludos.findmybikes.feature.map.domain.usecase.MarkerStylingStrategy
import org.koin.dsl.module

@KoverExclude
fun mapModule() =
    module {
        single<MarkerStylingStrategy> { DefaultMarkerStylingStrategy() }
        single { GetMarkerStylingUseCase(stylingStrategy = get()) }
    }
