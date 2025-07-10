/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 08, 2025 by nackko.
 */

package city.ludos.findmybikes.core.common

sealed class ResultException(
    message: String? = null,
    cause: Throwable? = null,
) : Exception(message, cause) {
    data class NotFound(
        val errorResponseBody: String?,
    ) : ResultException()

    data class BadRequest(
        val errorResponseBody: String?,
    ) : ResultException()

    data class RequestTimeout(
        override val message: String?,
    ) : ResultException(message)

    data class InternalServerError(
        val errorResponseBody: String?,
    ) : ResultException()

    data class ServiceUnavailable(
        val errorResponseBody: String?,
    ) : ResultException()
}
