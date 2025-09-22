/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 07, 2025 by nackko.
 */

package city.ludos.findmybikes.framework.network.di

import city.ludos.findmybikes.core.annotation.KoverExclude
import city.ludos.findmybikes.framework.network.config.di.configModule
import city.ludos.findmybikes.framework.network.location.di.locationModule
import city.ludos.findmybikes.framework.network.mobility.di.mobilityModule

@KoverExclude
fun networkModule() =
    listOf(
        configModule(),
        locationModule(),
        mobilityModule(),
    )

const val CITYBIKES_HTTP_CLIENT_NAME = "citybikes"
const val NOMINATIM_HTTP_CLIENT_NAME = "nominatim"
const val HERE_HTTP_CLIENT_NAME = "here"
