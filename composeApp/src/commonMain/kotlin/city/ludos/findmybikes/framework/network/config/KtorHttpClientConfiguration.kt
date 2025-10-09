/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 08, 2025 by nackko.
 */

package city.ludos.findmybikes.framework.network.config

import city.ludos.findmybikes.BuildKonfig
import city.ludos.findmybikes.core.annotation.KoverExclude
import city.ludos.findmybikes.framework.network.ActiveNetworkRequestCounter
import city.ludos.findmybikes.framework.network.ActiveNetworkRequestCounterPlugin
import city.ludos.findmybikes.framework.network.CityBikEsUrlHolder
import city.ludos.findmybikes.framework.network.HereUrlHolder
import city.ludos.findmybikes.framework.network.NominatimUrlHolder
import io.ktor.client.HttpClientConfig
import io.ktor.client.plugins.ClientRequestException
import io.ktor.client.plugins.DefaultRequest
import io.ktor.client.plugins.HttpRequestRetry
import io.ktor.client.plugins.HttpResponseValidator
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.ResponseException
import io.ktor.client.plugins.ServerResponseException
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.logging.LogLevel.INFO
import io.ktor.client.plugins.logging.LogLevel.NONE
import io.ktor.client.plugins.logging.Logger
import io.ktor.client.plugins.logging.Logging
import io.ktor.client.plugins.resources.Resources
import io.ktor.client.request.header
import io.ktor.client.request.headers
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType.Application.Json
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpMethod
import io.ktor.http.isSuccess
import io.ktor.http.takeFrom
import io.ktor.http.userAgent
import io.ktor.serialization.kotlinx.json.json
import kotlinx.io.IOException
import kotlinx.serialization.json.Json
import kotlin.uuid.ExperimentalUuidApi

@KoverExclude
fun HttpClientConfig<*>.configureBase() {
    install(Resources)
    install(ContentNegotiation) {
        json(
            Json {
                ignoreUnknownKeys = true
                isLenient = true
                coerceInputValues = true
                prettyPrint = BuildKonfig.DEBUG
            },
        )
    }
    install(HttpTimeout) {
        connectTimeoutMillis = BuildKonfig.CONNECT_TIMEOUT_MILLIS
        requestTimeoutMillis = BuildKonfig.REQUEST_TIMEOUT_MILLIS
        socketTimeoutMillis = BuildKonfig.SOCKET_TIMEOUT_MILLIS
    }
    install(Logging) {
        logger =
            object : Logger {
                override fun log(message: String) {
                    co.touchlab.kermit.Logger
                        .d(messageString = message)
                }
            }
        level = if (BuildKonfig.DEBUG) INFO else NONE
    }
    install(HttpRequestRetry) {
        maxRetries = MAX_RETRY_COUNT
        exponentialDelay()
        retryIf { request, response ->
            request.method == HttpMethod.Get && response.status.value in 500..599
        }
        retryOnExceptionIf { request, cause ->
            request.method == HttpMethod.Get && cause is IOException
        }
    }
    HttpResponseValidator {
        validateResponse { response ->
            if (!response.status.isSuccess()) {
                val errorText = response.bodyAsText()
                when (response.status.value) {
                    in 400..499 -> throw ClientRequestException(response, errorText)
                    in 500..599 -> throw ServerResponseException(response, errorText)
                    else -> throw ResponseException(response, errorText)
                }
            }
        }
    }
}

@KoverExclude
fun HttpClientConfig<*>.configureCitybikEs(activeNetworkRequestCounter: ActiveNetworkRequestCounter) {
    configureBase()
    install(ActiveNetworkRequestCounterPlugin) {
        counter = activeNetworkRequestCounter
    }
    install(plugin = DefaultRequest) {
        header(HttpHeaders.ContentType, Json)
        header(HttpHeaders.Accept, Json)
        userAgent("#findmybikes/${BuildKonfig.VERSION_NAME} (contact@findmybikes.ludos.city)")
        url {
            takeFrom(urlString = CityBikEsUrlHolder.baseUrl)
        }
    }
}

@KoverExclude
fun HttpClientConfig<*>.configureNominatim() {
    configureBase()
    install(plugin = DefaultRequest) {
        header(HttpHeaders.ContentType, Json)
        header(HttpHeaders.Accept, Json)
        userAgent("#findmybikes/${BuildKonfig.VERSION_NAME} (contact@ludos.city)")
        url {
            takeFrom(urlString = NominatimUrlHolder.baseUrl)
        }
    }
}

@OptIn(ExperimentalUuidApi::class)
@KoverExclude
fun HttpClientConfig<*>.configureHere() {
    configureBase()
    install(plugin = DefaultRequest) {
        header(HttpHeaders.ContentType, Json)
        header(HttpHeaders.Accept, Json)
        userAgent(content = "#findmybikes/${BuildKonfig.VERSION_NAME} (contact@ludos.city)")
        url {
            takeFrom(urlString = HereUrlHolder.baseUrl)
        }
        headers {
            append(
                name = HttpHeaders.XRequestId,
                value =
                    kotlin.uuid.Uuid
                        .random()
                        .toString(),
            )
        }
    }
}

private const val MAX_RETRY_COUNT = 5
