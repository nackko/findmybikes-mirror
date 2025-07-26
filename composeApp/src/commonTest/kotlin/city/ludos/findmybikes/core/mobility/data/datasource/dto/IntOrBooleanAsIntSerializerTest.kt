/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 25, 2025 by nackko.
 */

package city.ludos.findmybikes.core.mobility.data.datasource.dto

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class IntOrBooleanAsIntSerializerTest {
    private val json =
        Json {
            ignoreUnknownKeys = true
            encodeDefaults = false
        }

    @Serializable
    private data class Wrapper(
        @Serializable(with = IntOrBooleanAsIntSerializer::class)
        val value: Int? = null,
    )

    @Test fun `deserialize int value`() {
        val result = json.decodeFromString<Wrapper>("""{"value": 42}""")
        assertEquals(42, result.value)
    }

    @Test fun `deserialize negative int value`() {
        val result = json.decodeFromString<Wrapper>("""{"value": -12}""")
        assertEquals(-12, result.value)
    }

    @Test fun `deserialize boolean true as 1`() {
        val result = json.decodeFromString<Wrapper>("""{"value": true}""")
        assertEquals(1, result.value)
    }

    @Test fun `deserialize boolean false as 0`() {
        val result = json.decodeFromString<Wrapper>("""{"value": false}""")
        assertEquals(0, result.value)
    }

    @Test fun `deserialize string int value`() {
        val result = json.decodeFromString<Wrapper>("""{"value": "7"}""")
        assertEquals(7, result.value)
    }

    @Test fun `deserialize negative string int value`() {
        val result = json.decodeFromString<Wrapper>("""{"value": "-4"}""")
        assertEquals(-4, result.value)
    }

    @Test fun `deserialize string boolean returns null`() {
        val result = json.decodeFromString<Wrapper>("""{"value": "true"}""")
        assertNull(result.value)
    }

    @Test fun `deserialize invalid string returns null`() {
        val result = json.decodeFromString<Wrapper>("""{"value": "foo"}""")
        assertNull(result.value)
    }

    @Test fun `deserialize float returns null`() {
        val result = json.decodeFromString<Wrapper>("""{"value": 1.5}""")
        assertNull(result.value)
    }

    @Test fun `deserialize object returns null`() {
        val result = json.decodeFromString<Wrapper>("""{"value": {"foo":"bar"}}""")
        assertNull(result.value)
    }

    @Test fun `deserialize array returns null`() {
        val result = json.decodeFromString<Wrapper>("""{"value": [1,2,3]}""")
        assertNull(result.value)
    }

    @Test fun `deserialize null returns null`() {
        val result = json.decodeFromString<Wrapper>("""{"value": null}""")
        assertNull(result.value)
    }

    @Test fun `serialize int value`() {
        val result = json.encodeToString(Wrapper(99))
        assertEquals("""{"value":99}""", result)
    }

    @Test fun `serialize null value`() {
        val result = json.encodeToString(Wrapper(null))
        assertEquals("""{}""", result)
    }
}
