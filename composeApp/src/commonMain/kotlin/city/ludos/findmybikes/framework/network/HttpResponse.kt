/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 08, 2025 by nackko.
 */

package city.ludos.findmybikes.framework.network

import city.ludos.findmybikes.core.common.HttpException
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
        is Error -> failure(Exception(error ?: "Unknown error"))
        is NotFound -> failure(HttpException.NotFound(errorResponseBody = error))
        is BadRequest -> failure(HttpException.BadRequest(errorResponseBody = error))
        is InternalServerError -> failure(HttpException.InternalServerError(errorResponseBody = error))
        is ServiceUnavailable -> failure(HttpException.ServiceUnavailable(errorResponseBody = error))
        is RequestTimeout -> failure(HttpException.RequestTimeout(message = message))
    }
