/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on September 04, 2025 by nackko.
 */

package city.ludos.findmybikes.core.mobility.domain.usecase

import city.ludos.findmybikes.core.annotation.KoverExclude
import city.ludos.findmybikes.core.location.domain.entity.TripLeg

@KoverExclude
actual fun initializeNavigationAppContext(platformContext: Any?) {
    // no op
}

@KoverExclude
actual fun openNavigationApp(leg: TripLeg.Defined) {
    // no op
}
