/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on October 06, 2025 by nackko.
 */

package city.ludos.findmybikes.core.domain.appstate.entity

import city.ludos.findmybikes.core.annotation.KoverExclude

@KoverExclude
data class Dependency(
    val id: String,
    val name: String,
    val description: String?,
    val version: String?,
    val copyright: String,
    val website: String?,
    val licenseList: List<SoftwareLicense>,
)
