/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 08, 2025 by nackko.
 */

package city.ludos.findmybikes.framework.network

import city.ludos.findmybikes.core.domain.HttpException
import city.ludos.findmybikes.core.domain.HttpException.BadRequest
import city.ludos.findmybikes.fake.framework.network.fakeNetworkModule
import city.ludos.findmybikes.framework.network.HttpResponse.Error
import city.ludos.findmybikes.framework.network.HttpResponse.InternalServerError
import city.ludos.findmybikes.framework.network.HttpResponse.NotFound
import city.ludos.findmybikes.framework.network.HttpResponse.RequestTimeout
import city.ludos.findmybikes.framework.network.HttpResponse.ServiceUnavailable
import city.ludos.findmybikes.framework.network.HttpResponse.Success
import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.respond
import io.ktor.client.request.header
import io.ktor.client.request.setBody
import io.ktor.http.Headers
import io.ktor.http.HttpHeaders.ContentType
import io.ktor.http.HttpMethod
import io.ktor.http.HttpMethod.Companion.Post
import io.ktor.http.HttpStatusCode.Companion.Continue
import io.ktor.http.HttpStatusCode.Companion.OK
import io.ktor.http.HttpStatusCode.Companion.fromValue
import io.ktor.http.headersOf
import io.ktor.resources.Resource
import kotlinx.coroutines.test.runTest
import kotlinx.io.IOException
import kotlinx.serialization.Serializable
import org.koin.core.context.startKoin
import org.koin.mp.KoinPlatform.stopKoin
import org.koin.test.KoinTest
import org.koin.test.inject
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue
import io.ktor.http.HttpStatusCode.Companion.BadRequest as KtorBadRequest
import io.ktor.http.HttpStatusCode.Companion.InternalServerError as KtorInternalServerError
import io.ktor.http.HttpStatusCode.Companion.NotFound as KtorNotFound
import io.ktor.http.HttpStatusCode.Companion.RequestTimeout as KtorRequestTimeout
import io.ktor.http.HttpStatusCode.Companion.ServiceUnavailable as KtorServiceUnavailable

@Serializable
@Resource("/test")
private data class TestResource(
    val dummy: String = "",
)

@Serializable
private data class TestResponse(
    val message: String,
)

class HttpClientExtensionsTest : KoinTest {
    @AfterTest
    fun tearDown() {
        stopKoin()
    }

    @Test
    fun `200 produces HttpResponse Success`() =
        runTest {
            startKoin {
                modules(
                    modules =
                        fakeNetworkModule(handler = { request ->
                            respond(
                                content = """{"message":"ok"}""",
                                status = OK,
                                headers = headersOf(name = ContentType, value = "application/json"),
                            )
                        }),
                )
            }

            val client: HttpClient by inject()
            val resp = client.executeToHttpResponse<TestResponse, TestResource>(resource = TestResource())

            assertTrue(resp is Success, "Expected Success, got $resp")
            assertEquals("ok", resp.value.message)
        }

    @Test
    fun `400 produces HttpResponse BadRequest`() =
        runTest {
            startKoin {
                modules(
                    modules =
                        fakeNetworkModule(handler = { request ->
                            respond(
                                content = "bad request",
                                status = KtorBadRequest,
                                headers = headersOf(name = ContentType, value = "text/plain"),
                            )
                        }),
                )
            }

            val client: HttpClient by inject()
            val resp = client.executeToHttpResponse<TestResponse, TestResource>(resource = TestResource())

            assertTrue(resp is HttpResponse.BadRequest, "Expected BadRequest, got $resp")
            assertEquals("bad request", resp.error)
        }

    @Test
    fun `404 produces HttpResponse NotFound`() =
        runTest {
            startKoin {
                modules(
                    modules =
                        fakeNetworkModule(handler = { request ->
                            respond(
                                content = "not found",
                                status = KtorNotFound,
                                headers = headersOf(name = ContentType, value = "text/plain"),
                            )
                        }),
                )
            }

            val client: HttpClient by inject()
            val resp = client.executeToHttpResponse<TestResponse, TestResource>(resource = TestResource())

            assertTrue(resp is NotFound, "Expected NotFound, got $resp")
            assertEquals("not found", resp.error)
        }

    @Test
    fun `408 produces HttpResponse RequestTimeout`() =
        runTest {
            startKoin {
                modules(
                    modules =
                        fakeNetworkModule(handler = { request ->
                            respond(
                                content = "request timeout",
                                status = KtorRequestTimeout,
                                headers = headersOf(name = ContentType, value = "text/plain"),
                            )
                        }),
                )
            }

            val client: HttpClient by inject()
            val resp = client.executeToHttpResponse<TestResponse, TestResource>(resource = TestResource())

            assertTrue(resp is RequestTimeout, "Expected RequestTimeout, got $resp")
            assertEquals("request timeout", resp.message)
        }

