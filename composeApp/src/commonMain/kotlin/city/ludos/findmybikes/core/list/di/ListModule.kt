/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on August 03, 2025 by nackko.
 */

package city.ludos.findmybikes.core.list.di

import city.ludos.findmybikes.core.annotation.KoverExclude
import city.ludos.findmybikes.core.domain.list.usecase.GetRowStylingUseCase
import city.ludos.findmybikes.core.domain.list.usecase.RowStylingStrategy
import city.ludos.findmybikes.core.list.data.DefaultRowStylingStrategy
import org.koin.dsl.module

@KoverExclude
fun listModule() =
    module {
        single<RowStylingStrategy> { DefaultRowStylingStrategy() }
        single { GetRowStylingUseCase(stylingStrategy = get()) }
    }
