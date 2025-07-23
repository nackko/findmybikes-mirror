/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 23, 2025 by nackko.
 */

package city.ludos.findmybikes.feature.map

fun ClosedFloatingPointRange<Float>.map(
    value: Float,
    targetRange: ClosedFloatingPointRange<Float>,
): Float = (value - start) * (targetRange.endInclusive - targetRange.start) / (endInclusive - start) + targetRange.start

const val MAX_ZOOM_OUT = 13.75f
const val MAX_ZOOM_IN = 21.0f
const val MIN_RADIUS = 1.0f // px
const val MAX_RADIUS = 50.0f // px
