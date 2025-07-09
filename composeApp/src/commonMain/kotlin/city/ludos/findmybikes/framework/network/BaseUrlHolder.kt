/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 07, 2025 by nackko.
 */

package city.ludos.findmybikes.framework.network

import kotlin.concurrent.Volatile

object BaseUrlHolder {
    @Volatile
    var baseUrl: String = "https://api.citybik.es/v2" // todo: FMB-25 -- use buildKonfig to retrieve this value
}
