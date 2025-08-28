/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on August 28, 2025 by nackko.
 */

package city.ludos.findmybikes.framework.network

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update

class ActiveNetworkRequestCounter {
    private val _inFlight = MutableStateFlow(0)
    val inFlight: StateFlow<Int> get() = _inFlight

    fun increase() = _inFlight.update { it + 1 }

    fun decrease() = _inFlight.update { (it - 1).coerceAtLeast(0) }

    val isNetworkBusy = inFlight.map { it > 0 }.distinctUntilChanged()
}
