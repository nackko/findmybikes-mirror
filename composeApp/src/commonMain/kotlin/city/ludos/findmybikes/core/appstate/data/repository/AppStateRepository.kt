/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 26, 2025 by nackko.
 */

package city.ludos.findmybikes.core.appstate.data.repository

import city.ludos.findmybikes.core.domain.appstate.entity.TabSelection
import city.ludos.findmybikes.core.domain.appstate.entity.TabSelection.DESTINATION
import city.ludos.findmybikes.core.domain.appstate.repository.AppStateRepositoryInterface
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class AppStateRepository : AppStateRepositoryInterface {
    private val _tabSelection: MutableStateFlow<TabSelection> = MutableStateFlow(DESTINATION)

    override val tabSelection: StateFlow<TabSelection> = _tabSelection

    override fun setTabSelection(tabSelection: TabSelection) {
        _tabSelection.value = tabSelection
    }
}
