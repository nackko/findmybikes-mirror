/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on August 01, 2025 by nackko.
 */

package city.ludos.findmybikes.feature.map.domain.entity

import city.ludos.findmybikes.core.annotation.KoverExclude

@KoverExclude
data class CameraPadding(
    val top: Int,
    val bottom: Int,
    val start: Int,
    val end: Int,
) {
    @KoverExclude
    data class DirectionalCameraPadding(
        val top: Int,
        val bottom: Int,
        val left: Int,
        val right: Int,
    )
}

fun CameraPadding.toDirectionalCameraPadding(isLeftToRight: Boolean): CameraPadding.DirectionalCameraPadding =
    if (isLeftToRight) {
        CameraPadding.DirectionalCameraPadding(
            top = top,
            bottom = bottom,
            left = start,
            right = end,
        )
    } else {
        CameraPadding.DirectionalCameraPadding(
            top = top,
            bottom = bottom,
            left = end,
            right = start,
        )
    }
