/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 20, 2025 by nackko.
 */

package city.ludos.findmybikes.core.domain

import city.ludos.findmybikes.core.annotation.KoverExclude

@KoverExclude
sealed class HttpException(
    message: String? = null,
    cause: Throwable? = null,
) : Exception(message, cause) {
    @KoverExclude
    data class NotFound(
        val errorResponseBody: String?,
    ) : HttpException()

    @KoverExclude
    data class BadRequest(
        val errorResponseBody: String?,
    ) : HttpException()

    @KoverExclude
    data class RequestTimeout(
        override val message: String?,
    ) : HttpException(message)

    @KoverExclude
    data class InternalServerError(
        val errorResponseBody: String?,
    ) : HttpException()

    @KoverExclude
    data class ServiceUnavailable(
        val errorResponseBody: String?,
    ) : HttpException()
}

@KoverExclude
sealed class UserLocationUpdateException(
    message: String? = null,
) : Exception(message) {
    @KoverExclude
    data object PermissionDenied : UserLocationUpdateException()

    @KoverExclude
    data object PermissionDeniedForever : UserLocationUpdateException()

    @KoverExclude
    data class Error(
        val errorMessage: String?,
    ) : UserLocationUpdateException(message = errorMessage)

    @KoverExclude
    data object NoTracking : UserLocationUpdateException()

    @KoverExclude
    data object Waiting : UserLocationUpdateException()
}

@KoverExclude
sealed class MobilityNetworkException : Exception() {
    @KoverExclude
    data object NotLoaded : MobilityNetworkException()

    @KoverExclude
    data object NullId : MobilityNetworkException()

    @KoverExclude
    data object EmptyLocationList : MobilityNetworkException()
}

@KoverExclude
sealed class LocationSearchException : Exception() {
    @KoverExclude
    data object NoQuery : LocationSearchException()

    @KoverExclude
    data object NoResult : LocationSearchException()
}
