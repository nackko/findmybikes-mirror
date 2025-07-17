/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 07, 2025 by nackko.
 */

package city.ludos.findmybikes.feature.originlist.di

import city.ludos.findmybikes.core.annotation.KoverExclude
import city.ludos.findmybikes.feature.originlist.data.DefaultRowStylingStrategy
import city.ludos.findmybikes.feature.originlist.domain.usecase.GetRowStylingUseCase
import city.ludos.findmybikes.feature.originlist.domain.usecase.RowStylingStrategy
import org.koin.dsl.module

@KoverExclude
fun originListModule() =
    module {
        single<RowStylingStrategy> { DefaultRowStylingStrategy() }
        single { GetRowStylingUseCase(stylingStrategy = get()) }
    }
