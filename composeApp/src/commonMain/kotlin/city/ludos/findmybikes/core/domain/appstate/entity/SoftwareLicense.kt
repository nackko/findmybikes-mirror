/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on October 06, 2025 by nackko.
 */

package city.ludos.findmybikes.core.domain.appstate.entity

import city.ludos.findmybikes.core.annotation.KoverExclude

@KoverExclude
data class SoftwareLicense(
    val name: String,
    val content: String?,
)
