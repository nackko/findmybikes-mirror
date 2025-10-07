/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 31, 2025 by nackko.
 */

package city.ludos.findmybikes.core.design.graphic

import city.ludos.findmybikes.core.annotation.KoverExclude
import findmybikes.composeapp.generated.resources.Res
import findmybikes.composeapp.generated.resources.app_logo
import findmybikes.composeapp.generated.resources.heart_in_circle
import findmybikes.composeapp.generated.resources.icon_arrow_loop
import findmybikes.composeapp.generated.resources.icon_arrow_pointing_down
import findmybikes.composeapp.generated.resources.icon_arrow_pointing_right
import findmybikes.composeapp.generated.resources.icon_arrow_pointing_up
import findmybikes.composeapp.generated.resources.icon_arrow_pointing_up_and_down
import findmybikes.composeapp.generated.resources.icon_bike
import findmybikes.composeapp.generated.resources.icon_bike_dashed
import findmybikes.composeapp.generated.resources.icon_checkmark
import findmybikes.composeapp.generated.resources.icon_crayon
import findmybikes.composeapp.generated.resources.icon_cross
import findmybikes.composeapp.generated.resources.icon_directions_bike
import findmybikes.composeapp.generated.resources.icon_directions_walk
import findmybikes.composeapp.generated.resources.icon_garbage_can
import findmybikes.composeapp.generated.resources.icon_heart_outline
import findmybikes.composeapp.generated.resources.icon_i_in_circle
import findmybikes.composeapp.generated.resources.icon_inverse_bike
import findmybikes.composeapp.generated.resources.icon_inverse_pin_down
import findmybikes.composeapp.generated.resources.icon_inverse_pin_favorite
import findmybikes.composeapp.generated.resources.icon_inverse_pin_search
import findmybikes.composeapp.generated.resources.icon_inverse_pin_up
import findmybikes.composeapp.generated.resources.icon_magnifying_minus
import findmybikes.composeapp.generated.resources.icon_magnifying_plus
import findmybikes.composeapp.generated.resources.icon_my_location
import findmybikes.composeapp.generated.resources.icon_pin_down
import findmybikes.composeapp.generated.resources.icon_pin_favorite
import findmybikes.composeapp.generated.resources.icon_pin_search
import findmybikes.composeapp.generated.resources.icon_pin_up
import findmybikes.composeapp.generated.resources.icon_triangle_pointing_right
import findmybikes.composeapp.generated.resources.icon_two_horizontal_lines
import findmybikes.composeapp.generated.resources.icon_walk

@KoverExclude
object Icons {
    val appLogo = Res.drawable.app_logo
    val favoriteBackground = Res.drawable.heart_in_circle

    object Action {
        val info = Res.drawable.icon_i_in_circle
        val walk = Res.drawable.icon_walk

        val clear = Res.drawable.icon_cross

        val refresh = Res.drawable.icon_arrow_loop

        val expand = Res.drawable.icon_arrow_pointing_down

        val collapse = Res.drawable.icon_arrow_pointing_up

        val openLink = Res.drawable.icon_arrow_pointing_right

        object Favorite {
            val add = Res.drawable.icon_heart_outline
        }

        object Edit {
            val begin = Res.drawable.icon_crayon
            val save = Res.drawable.icon_checkmark
            val discard = Res.drawable.icon_cross
            val drag = Res.drawable.icon_two_horizontal_lines
            val delete = Res.drawable.icon_garbage_can
        }
    }

    object Roulette {
        val scroll = Res.drawable.icon_arrow_pointing_up_and_down
        val startRowHighlighter = Res.drawable.icon_triangle_pointing_right
        val zoomIn = Res.drawable.icon_magnifying_plus
        val zoomOut = Res.drawable.icon_magnifying_minus
    }

    object Directions {
        val walking = Res.drawable.icon_directions_walk
        val biking = Res.drawable.icon_directions_bike
        val myLocation = Res.drawable.icon_my_location
    }

    object Bike {
        object Plain {
            val default = Res.drawable.icon_bike
            val inverse = Res.drawable.icon_inverse_bike
        }

        object Dashed {
            val default = Res.drawable.icon_bike_dashed
        }
    }

    object Pin {
        object Origin {
            val default = Res.drawable.icon_pin_up
            val inverse = Res.drawable.icon_inverse_pin_up

            object Path {
                const val DEFAULT = "files/icon_pin_up_black.png"
                const val INVERSE = "files/icon_pin_up_white.png"
            }
        }

        object Destination {
            val default = Res.drawable.icon_pin_down
            val inverse = Res.drawable.icon_inverse_pin_down

            object Path {
                const val DEFAULT = "files/icon_pin_down_black.png"
                const val INVERSE = "files/icon_pin_down_white.png"
            }
        }

        object Search {
            val default = Res.drawable.icon_pin_search
            val inverse = Res.drawable.icon_inverse_pin_search

            object Path {
                const val DEFAULT = "files/icon_pin_search_black.png"
                const val INVERSE = "files/icon_pin_search_white.png"
            }
        }

        object Favorite {
            val default = Res.drawable.icon_pin_favorite
            val inverse = Res.drawable.icon_inverse_pin_favorite

            object Path {
                const val DEFAULT = "files/icon_pin_favorite_black.png"
                const val INVERSE = "files/icon_pin_favorite_white.png"
            }

            object Station {
                object Path {
                    const val DEFAULT = "files/icon_favorite_black.png"
                    const val INVERSE = "files/icon_favorite_white.png"
                }
            }
        }
    }
}
