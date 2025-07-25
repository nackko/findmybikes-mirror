/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 25, 2025 by nackko.
 */

package city.ludos.findmybikes.fake.core.location.data.repository

import city.ludos.findmybikes.core.domain.location.entity.Coordinates
import city.ludos.findmybikes.core.domain.location.repository.LocationRepositoryInterface
import city.ludos.findmybikes.core.mobility.domain.entity.TripOrigin
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow

/**
 * Fake LocationRepository that returns an empty flow of user locations,
 * and starts with no trip origin.
 */
internal class FakeEmptyLocationRepository : LocationRepositoryInterface {
    private val _userLocationFlow = MutableSharedFlow<Result<Coordinates>>(replay = 1)
    override val userLocationFlow: SharedFlow<Result<Coordinates>> = _userLocationFlow.asSharedFlow()

    private val _tripOriginFlow = MutableStateFlow<TripOrigin?>(null)
    override val tripOriginFlow: StateFlow<TripOrigin?> = _tripOriginFlow

    override fun setTripOrigin(tripOrigin: TripOrigin?) {
        _tripOriginFlow.value = tripOrigin
    }
}

/**
 * Fake LocationRepository that returns a single successful coordinate result,
 * and supports setting / observing a TripOrigin.
 */
internal class FakeSuccessLocationRepository(
    private val coordinates: Coordinates = Coordinates(latitude = 45.53543, longitude = -73.5822),
    initialTripOrigin: TripOrigin? = null,
) : LocationRepositoryInterface {
    private val _userLocationFlow =
        MutableSharedFlow<Result<Coordinates>>(replay = 1).apply {
            tryEmit(Result.success(coordinates))
        }
    override val userLocationFlow: SharedFlow<Result<Coordinates>> = _userLocationFlow.asSharedFlow()

    private val _tripOriginFlow = MutableStateFlow<TripOrigin?>(initialTripOrigin)
    override val tripOriginFlow: StateFlow<TripOrigin?> = _tripOriginFlow

    override fun setTripOrigin(tripOrigin: TripOrigin?) {
        _tripOriginFlow.value = tripOrigin
    }
}

/**
 * Fake LocationRepository that returns a single failure result,
 * and supports setting / observing a TripOrigin.
 */
internal class FakeFailureLocationRepository(
    private val exception: Exception,
    initialTripOrigin: TripOrigin? = null,
) : LocationRepositoryInterface {
    private val _userLocationFlow =
        MutableSharedFlow<Result<Coordinates>>(replay = 1).apply {
            tryEmit(Result.failure(exception))
        }
    override val userLocationFlow: SharedFlow<Result<Coordinates>> = _userLocationFlow.asSharedFlow()

    private val _tripOriginFlow = MutableStateFlow<TripOrigin?>(initialTripOrigin)
    override val tripOriginFlow: StateFlow<TripOrigin?> = _tripOriginFlow

    override fun setTripOrigin(tripOrigin: TripOrigin?) {
        _tripOriginFlow.value = tripOrigin
    }
}
