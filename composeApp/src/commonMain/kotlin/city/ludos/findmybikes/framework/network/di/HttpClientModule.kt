/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 07, 2025 by nackko.
 */

package city.ludos.findmybikes.framework.network.di

import city.ludos.findmybikes.core.annotation.KoverExclude
import city.ludos.findmybikes.framework.network.configure
import io.ktor.client.HttpClient
import org.koin.dsl.module

@KoverExclude
fun httpClientModule() =
    module {
        single {
            HttpClient {
                configure()
            }
        }
    }
