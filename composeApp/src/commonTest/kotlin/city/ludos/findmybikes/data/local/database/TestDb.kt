/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on August 23, 2025 by nackko.
 */

package city.ludos.findmybikes.data.local.database

import city.ludos.findmybikes.core.data.database.FindmybikesDatabase

expect fun newTestDatabase(): FindmybikesDatabase
