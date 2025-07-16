/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 08, 2025 by nackko.
 */

package city.ludos.findmybikes.core.common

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
sealed class LocationUpdateException(
    message: String? = null,
) : Exception(message) {
    data object PermissionDenied : LocationUpdateException()

    data object PermissionDeniedForever : LocationUpdateException()

    data class Error(
        val errorMessage: String?,
    ) : LocationUpdateException(message = errorMessage)

    data object NoTracking : LocationUpdateException()

    data object Waiting : LocationUpdateException()
}
