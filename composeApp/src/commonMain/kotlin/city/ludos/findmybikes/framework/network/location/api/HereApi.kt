/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on September 21, 2025 by nackko.
 */

package city.ludos.findmybikes.framework.network.location.api

import city.ludos.findmybikes.data.remote.here.autosuggest.dto.AutosuggestResponseDto
import city.ludos.findmybikes.framework.network.executeToResult
import io.ktor.client.HttpClient

class HereApi(
    private val httpClient: HttpClient,
) {
    suspend fun getSuggestionList(
        query: String,
        inCircleString: String,
        languageBcp47: String,
    ): Result<AutosuggestResponseDto> =
        httpClient.executeToResult(
            resource =
                HereAutoSuggestResource(
                    query = query,
                    inCircleString = inCircleString,
                    languageBcp47 = languageBcp47,
                ),
        )
}