    @Test
    fun `500 produces HttpResponse InternalServerError`() =
        runTest {
            startKoin {
                modules(
                    modules =
                        fakeNetworkModule(handler = { request ->
                            respond(
                                content = "internal server error",
                                status = KtorInternalServerError,
                                headers = headersOf(name = ContentType, value = "text/plain"),
                            )
                        }),
                )
            }

            val client: HttpClient by inject()
            val resp = client.executeToHttpResponse<TestResponse, TestResource>(resource = TestResource())

            assertTrue(resp is InternalServerError, "Expected InternalServerError, got $resp")
            assertEquals("internal server error", resp.error)
        }

    @Test
    fun `503 produces HttpResponse ServiceUnavailable`() =
        runTest {
            startKoin {
                modules(
                    modules =
                        fakeNetworkModule(handler = { request ->
                            respond(
                                content = "service unavailable",
                                status = KtorServiceUnavailable,
                                headers = headersOf(name = ContentType, value = "text/plain"),
                            )
                        }),
                )
            }

            val client: HttpClient by inject()
            val resp = client.executeToHttpResponse<TestResponse, TestResource>(resource = TestResource())

            assertTrue(resp is ServiceUnavailable, "Expected ServiceUnavailable, got $resp")
            assertEquals("service unavailable", resp.error)
        }

    @Test
    fun `IOException produces HttpResponse Error`() =
        runTest {
            startKoin {
                modules(
                    modules = fakeNetworkModule(handler = { request -> throw IOException("Network down") }),
                )
            }

            val client: HttpClient by inject()
            val resp = client.executeToHttpResponse<TestResponse, TestResource>(resource = TestResource())

            assertTrue(resp is Error, "Expected Error, got $resp")
            assertEquals("Network down", resp.error)
        }

    @Test
    fun `generic Exception produces HttpResponse Error`() =
        runTest {
            startKoin {
                modules(
                    modules = fakeNetworkModule(handler = { request -> throw RuntimeException("Something went wrong") }),
                )
            }

            val client: HttpClient by inject()
            val resp = client.executeToHttpResponse<TestResponse, TestResource>(resource = TestResource())

            assertTrue(resp is Error, "Expected Error, got $resp")
            assertEquals("Something went wrong", resp.error)
        }

    @Test
    fun `requestResourceResult returns success`() =
        runTest {
            startKoin {
                modules(
                    modules =
                        fakeNetworkModule(handler = { request ->
                            respond(
                                content = """{"message":"fine"}""",
                                status = OK,
                                headers = headersOf(name = ContentType, value = "application/json"),
                            )
                        }),
                )
            }

            val client: HttpClient by inject()
            val result = client.executeToResult<TestResponse, TestResource>(resource = TestResource())

            assertTrue(result.isSuccess, "Expected Result.success, got $result")
            assertEquals("fine", result.getOrThrow().message)
        }

    @Test
    fun `requestResourceResult returns failure for BadRequest`() =
        runTest {
            startKoin {
                modules(
                    modules =
                        fakeNetworkModule(handler = { request ->
                            respond(
                                content = "bad request error",
                                status = KtorBadRequest,
                                headers = headersOf(name = ContentType, value = "text/plain"),
                            )
                        }),
                )
            }

            val client: HttpClient by inject()
            val result = client.executeToResult<TestResponse, TestResource>(resource = TestResource())

            assertTrue(result.isFailure, "Expected Result.failure, got $result")
            val exception = result.exceptionOrNull()
            assertTrue(exception is BadRequest)
            assertEquals("bad request error", exception.errorResponseBody)
        }

    @Test
    fun `requestResourceResult returns failure for NotFound`() =
        runTest {
            startKoin {
                modules(
                    modules =
                        fakeNetworkModule(handler = { request ->
                            respond(
                                content = "resource not found",
                                status = KtorNotFound,
                                headers = headersOf(name = ContentType, value = "text/plain"),
                            )
                        }),
                )
            }

            val client: HttpClient by inject()
            val result = client.executeToResult<TestResponse, TestResource>(resource = TestResource())

            assertTrue(result.isFailure, "Expected Result.failure, got $result")
            val exception = result.exceptionOrNull() as HttpException.NotFound
            assertEquals("resource not found", exception.errorResponseBody)
        }

