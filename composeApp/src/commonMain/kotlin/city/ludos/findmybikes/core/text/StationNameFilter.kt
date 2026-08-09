/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on August 08, 2026 by nackko.
 */

package city.ludos.findmybikes.core.text

internal fun String.normalizeStationNameFilter(): String = trim().lowercase().foldDiacritics()

internal fun String.matchesStationNameFilter(filter: String): Boolean =
    normalizeStationNameFilter().contains(other = filter.normalizeStationNameFilter())
