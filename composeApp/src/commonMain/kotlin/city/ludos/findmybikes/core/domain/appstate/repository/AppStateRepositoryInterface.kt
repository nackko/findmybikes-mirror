/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 26, 2025 by nackko.
 */

package city.ludos.findmybikes.core.domain.appstate.repository

import city.ludos.findmybikes.core.domain.appstate.entity.TabSelection
import kotlinx.coroutines.flow.StateFlow

interface AppStateRepositoryInterface {
    val tabSelection: StateFlow<TabSelection>

    fun setTabSelection(tabSelection: TabSelection)
}