    @Test
    fun `IOException in executeToResult becomes generic failure`() =
        runTest {
            startKoin {
                modules(
                    modules = fakeNetworkModule(handler = { request -> throw IOException("Connection failed") }),
                )
            }

            val client: HttpClient by inject()
            val result = client.executeToResult<TestResponse, TestResource>(resource = TestResource())

            assertTrue(result.isFailure, "Expected Result.failure, got $result")
            val exception = result.exceptionOrNull()
            assertTrue(exception is Exception)
            assertEquals("Connection failed", exception?.message)
        }

    @Test
    fun `unhandled status codes produce HttpResponse Error`() =
        runTest {
            startKoin {
                modules(
                    modules =
                        fakeNetworkModule(handler = { request ->
                            respond(
                                content = "teapot error",
                                status = fromValue(418),
                                headers = headersOf(name = ContentType, value = "text/plain"),
                            )
                        }),
                )
            }

            val client: HttpClient by inject()
            val resp = client.executeToHttpResponse<TestResponse, TestResource>(resource = TestResource())

            assertTrue(resp is Error, "Expected Error for unhandled status code, got $resp")
            assertNotNull(resp.error)
        }

    @Test
    fun `GET request with IOException retries and can succeed`() =
        runTest {
            var callCount = 0
            startKoin {
                modules(
                    modules =
                        fakeNetworkModule(handler = { request ->
                            callCount++
                            if (callCount == 1) throw IOException("First attempt fails")
                            respond(
                                content = """{"message":"success"}""",
                                status = OK,
                                headers = headersOf(name = ContentType, value = "application/json"),
                            )
                        }),
                )
            }

            val client: HttpClient by inject()
            val resp = client.executeToHttpResponse<TestResponse, TestResource>(resource = TestResource())

            assertTrue(resp is Success, "Expected Success after retry, got $resp")
            assertEquals("success", resp.value.message)
            assertEquals(2, callCount, "Should make two attempts - original + 1 retry")
        }

    @Test
    fun `serialization error produces HttpResponse Error`() =
        runTest {
            startKoin {
                modules(
                    modules =
                        fakeNetworkModule(handler = { request ->
                            respond(
                                content = "invalid json {{{",
                                status = OK,
                                headers = headersOf(name = ContentType, value = "application/json"),
                            )
                        }),
                )
            }

            val client: HttpClient by inject()
            val resp = client.executeToHttpResponse<TestResponse, TestResource>(resource = TestResource())

            assertTrue(resp is Error, "Expected Error due to serialization failure, got $resp")
            assertNotNull(resp.error)
        }

    @Test
    fun `different content types are handled`() =
        runTest {
            startKoin {
                modules(
                    modules =
                        fakeNetworkModule(handler = { request ->
                            respond(
                                content = "plain text error",
                                status = KtorBadRequest,
                                headers = headersOf(name = ContentType, value = "text/plain"),
                            )
                        }),
                )
            }

            val client: HttpClient by inject()
            val resp = client.executeToHttpResponse<TestResponse, TestResource>(resource = TestResource())

            assertTrue(resp is HttpResponse.BadRequest, "Expected BadRequest, got $resp")
            assertEquals("plain text error", resp.error)
        }

    @Test
    fun `POST request with IOException does not retry`() =
        runTest {
            var callCount = 0
            startKoin {
                modules(
                    modules =
                        fakeNetworkModule(handler = { request ->
                            callCount++
                            if (callCount == 1) throw IOException("First attempt fails")
                            respond(
                                content = """{"message":"success"}""",
                                status = OK,
                                headers = headersOf(name = ContentType, value = "application/json"),
                            )
                        }),
                )
            }

            val client: HttpClient by inject()
            val resp =
                client.executeToHttpResponse<TestResponse, TestResource>(
                    resource = TestResource(),
                    method = Post,
                )

            assertTrue(resp is Error, "Expected Error due to no retry on POST, got $resp")
            assertEquals(1, callCount, "Should only make one attempt for POST requests")
        }

    @Test
    fun `requestResourceResult with POST method works`() =
        runTest {
            startKoin {
                modules(
                    modules =
                        fakeNetworkModule(handler = { request ->
                            respond(
                                content = """{"message":"posted"}""",
                                status = OK,
                                headers = headersOf(name = ContentType, value = "application/json"),
                            )
                        }),
                )
            }

            val client: HttpClient by inject()
            val result =
                client.executeToResult<TestResponse, TestResource>(
                    resource = TestResource(),
                    method = Post,
                ) {
                    setBody("post data")
                }

            assertTrue(result.isSuccess, "Expected Result.success, got $result")
            assertEquals("posted", result.getOrThrow().message)
        }

