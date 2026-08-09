/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on August 08, 2026 by nackko.
 */

package city.ludos.findmybikes.core.design.component

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment.Companion.CenterVertically
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.platform.testTag
import city.ludos.findmybikes.core.design.layout.Size.Medium
import city.ludos.findmybikes.core.design.layout.Size.Small
import org.jetbrains.compose.ui.tooling.preview.Preview

@Composable
internal fun SearchField(
    state: TextFieldState,
    label: String,
    isProgressIndicatorVisible: Boolean,
    isClearButtonVisible: Boolean,
    onClearButtonClick: () -> Unit,
    modifier: Modifier = Modifier,
    onFocusChange: ((Boolean) -> Unit)? = null,
    supportingContent: (@Composable () -> Unit)? = null,
) {
    Column(
        modifier = modifier,
    ) {
        OutlinedTextField(
            modifier =
                Modifier
                    .testTag(tag = SEARCH_FIELD_TAG)
                    .onFocusChanged { focusState ->
                        onFocusChange?.invoke(focusState.hasFocus)
                    }.fillMaxWidth(),
            state = state,
            label = {
                Text(
                    text = label,
                    style = MaterialTheme.typography.bodyMedium,
                )
            },
            trailingIcon = {
                Row(
                    verticalAlignment = CenterVertically,
                ) {
                    if (isProgressIndicatorVisible) {
                        CircularProgressIndicator(
                            strokeWidth = Small.XXs,
                            modifier =
                                Modifier
                                    .testTag(tag = SEARCH_FIELD_PROGRESS_INDICATOR_TAG)
                                    .size(Medium.S),
                        )
                    }

                    SearchFieldClearButton(
                        isVisible = isClearButtonVisible,
                        onClick = onClearButtonClick,
                    )
                }
            },
            lineLimits = TextFieldLineLimits.SingleLine,
            colors =
                OutlinedTextFieldDefaults.colors(
                    focusedLabelColor = MaterialTheme.colorScheme.onSurface,
                    focusedTextColor = MaterialTheme.colorScheme.onSurface,
                    unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
                    unfocusedLabelColor = MaterialTheme.colorScheme.onSurface,
                ),
        )

        supportingContent?.invoke()
    }
}

@Preview
@Composable
private fun SearchFieldPreview() {
    SearchField(
        state = TextFieldState(initialText = "Berri"),
        label = "Search",
        isProgressIndicatorVisible = true,
        isClearButtonVisible = true,
        onClearButtonClick = {},
    )
}

internal const val SEARCH_FIELD_TAG = "SearchField:TextField"
internal const val SEARCH_FIELD_PROGRESS_INDICATOR_TAG = "SearchField:ProgressIndicator"
