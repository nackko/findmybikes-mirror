/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 12, 2025 by nackko.
 */

package city.ludos.findmybikes.core.design.layout

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import city.ludos.findmybikes.core.annotation.KoverExclude

@KoverExclude
internal object CornerRadius {
    val None = 0.dp

    @Suppress("unused")
    fun none(): RoundedCornerShape = RoundedCornerShape(size = None)

    private val ExtraSmall = 4.dp

    fun extraSmall(): RoundedCornerShape = RoundedCornerShape(size = ExtraSmall)

    private val Small = 8.dp

    fun small(): RoundedCornerShape = RoundedCornerShape(size = Small)

    private val Medium = 12.dp

    @Suppress("unused")
    fun medium(): RoundedCornerShape = RoundedCornerShape(size = Medium)

    private val Large = 16.dp

    fun large(): RoundedCornerShape = RoundedCornerShape(size = Large)

    val ExtraLarge = 24.dp

    fun extraLarge(): RoundedCornerShape = RoundedCornerShape(size = ExtraLarge)

    private val Rounded = 48.dp

    fun rounded(): RoundedCornerShape = RoundedCornerShape(size = Rounded)

    fun custom(
        topStart: Dp,
        topEnd: Dp,
        bottomStart: Dp,
        bottomEnd: Dp,
    ): RoundedCornerShape =
        RoundedCornerShape(
            topStart = topStart,
            topEnd = topEnd,
            bottomEnd = bottomStart,
            bottomStart = bottomEnd,
        )

    val values =
        setOf(
            ExtraSmall,
            Small,
            Medium,
            Large,
            ExtraLarge,
            Rounded,
        )
}

@KoverExclude
internal object Shapes {
    val Shapes =
        Shapes(
            extraSmall = CornerRadius.extraSmall(),
            small = CornerRadius.small(),
            medium = CornerRadius.large(),
            large = CornerRadius.extraLarge(),
            extraLarge = CornerRadius.rounded(),
        )
}
