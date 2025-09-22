/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on September 21, 2025 by nackko.
 */

package city.ludos.findmybikes.framework.network.location.api

import city.ludos.findmybikes.BuildKonfig
import city.ludos.findmybikes.core.annotation.KoverExclude
import io.ktor.resources.Resource
import kotlinx.serialization.SerialName

@KoverExclude
@Resource(path = "v1/autosuggest")
data class HereAutoSuggestResource(
    @SerialName("q")
    val query: String,
    @SerialName("lang")
    val languageBcp47: String,
    @SerialName("in")
    val inCircleString: String,
    val apiKey: String = BuildKonfig.HERE_API_KEY,
)