    @Test
    fun `request builder customization works`() =
        runTest {
            var receivedHeaders: Headers? = null
            startKoin {
                modules(
                    modules =
                        fakeNetworkModule(handler = { request ->
                            receivedHeaders = request.headers
                            respond(
                                content = """{"message":"custom"}""",
                                status = OK,
                                headers = headersOf(name = ContentType, value = "application/json"),
                            )
                        }),
                )
            }

            val client: HttpClient by inject()
            val resp =
                client.executeToHttpResponse<TestResponse, TestResource>(
                    resource = TestResource(),
                    method = Post,
                ) {
                    header("X-Custom-Header", "test-value")
                    setBody("custom body")
                }

            assertTrue(resp is Success, "Expected Success, got $resp")
            assertEquals("custom", resp.value.message)
            assertEquals("test-value", receivedHeaders?.get("X-Custom-Header"))
        }

    @Test
    fun `unsupported HTTP method throws IllegalArgumentException`() =
        runTest {
            startKoin {
                modules(
                    modules =
                        fakeNetworkModule(handler = { request ->
                            respond(
                                content = """{"message":"test"}""",
                                status = OK,
                                headers = headersOf(name = ContentType, value = "application/json"),
                            )
                        }),
                )
            }

            val client: HttpClient by inject()
            val resp =
                client.executeToHttpResponse<TestResponse, TestResource>(
                    resource = TestResource(),
                    method = HttpMethod.Head,
                )

            assertTrue(resp is Error, "Expected Error for unsupported method, got $resp")
            assertTrue(resp.error?.contains("Unsupported HTTP method") == true)
        }

    @Test
    fun `1xx status codes produce HttpResponse Error via else branch`() =
        runTest {
            startKoin {
                modules(
                    modules =
                        fakeNetworkModule(handler = { request ->
                            respond(
                                content = "continue",
                                status = Continue,
                                headers = headersOf(name = ContentType, value = "text/plain"),
                            )
                        }),
                )
            }

            val client: HttpClient by inject()
            val resp = client.executeToHttpResponse<TestResponse, TestResource>(resource = TestResource())

            assertTrue(resp is Error, "Expected Error for 1xx status code, got $resp")
            assertNotNull(resp.error)
        }

    @Test
    fun `non-IOException exception does not trigger retry`() =
        runTest {
            var callCount = 0
            startKoin {
                modules(
                    modules =
                        fakeNetworkModule(handler = { request ->
                            callCount++
                            if (callCount == 1) throw RuntimeException("Non-IO exception")
                            respond(
                                content = """{"message":"success"}""",
                                status = OK,
                                headers = headersOf(name = ContentType, value = "application/json"),
                            )
                        }),
                )
            }

            val client: HttpClient by inject()
            val resp = client.executeToHttpResponse<TestResponse, TestResource>(resource = TestResource())

            assertTrue(resp is Error, "Expected Error due to no retry on RuntimeException, got $resp")
            assertEquals(1, callCount, "Should only make one attempt for non-IOException")
        }

    @Test
    fun `retry eventually fails after max attempts`() =
        runTest {
            var callCount = 0
            startKoin {
                modules(
                    modules =
                        fakeNetworkModule(handler = { request ->
                            callCount++
                            throw IOException("Always fails")
                        }),
                )
            }

            val client: HttpClient by inject()
            val resp = client.executeToHttpResponse<TestResponse, TestResource>(resource = TestResource())

            assertTrue(resp is Error, "Expected Error after max retries, got $resp")
            assertTrue(callCount > 1, "Should have made multiple attempts: $callCount")
            assertTrue(callCount <= 6, "Should not exceed maxRetries + 1: $callCount") // 5 retries + 1 original = 6
        }

    @Test
    fun `non-GET request with response error does not retry`() =
        runTest {
            var callCount = 0
            startKoin {
                modules(
                    modules =
                        fakeNetworkModule(handler = { request ->
                            callCount++
                            if (callCount == 1) {
                                respond(
                                    content = "server error",
                                    status = KtorInternalServerError,
                                    headers = headersOf(name = ContentType, value = "text/plain"),
                                )
                            } else {
                                respond(
                                    content = """{"message":"success"}""",
                                    status = OK,
                                    headers = headersOf(name = ContentType, value = "application/json"),
                                )
                            }
                        }),
                )
            }

            val client: HttpClient by inject()
            val resp =
                client.executeToHttpResponse<TestResponse, TestResource>(
                    resource = TestResource(),
                    method = Post,
                )

            assertTrue(resp is HttpResponse.InternalServerError, "Expected InternalServerError, got $resp")
            assertEquals(1, callCount, "Should only make one attempt for POST with error response")
        }
}
