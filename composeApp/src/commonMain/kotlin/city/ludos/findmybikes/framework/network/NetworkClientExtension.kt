/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 08, 2025 by nackko.
 */

package city.ludos.findmybikes.framework.network

import city.ludos.findmybikes.framework.network.HttpResponse.BadRequest
import city.ludos.findmybikes.framework.network.HttpResponse.Error
import city.ludos.findmybikes.framework.network.HttpResponse.InternalServerError
import city.ludos.findmybikes.framework.network.HttpResponse.NotFound
import city.ludos.findmybikes.framework.network.HttpResponse.RequestTimeout
import city.ludos.findmybikes.framework.network.HttpResponse.ServiceUnavailable
import city.ludos.findmybikes.framework.network.HttpResponse.Success
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.plugins.ClientRequestException
import io.ktor.client.plugins.ServerResponseException
import io.ktor.client.plugins.resources.get
import io.ktor.client.plugins.resources.post
import io.ktor.client.request.HttpRequestBuilder
import io.ktor.http.HttpMethod
import io.ktor.http.HttpMethod.Companion.Get
import io.ktor.http.HttpMethod.Companion.Post
import io.ktor.http.HttpStatusCode.Companion.BadRequest
import io.ktor.http.HttpStatusCode.Companion.InternalServerError
import io.ktor.http.HttpStatusCode.Companion.NotFound
import io.ktor.http.HttpStatusCode.Companion.RequestTimeout
import io.ktor.http.HttpStatusCode.Companion.ServiceUnavailable

internal suspend fun ClientRequestException.toHttpResponse(): HttpResponse<Nothing> {
    val httpResponse = response.status
    return try {
        when (httpResponse) {
            BadRequest -> BadRequest(error = response.body()) // 400
            NotFound -> NotFound(error = response.body()) // 404
            RequestTimeout -> RequestTimeout(message = response.body()) // 408
            else -> Error(error = message)
        }
    } catch (exception: Exception) {
        Error(error = exception.message)
    }
}

internal suspend fun ServerResponseException.toHttpResponse(): HttpResponse<Nothing> {
    val httpResponse = response.status
    return try {
        when (httpResponse) {
            InternalServerError -> InternalServerError(error = response.body()) // 500
            ServiceUnavailable -> ServiceUnavailable(error = response.body()) // 503
            else -> Error(error = message)
        }
    } catch (exception: Exception) {
        Error(error = exception.message)
    }
}

internal suspend inline fun <reified T : Any, reified R : Any> HttpClient.executeToHttpResponse(
    resource: R,
    method: HttpMethod = Get,
    builder: HttpRequestBuilder.() -> Unit = {},
): HttpResponse<T> =
    try {
        val raw =
            when (method) {
                Get -> get(resource = resource, builder = builder)
                Post -> post(resource = resource, builder = builder)
                else -> throw IllegalArgumentException("Unsupported HTTP method: $method")
            }
        val data: T = raw.body()
        Success(value = data)
    } catch (exception: ClientRequestException) {
        exception.toHttpResponse()
    } catch (exception: ServerResponseException) {
        exception.toHttpResponse()
    } catch (exception: Exception) {
        Error(error = exception.message)
    }

internal suspend inline fun <reified T : Any, reified R : Any> HttpClient.executeToResult(
    resource: R,
    method: HttpMethod = Get,
    builder: HttpRequestBuilder.() -> Unit = {},
): Result<T> = executeToHttpResponse<T, R>(resource, method, builder).toResult()
