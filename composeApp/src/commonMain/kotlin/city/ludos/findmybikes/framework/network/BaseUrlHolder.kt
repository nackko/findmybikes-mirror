/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 07, 2025 by nackko.
 */

package city.ludos.findmybikes.framework.network

import city.ludos.findmybikes.BuildKonfig.CITYBIK_ES_BASE_URL
import kotlin.concurrent.Volatile

object BaseUrlHolder {
    @Volatile
    var baseUrl: String = CITYBIK_ES_BASE_URL
}
