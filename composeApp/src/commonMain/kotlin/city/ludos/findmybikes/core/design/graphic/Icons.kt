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
import findmybikes.composeapp.generated.resources.heart_in_circle
import findmybikes.composeapp.generated.resources.icon_checkmark
import findmybikes.composeapp.generated.resources.icon_crayon
import findmybikes.composeapp.generated.resources.icon_cross
import findmybikes.composeapp.generated.resources.icon_directions_bike
import findmybikes.composeapp.generated.resources.icon_directions_walk
import findmybikes.composeapp.generated.resources.icon_garbage_can
import findmybikes.composeapp.generated.resources.icon_hamburger
import findmybikes.composeapp.generated.resources.icon_heart_outline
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

    val favoriteBackground = Res.drawable.heart_in_circle

    object Action {
        val walk = Res.drawable.icon_walk

        val clear = Res.drawable.icon_cross

        object Favorite {
            val add = Res.drawable.icon_heart_outline
        }

        object Edit {
            val begin = Res.drawable.icon_crayon
            val done = Res.drawable.icon_checkmark
            val save = Res.drawable.down_arrow_in_tray
            val discard = Res.drawable.icon_cross
            val drag = Res.drawable.icon_hamburger
            val delete = Res.drawable.icon_garbage_can
        }
    }

    object Directions {
        val walking = Res.drawable.icon_directions_walk
        val biking = Res.drawable.icon_directions_bike
        val myLocation = Res.drawable.icon_my_location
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
}
