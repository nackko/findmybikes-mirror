/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 08, 2025 by nackko.
 */

package city.ludos.findmybikes.framework.network

import city.ludos.findmybikes.core.common.ResultException.BadRequest
import city.ludos.findmybikes.fake.framework.network.fakeNetworkModule
import city.ludos.findmybikes.framework.network.HttpResponse.Error
import city.ludos.findmybikes.framework.network.HttpResponse.NotFound
import city.ludos.findmybikes.framework.network.HttpResponse.RequestTimeout
import city.ludos.findmybikes.framework.network.HttpResponse.Success
import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.respond
import io.ktor.client.request.header
import io.ktor.client.request.setBody
import io.ktor.http.Headers
import io.ktor.http.HttpHeaders.ContentType
import io.ktor.http.HttpMethod
import io.ktor.http.HttpMethod.Companion.Post
import io.ktor.http.HttpStatusCode
import io.ktor.http.HttpStatusCode.Companion.BadRequest
import io.ktor.http.HttpStatusCode.Companion.Found
import io.ktor.http.HttpStatusCode.Companion.InternalServerError
import io.ktor.http.HttpStatusCode.Companion.NotFound
import io.ktor.http.HttpStatusCode.Companion.OK
import io.ktor.http.HttpStatusCode.Companion.RequestTimeout
import io.ktor.http.HttpStatusCode.Companion.ServiceUnavailable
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
                        fakeNetworkModule { request ->
                            respond(
                                content = """{"message":"ok"}""",
                                status = OK,
                                headers = headersOf(name = ContentType, value = "application/json"),
                            )
                        },
                )
            }

            val client: HttpClient by inject()
            val resp = client.executeToHttpResponse<TestResponse, TestResource>(resource = TestResource())

            assertTrue(actual = resp is Success, message = "Expected Success, got $resp")
            assertEquals(expected = "ok", actual = resp.value.message)
        }

    @Test
    fun `400 produces HttpResponse BadRequest`() =
        runTest {
            startKoin {
                modules(
                    modules =
                        fakeNetworkModule { request ->
                            respond(
                                content = "bad request",
                                status = BadRequest,
                                headers = headersOf(name = ContentType, value = "text/plain"),
                            )
                        },
                )
            }

            val client: HttpClient by inject()
            val resp = client.executeToHttpResponse<TestResponse, TestResource>(resource = TestResource())

            assertTrue(actual = resp is HttpResponse.BadRequest, message = "Expected BadRequest, got $resp")
            assertEquals(expected = "bad request", actual = resp.error)
        }

    @Test
    fun `404 produces HttpResponse NotFound`() =
        runTest {
            startKoin {
                modules(
                    modules =
                        fakeNetworkModule { request ->
                            respond(
                                content = "not found",
                                status = NotFound,
                                headers = headersOf(name = ContentType, value = "text/plain"),
                            )
                        },
                )
            }

            val client: HttpClient by inject()
            val resp = client.executeToHttpResponse<TestResponse, TestResource>(resource = TestResource())

            assertTrue(actual = resp is NotFound, message = "Expected NotFound, got $resp")
            assertEquals(expected = "not found", actual = resp.error)
        }

    @Test
    fun `408 produces HttpResponse RequestTimeout`() =
        runTest {
            startKoin {
                modules(
                    modules =
                        fakeNetworkModule { request ->
                            respond(
                                content = "request timeout",
                                status = RequestTimeout,
                                headers = headersOf(name = ContentType, value = "text/plain"),
                            )
                        },
                )
            }

            val client: HttpClient by inject()
            val resp = client.executeToHttpResponse<TestResponse, TestResource>(resource = TestResource())

            assertTrue(actual = resp is RequestTimeout, message = "Expected RequestTimeout, got $resp")
            assertEquals(expected = "request timeout", actual = resp.message)
        }

    @Test
    fun `500 produces HttpResponse InternalServerError`() =
        runTest {
            startKoin {
                modules(
                    modules =
                        fakeNetworkModule { request ->
                            respond(
                                content = "internal server error",
                                status = InternalServerError,
                                headers = headersOf(name = ContentType, value = "text/plain"),
                            )
                        },
                )
            }

            val client: HttpClient by inject()
            val resp = client.executeToHttpResponse<TestResponse, TestResource>(resource = TestResource())

            assertTrue(
                actual = resp is HttpResponse.InternalServerError,
                message = "Expected InternalServerError, got $resp",
            )
            assertEquals(expected = "internal server error", actual = resp.error)
        }

    @Test
    fun `503 produces HttpResponse ServiceUnavailable`() =
        runTest {
            startKoin {
                modules(
                    modules =
                        fakeNetworkModule { request ->
                            respond(
                                content = "service unavailable",
                                status = ServiceUnavailable,
                                headers = headersOf(name = ContentType, value = "text/plain"),
                            )
                        },
                )
            }

            val client: HttpClient by inject()
            val resp = client.executeToHttpResponse<TestResponse, TestResource>(resource = TestResource())

            assertTrue(
                actual = resp is HttpResponse.ServiceUnavailable,
                message = "Expected ServiceUnavailable, got $resp",
            )
            assertEquals(expected = "service unavailable", actual = resp.error)
        }

    @Test
    fun `IOException produces HttpResponse Error`() =
        runTest {
            startKoin {
                modules(
                    modules =
                        fakeNetworkModule { request ->
                            throw IOException("Network down")
                        },
                )
            }

            val client: HttpClient by inject()
            val resp = client.executeToHttpResponse<TestResponse, TestResource>(resource = TestResource())

            assertTrue(actual = resp is Error, message = "Expected Error, got $resp")
            assertEquals(expected = "Network down", actual = resp.error)
        }

    @Test
    fun `generic Exception produces HttpResponse Error`() =
        runTest {
            startKoin {
                modules(
                    modules =
                        fakeNetworkModule { request ->
                            throw RuntimeException("Something went wrong")
                        },
                )
            }

            val client: HttpClient by inject()
            val resp = client.executeToHttpResponse<TestResponse, TestResource>(resource = TestResource())

            assertTrue(actual = resp is Error, message = "Expected Error, got $resp")
            assertEquals(expected = "Something went wrong", actual = resp.error)
        }

    @Test
    fun `requestResourceResult returns success`() =
        runTest {
            startKoin {
                modules(
                    modules =
                        fakeNetworkModule { request ->
                            respond(
                                content = """{"message":"fine"}""",
                                status = OK,
                                headers = headersOf(name = ContentType, value = "application/json"),
                            )
                        },
                )
            }

            val client: HttpClient by inject()
            val result = client.executeToResult<TestResponse, TestResource>(resource = TestResource())

            assertTrue(actual = result.isSuccess, message = "Expected Result.success, got $result")
            assertEquals(expected = "fine", actual = result.getOrThrow().message)
        }

    @Test
    fun `requestResourceResult returns failure for BadRequest`() =
        runTest {
            startKoin {
                modules(
                    modules =
                        fakeNetworkModule { request ->
                            respond(
                                content = "bad request error",
                                status = BadRequest,
                                headers = headersOf(name = ContentType, value = "text/plain"),
                            )
                        },
                )
            }

            val client: HttpClient by inject()
            val result = client.executeToResult<TestResponse, TestResource>(resource = TestResource())

            assertTrue(actual = result.isFailure, message = "Expected Result.failure, got $result")

            val exception = result.exceptionOrNull()
            assertTrue(actual = exception is BadRequest)
            assertEquals(expected = "bad request error", actual = exception.errorResponseBody)
        }

    @Test
    fun `requestResourceResult returns failure for NotFound`() =
        runTest {
            startKoin {
                modules(
                    modules =
                        fakeNetworkModule { request ->
                            respond(
                                content = "resource not found",
                                status = NotFound,
                                headers = headersOf(name = ContentType, value = "text/plain"),
                            )
                        },
                )
            }

            val client: HttpClient by inject()
            val result = client.executeToResult<TestResponse, TestResource>(resource = TestResource())

            assertTrue(actual = result.isFailure, message = "Expected Result.failure, got $result")

            val exception = result.exceptionOrNull()
            assertTrue(actual = exception is city.ludos.findmybikes.core.common.ResultException.NotFound)
            assertEquals(
                expected = "resource not found",
                actual = exception.errorResponseBody,
            )
        }

    @Test
    fun `requestResourceResult returns failure for generic error`() =
        runTest {
            startKoin {
                modules(
                    modules =
                        fakeNetworkModule { request ->
                            throw IOException("Connection failed")
                        },
                )
            }

            val client: HttpClient by inject()
            val result = client.executeToResult<TestResponse, TestResource>(resource = TestResource())

            assertTrue(actual = result.isFailure, message = "Expected Result.failure, got $result")

            // Should be a generic Exception since IOException becomes HttpResponse.Error
            val exception = result.exceptionOrNull()
            assertTrue(actual = exception is Exception)
            assertEquals(expected = "Connection failed", actual = exception.message)
        }

    @Test
    fun `unhandled status codes produce HttpResponse Error`() =
        runTest {
            startKoin {
                modules(
                    modules =
                        fakeNetworkModule { request ->
                            respond(
                                content = "teapot error",
                                status = fromValue(value = 418), // I'm a teapot
                                headers = headersOf(name = ContentType, value = "text/plain"),
                            )
                        },
                )
            }

            val client: HttpClient by inject()
            val resp = client.executeToHttpResponse<TestResponse, TestResource>(resource = TestResource())

            assertTrue(actual = resp is Error, message = "Expected Error for unhandled status code, got $resp")
            assertNotNull(actual = resp.error)
        }

    @Test
    fun `3xx status codes produce HttpResponse Error`() =
        runTest {
            startKoin {
                modules(
                    modules =
                        fakeNetworkModule { request ->
                            respond(
                                content = "redirect error",
                                status = Found, // 302
                                headers = headersOf(name = ContentType, value = "text/plain"),
                            )
                        },
                )
            }

            val client: HttpClient by inject()
            val resp = client.executeToHttpResponse<TestResponse, TestResource>(resource = TestResource())

            assertTrue(actual = resp is Error, message = "Expected Error for 3xx status code, got $resp")
            assertNotNull(actual = resp.error)
        }

    @Test
    fun `GET request with IOException retries and can succeed`() =
        runTest {
            var callCount = 0
            startKoin {
                modules(
                    modules =
                        fakeNetworkModule { request ->
                            callCount++
                            if (callCount == 1) {
                                throw IOException("First attempt fails")
                            } else {
                                respond(
                                    content = """{"message":"success"}""",
                                    status = OK,
                                    headers = headersOf(name = ContentType, value = "application/json"),
                                )
                            }
                        },
                )
            }

            val client: HttpClient by inject()
            val resp = client.executeToHttpResponse<TestResponse, TestResource>(resource = TestResource())

            // Should succeed on retry since it's a GET request with IOException
            assertTrue(actual = resp is Success, message = "Expected Success after retry, got $resp")
            assertEquals(expected = "success", actual = resp.value.message)
            assertEquals(expected = 2, actual = callCount, message = "Should make two attempts - original + 1 retry")
        }

    @Test
    fun `serialization error produces HttpResponse Error`() =
        runTest {
            startKoin {
                modules(
                    modules =
                        fakeNetworkModule { request ->
                            respond(
                                content = "invalid json {{{",
                                status = OK,
                                headers = headersOf(name = ContentType, value = "application/json"),
                            )
                        },
                )
            }

            val client: HttpClient by inject()
            val resp = client.executeToHttpResponse<TestResponse, TestResource>(resource = TestResource())

            assertTrue(actual = resp is Error, message = "Expected Error due to serialization failure, got $resp")
            assertNotNull(actual = resp.error)
        }

    @Test
    fun `different content types are handled`() =
        runTest {
            startKoin {
                modules(
                    modules =
                        fakeNetworkModule { request ->
                            respond(
                                content = "plain text error",
                                status = BadRequest,
                                headers = headersOf(name = ContentType, value = "text/plain"),
                            )
                        },
                )
            }

            val client: HttpClient by inject()
            val resp = client.executeToHttpResponse<TestResponse, TestResource>(resource = TestResource())

            assertTrue(actual = resp is HttpResponse.BadRequest, message = "Expected BadRequest, got $resp")
            assertEquals(expected = "plain text error", actual = resp.error)
        }

    @Test
    fun `toResult properly converts all HttpResponse types`() =
        runTest {
            // Test Success
            val successResponse = Success(value = "test")
            val successResult = successResponse.toResult()
            assertTrue(actual = successResult.isSuccess)
            assertEquals(expected = "test", actual = successResult.getOrThrow())

            // Test Error
            val errorResponse = Error(error = "error message")
            val errorResult = errorResponse.toResult()
            assertTrue(actual = errorResult.isFailure)
            assertEquals(expected = "error message", actual = errorResult.exceptionOrNull()?.message)

            // Test Error with null message
            val nullErrorResponse = Error(error = null)
            val nullErrorResult = nullErrorResponse.toResult()
            assertTrue(actual = nullErrorResult.isFailure)
            assertEquals(expected = "Unknown error", actual = nullErrorResult.exceptionOrNull()?.message)

            // Test NotFound
            val notFoundResponse = NotFound(error = "not found")
            val notFoundResult = notFoundResponse.toResult()
            assertTrue(actual = notFoundResult.isFailure)
            val notFoundEx = notFoundResult.exceptionOrNull() as? city.ludos.findmybikes.core.common.ResultException.NotFound
            assertNotNull(actual = notFoundEx)
            assertEquals(expected = "not found", actual = notFoundEx.errorResponseBody)

            // Test RequestTimeout
            val timeoutResponse = RequestTimeout(message = "timeout")
            val timeoutResult = timeoutResponse.toResult()
            assertTrue(actual = timeoutResult.isFailure)
            val timeoutEx = timeoutResult.exceptionOrNull() as? city.ludos.findmybikes.core.common.ResultException.RequestTimeout
            assertNotNull(actual = timeoutEx)
            assertEquals(expected = "timeout", actual = timeoutEx.message)
        }

    @Test
    fun `POST request with IOException does not retry`() =
        runTest {
            var callCount = 0
            startKoin {
                modules(
                    modules =
                        fakeNetworkModule { request ->
                            callCount++
                            if (callCount == 1) {
                                throw IOException("First attempt fails")
                            } else {
                                respond(
                                    content = """{"message":"success"}""",
                                    status = OK,
                                    headers = headersOf(name = ContentType, value = "application/json"),
                                )
                            }
                        },
                )
            }

            val client: HttpClient by inject()
            val resp =
                client.executeToHttpResponse<TestResponse, TestResource>(
                    resource = TestResource(),
                    method = Post,
                )

            assertTrue(actual = resp is Error, message = "Expected Error due to no retry on POST, got $resp")
            assertEquals(expected = 1, actual = callCount, message = "Should only make one attempt for POST requests")
        }

    @Test
    fun `requestResourceResult with POST method works`() =
        runTest {
            startKoin {
                modules(
                    modules =
                        fakeNetworkModule { request ->
                            respond(
                                content = """{"message":"posted"}""",
                                status = OK,
                                headers = headersOf(name = ContentType, value = "application/json"),
                            )
                        },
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

            assertTrue(actual = result.isSuccess, message = "Expected Result.success, got $result")
            assertEquals(expected = "posted", actual = result.getOrThrow().message)
        }

    @Test
    fun `request builder customization works`() =
        runTest {
            var receivedHeaders: Headers? = null
            startKoin {
                modules(
                    modules =
                        fakeNetworkModule { request ->
                            receivedHeaders = request.headers
                            respond(
                                content = """{"message":"custom"}""",
                                status = OK,
                                headers = headersOf(name = ContentType, value = "application/json"),
                            )
                        },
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

            assertTrue(actual = resp is Success, message = "Expected Success, got $resp")
            assertEquals(expected = "custom", actual = resp.value.message)
            assertEquals(expected = "test-value", actual = receivedHeaders?.get("X-Custom-Header"))
        }

    @Test
    fun `unsupported HTTP method throws IllegalArgumentException`() =
        runTest {
            startKoin {
                modules(
                    modules =
                        fakeNetworkModule { request ->
                            respond(
                                content = """{"message":"test"}""",
                                status = OK,
                                headers = headersOf(name = ContentType, value = "application/json"),
                            )
                        },
                )
            }

            val client: HttpClient by inject()
            val resp =
                client.executeToHttpResponse<TestResponse, TestResource>(
                    resource = TestResource(),
                    method = HttpMethod.Head,
                )

            assertTrue(actual = resp is Error, message = "Expected Error for unsupported method, got $resp")
            assertTrue(actual = resp.error?.contains("Unsupported HTTP method") == true)
        }

    @Test
    fun `1xx status codes produce HttpResponse Error via else branch`() =
        runTest {
            startKoin {
                modules(
                    modules =
                        fakeNetworkModule { request ->
                            respond(
                                content = "continue",
                                status = HttpStatusCode.Continue, // 100
                                headers = headersOf(name = ContentType, value = "text/plain"),
                            )
                        },
                )
            }

            val client: HttpClient by inject()
            val resp = client.executeToHttpResponse<TestResponse, TestResource>(resource = TestResource())

            assertTrue(actual = resp is Error, message = "Expected Error for 1xx status code, got $resp")
            assertNotNull(actual = resp.error)
        }

    @Test
    fun `non-IOException exception does not trigger retry`() =
        runTest {
            var callCount = 0
            startKoin {
                modules(
                    modules =
                        fakeNetworkModule { request ->
                            callCount++
                            if (callCount == 1) {
                                throw RuntimeException("Non-IO exception")
                            } else {
                                respond(
                                    content = """{"message":"success"}""",
                                    status = OK,
                                    headers = headersOf(name = ContentType, value = "application/json"),
                                )
                            }
                        },
                )
            }

            val client: HttpClient by inject()
            val resp = client.executeToHttpResponse<TestResponse, TestResource>(resource = TestResource())

            assertTrue(
                actual = resp is Error,
                message = "Expected Error due to no retry on RuntimeException, got $resp",
            )
            assertEquals(expected = 1, actual = callCount, message = "Should only make one attempt for non-IOException")
        }

    @Test
    fun `retry eventually fails after max attempts`() =
        runTest {
            var callCount = 0
            startKoin {
                modules(
                    modules =
                        fakeNetworkModule { request ->
                            callCount++
                            // Always fail to test max retry limit
                            throw IOException("Always fails")
                        },
                )
            }

            val client: HttpClient by inject()
            val resp = client.executeToHttpResponse<TestResponse, TestResource>(resource = TestResource())

            assertTrue(actual = resp is Error, message = "Expected Error after max retries, got $resp")
            assertTrue(actual = callCount > 1, message = "Should have made multiple attempts: $callCount")
            assertTrue(actual = callCount <= 6, message = "Should not exceed maxRetries + 1: $callCount") // 5 retries + 1 original = 6 max
        }

    @Test
    fun `non-GET request with response error does not retry`() =
        runTest {
            var callCount = 0
            startKoin {
                modules(
                    modules =
                        fakeNetworkModule { request ->
                            callCount++
                            if (callCount == 1) {
                                respond(
                                    content = "server error",
                                    status = InternalServerError,
                                    headers = headersOf(ContentType, "text/plain"),
                                )
                            } else {
                                respond(
                                    content = """{"message":"success"}""",
                                    status = OK,
                                    headers = headersOf(ContentType, "application/json"),
                                )
                            }
                        },
                )
            }

            val client: HttpClient by inject()
            val resp =
                client.executeToHttpResponse<TestResponse, TestResource>(
                    resource = TestResource(),
                    method = Post,
                )

            assertTrue(
                actual = resp is HttpResponse.InternalServerError,
                message = "Expected InternalServerError, got $resp",
            )
            assertEquals(
                expected = 1,
                actual = callCount,
                message = "Should only make one attempt for POST with error response",
            )
        }
}
