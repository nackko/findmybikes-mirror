/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 08, 2025 by nackko.
 */

package city.ludos.findmybikes.framework.network

import city.ludos.findmybikes.core.common.ResultException
import city.ludos.findmybikes.framework.network.HttpResponse.BadRequest
import city.ludos.findmybikes.framework.network.HttpResponse.Error
import city.ludos.findmybikes.framework.network.HttpResponse.InternalServerError
import city.ludos.findmybikes.framework.network.HttpResponse.NotFound
import city.ludos.findmybikes.framework.network.HttpResponse.RequestTimeout
import city.ludos.findmybikes.framework.network.HttpResponse.ServiceUnavailable
import city.ludos.findmybikes.framework.network.HttpResponse.Success
import kotlin.Result.Companion.failure
import kotlin.Result.Companion.success

sealed class HttpResponse<out T> {
    data class Success<T>(
        val value: T,
    ) : HttpResponse<T>()

    data class Error(
        val error: String?,
    ) : HttpResponse<Nothing>()

    data class NotFound(
        val error: String?,
    ) : HttpResponse<Nothing>()

    data class BadRequest(
        val error: String?,
    ) : HttpResponse<Nothing>()

    data class InternalServerError(
        val error: String?,
    ) : HttpResponse<Nothing>()

    data class ServiceUnavailable(
        val error: String?,
    ) : HttpResponse<Nothing>()

    data class RequestTimeout(
        val message: String?,
    ) : HttpResponse<Nothing>()
}

fun <T> HttpResponse<T>.toResult(): Result<T> =
    when (this) {
        is Success -> success(value = value)
        is Error -> failure(exception = Exception(error ?: "Unknown error"))
        is NotFound -> failure(exception = ResultException.NotFound(errorResponse = error))
        is BadRequest -> failure(exception = ResultException.BadRequest(errorResponse = error))
        is InternalServerError -> failure(exception = ResultException.InternalServerError(errorResponse = error))
        is ServiceUnavailable -> failure(exception = ResultException.ServiceUnavailable(errorResponse = error))
        is RequestTimeout -> failure(exception = ResultException.RequestTimeout(message = message))
    }
