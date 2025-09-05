/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on September 05, 2025 by nackko.
 */

package city.ludos.findmybikes.framework.device.di

import city.ludos.findmybikes.core.annotation.KoverExclude
import city.ludos.findmybikes.framework.device.location.di.locationModule

@KoverExclude
fun deviceModule() =
    listOf(
        locationModule(),
    )
