/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on August 08, 2026 by nackko.
 */

package city.ludos.findmybikes.feature.originlist.ui.component

import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import city.ludos.findmybikes.core.design.component.SearchField
import findmybikes.composeapp.generated.resources.Res
import findmybikes.composeapp.generated.resources.station_filter_label
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.ui.tooling.preview.Preview

@Composable
internal fun OriginListFilterField(
    state: TextFieldState,
    onClearClick: () -> Unit,
    onFocusChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    SearchField(
        modifier =
            modifier
                .testTag(tag = ORIGIN_LIST_FILTER_FIELD_TAG),
        state = state,
        label = stringResource(resource = Res.string.station_filter_label),
        isProgressIndicatorVisible = false,
        isClearButtonVisible = state.text.isNotEmpty(),
        onClearButtonClick = onClearClick,
        onFocusChange = onFocusChange,
    )
}

@Preview
@Composable
private fun OriginListFilterFieldPreview() {
    OriginListFilterField(
        state = TextFieldState(initialText = "Berri"),
        onClearClick = {},
        onFocusChange = {},
    )
}

internal const val ORIGIN_LIST_FILTER_FIELD_TAG = "OriginListFilterField:Field"
