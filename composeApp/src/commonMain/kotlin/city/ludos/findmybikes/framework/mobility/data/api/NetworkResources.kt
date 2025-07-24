/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 09, 2025 by nackko.
 */

package city.ludos.findmybikes.framework.mobility.data.api

import city.ludos.findmybikes.core.annotation.KoverExclude
import io.ktor.resources.Resource

@KoverExclude
@Resource(path = "v2/networks/bixi-montreal")
object BixiMontrealResource

@KoverExclude
@Resource(path = "v2/networks")
object NetworkListResource
