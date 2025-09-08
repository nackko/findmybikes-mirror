/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on September 07, 2025 by nackko.
 */

package city.ludos.findmybikes.framework.database.adapter.di

import city.ludos.findmybikes.core.annotation.KoverExclude
import city.ludos.findmybikes.core.data.database.Favorite_address
import city.ludos.findmybikes.core.data.database.Favorite_base
import city.ludos.findmybikes.core.data.database.Favorite_place
import city.ludos.findmybikes.framework.database.adapter.AddressAdapter
import city.ludos.findmybikes.framework.database.adapter.FavoriteTypeAdapter
import org.koin.dsl.module

@KoverExclude
fun adapterModule() =
    module {
        single { Favorite_base.Adapter(FavoriteTypeAdapter) }
        single { Favorite_place.Adapter(AddressAdapter) }
        single { Favorite_address.Adapter(AddressAdapter) }
    }
