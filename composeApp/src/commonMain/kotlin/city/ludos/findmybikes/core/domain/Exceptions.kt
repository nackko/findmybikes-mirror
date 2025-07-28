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
    data class NotFound(
        val errorResponseBody: String?,
    ) : HttpException()

    data class BadRequest(
        val errorResponseBody: String?,
    ) : HttpException()

    data class RequestTimeout(
        override val message: String?,
    ) : HttpException(message)

    data class InternalServerError(
        val errorResponseBody: String?,
    ) : HttpException()

    data class ServiceUnavailable(
        val errorResponseBody: String?,
    ) : HttpException()
}

@KoverExclude
sealed class UserLocationUpdateException(
    message: String? = null,
) : Exception(message) {
    data object PermissionDenied : UserLocationUpdateException()

    data object PermissionDeniedForever : UserLocationUpdateException()

    data class Error(
        val errorMessage: String?,
    ) : UserLocationUpdateException(message = errorMessage)

    data object NoTracking : UserLocationUpdateException()

    data object Waiting : UserLocationUpdateException()
}

@KoverExclude
sealed class MobilityNetworkException : Exception() {
    data object NotLoaded : MobilityNetworkException()

    data object NullId : MobilityNetworkException()

    data object EmptyLocationList : MobilityNetworkException()
}

@KoverExclude
sealed class LocationSearchException : Exception() {
    data object NoQuery : LocationSearchException()

    data object NoResult : LocationSearchException()
}
