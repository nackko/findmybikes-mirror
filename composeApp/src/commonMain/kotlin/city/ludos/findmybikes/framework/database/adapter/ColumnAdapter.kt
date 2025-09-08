/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on September 07, 2025 by nackko.
 */

package city.ludos.findmybikes.framework.database.adapter

import app.cash.sqldelight.ColumnAdapter
import city.ludos.findmybikes.core.domain.favorite.entity.FavoriteType
import city.ludos.findmybikes.core.domain.location.entity.Address
import city.ludos.findmybikes.core.domain.location.entity.toAddress
import city.ludos.findmybikes.core.domain.location.entity.toCompleteString

object FavoriteTypeAdapter : ColumnAdapter<FavoriteType, String> {
    override fun decode(databaseValue: String): FavoriteType = FavoriteType.valueOf(databaseValue)

    override fun encode(value: FavoriteType): String = value.name
}

object AddressAdapter : ColumnAdapter<Address, String> {
    override fun decode(databaseValue: String) = databaseValue.toAddress()

    override fun encode(value: Address) = value.toCompleteString()
}
