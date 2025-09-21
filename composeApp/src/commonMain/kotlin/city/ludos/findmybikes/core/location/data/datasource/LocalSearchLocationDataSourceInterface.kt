/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on August 29, 2025 by nackko.
 */

package city.ludos.findmybikes.core.location.data.datasource

import city.ludos.findmybikes.core.mobility.domain.entity.Station

fun interface LocalSearchLocationDataSourceInterface {
    suspend fun searchStationByNameContains(
        networkId: String,
        query: String,
    ): List<Station>
}

internal fun escapeForSearch(query: String): String =
    query
        .replace("\\", "\\\\")
        .replace("%", "\\%")
        .replace("_", "\\_")

expect fun foldForSearch(toFold: String): String

internal val DIACRITICS_REGEX = Regex("""\p{M}+""")
