/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on September 05, 2025 by nackko.
 */

package city.ludos.findmybikes.framework.network.location.api

import city.ludos.findmybikes.core.annotation.KoverExclude
import io.ktor.resources.Resource

@KoverExclude
@Resource(path = "search")
data class NominatimSearchResource(
    val q: String,
    val format: String = "jsonv2",
    val addressdetails: String = "1",
)
