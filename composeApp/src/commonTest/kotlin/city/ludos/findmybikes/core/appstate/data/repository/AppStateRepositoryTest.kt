/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 26, 2025 by nackko.
 */

package city.ludos.findmybikes.core.appstate.data.repository

import city.ludos.findmybikes.core.domain.appstate.entity.TabSelection
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals

class AppStateRepositoryTest {
    @Test
    fun `tabSelection flow emits default DESTINATION value`() =
        runTest {
            val repository = AppStateRepository()

            assertEquals(TabSelection.DESTINATION, repository.tabSelection.value)
        }

    @Test
    fun `tabSelection flow updates value when set`() =
        runTest {
            val repository = AppStateRepository()

            repository.setTabSelection(TabSelection.ORIGIN)

            assertEquals(TabSelection.ORIGIN, repository.tabSelection.value)
        }
}
