/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 31, 2025 by nackko.
 */

package city.ludos.findmybikes.core.design.graphic

import city.ludos.findmybikes.core.annotation.KoverExclude
import findmybikes.composeapp.generated.resources.Res
import findmybikes.composeapp.generated.resources.icon_action_biking_directions
import findmybikes.composeapp.generated.resources.icon_action_clear
import findmybikes.composeapp.generated.resources.icon_action_walking_directions
import findmybikes.composeapp.generated.resources.icon_inverse_pin_a
import findmybikes.composeapp.generated.resources.icon_inverse_pin_b
import findmybikes.composeapp.generated.resources.icon_inverse_pin_search
import findmybikes.composeapp.generated.resources.icon_my_location
import findmybikes.composeapp.generated.resources.icon_pin_a
import findmybikes.composeapp.generated.resources.icon_pin_a_origin_recap
import findmybikes.composeapp.generated.resources.icon_pin_b
import findmybikes.composeapp.generated.resources.icon_pin_search
import findmybikes.composeapp.generated.resources.icon_walk

@KoverExclude
object Icons {
    @KoverExclude
    val walk = Res.drawable.icon_walk
    val clear = Res.drawable.icon_action_clear
    val pinA = Res.drawable.icon_pin_a
    val inversePinA = Res.drawable.icon_inverse_pin_a
    val pinB = Res.drawable.icon_pin_b
    val inversePinB = Res.drawable.icon_inverse_pin_b
    val pinSearch = Res.drawable.icon_pin_search
    val inversePinSearch = Res.drawable.icon_inverse_pin_search
    val pinAOriginRecap = Res.drawable.icon_pin_a_origin_recap
    val myLocationTripRecap = Res.drawable.icon_my_location
    val walkingDirection = Res.drawable.icon_action_walking_directions
    val bikingDirection = Res.drawable.icon_action_biking_directions
}
