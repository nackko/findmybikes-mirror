/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on September 04, 2025 by nackko.
 */

package city.ludos.findmybikes.core.mobility.domain.usecase

import city.ludos.findmybikes.core.location.domain.entity.TripLeg.Defined

// platform hooks
expect fun initializeNavigationAppContext(platformContext: Any?)

expect fun openNavigationApp(leg: Defined)

// injectable function type for easier testing
typealias NavigationOpener = (Defined) -> Unit

class OpenNavigationAppUseCase(
    private val opener: NavigationOpener = ::openNavigationApp,
) {
    operator fun invoke(tripLeg: Defined) {
        opener(tripLeg)
    }
}
