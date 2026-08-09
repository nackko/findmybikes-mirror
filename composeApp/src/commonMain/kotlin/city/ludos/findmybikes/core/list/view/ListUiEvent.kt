/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on October 01, 2025 by nackko.
 */

package city.ludos.findmybikes.core.list.view

import city.ludos.findmybikes.core.annotation.KoverExclude

@KoverExclude
internal sealed class ListUiEvent {
    @KoverExclude
    data class ScrollRoulette(
        val targetIndex: Int,
        val isAnimated: Boolean,
    ) : ListUiEvent()
}
