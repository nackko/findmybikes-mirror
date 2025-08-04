/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 14, 2025 by nackko.
 */

package city.ludos.findmybikes.fake.feature.originlist.ui

import city.ludos.findmybikes.core.list.ui.ListItemUiModel

fun dummyListItemList() =
    listOf(
        ListItemUiModel(
            duration = "2",
            name = "Station 1",
            id = "id1",
            availabilityCount = 4,
        ),
        ListItemUiModel(
            duration = "12",
            name = "Station 2",
            id = "id2",
            availabilityCount = 3,
        ),
        ListItemUiModel(
            duration = "10",
            name = "Station Three",
            id = "id3",
            availabilityCount = 0,
        ),
    )
