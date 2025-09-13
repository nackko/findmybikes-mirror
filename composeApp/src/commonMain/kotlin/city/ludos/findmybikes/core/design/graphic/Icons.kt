/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 31, 2025 by nackko.
 */

package city.ludos.findmybikes.core.design.graphic

import city.ludos.findmybikes.core.annotation.KoverExclude
import findmybikes.composeapp.generated.resources.Res
import findmybikes.composeapp.generated.resources.down_arrow_in_tray
import findmybikes.composeapp.generated.resources.icon_action_add_favorite
import findmybikes.composeapp.generated.resources.icon_action_biking_directions
import findmybikes.composeapp.generated.resources.icon_action_clear
import findmybikes.composeapp.generated.resources.icon_action_confirm
import findmybikes.composeapp.generated.resources.icon_action_edit
import findmybikes.composeapp.generated.resources.icon_action_walking_directions
import findmybikes.composeapp.generated.resources.icon_drag_handle
import findmybikes.composeapp.generated.resources.icon_garbage_can
import findmybikes.composeapp.generated.resources.icon_inverse_pin_a
import findmybikes.composeapp.generated.resources.icon_inverse_pin_b
import findmybikes.composeapp.generated.resources.icon_inverse_pin_favorite
import findmybikes.composeapp.generated.resources.icon_inverse_pin_search
import findmybikes.composeapp.generated.resources.icon_my_location
import findmybikes.composeapp.generated.resources.icon_pin_a
import findmybikes.composeapp.generated.resources.icon_pin_a_origin_recap
import findmybikes.composeapp.generated.resources.icon_pin_b
import findmybikes.composeapp.generated.resources.icon_pin_favorite
import findmybikes.composeapp.generated.resources.icon_pin_search
import findmybikes.composeapp.generated.resources.icon_walk

@KoverExclude
object Icons {
    object Action {
        val edit = Res.drawable.icon_action_edit
        val done = Res.drawable.icon_action_confirm
        val save = Res.drawable.down_arrow_in_tray

        val drag = Res.drawable.icon_drag_handle
        val delete = Res.drawable.icon_garbage_can
        val walk = Res.drawable.icon_walk
        val clear = Res.drawable.icon_action_clear
        val addFavorite = Res.drawable.icon_action_add_favorite
        val walkingDirection = Res.drawable.icon_action_walking_directions
        val bikingDirection = Res.drawable.icon_action_biking_directions
    }

    object Pin {
        object A {
            val default = Res.drawable.icon_pin_a
            val inverse = Res.drawable.icon_inverse_pin_a
            val originRecap = Res.drawable.icon_pin_a_origin_recap
        }

        object B {
            val default = Res.drawable.icon_pin_b
            val inverse = Res.drawable.icon_inverse_pin_b
        }

        object Search {
            val default = Res.drawable.icon_pin_search
            val inverse = Res.drawable.icon_inverse_pin_search
        }

        object Favorite {
            val default = Res.drawable.icon_pin_favorite
            val inverse = Res.drawable.icon_inverse_pin_favorite
        }
    }

    val myLocationTripRecap = Res.drawable.icon_my_location
}
