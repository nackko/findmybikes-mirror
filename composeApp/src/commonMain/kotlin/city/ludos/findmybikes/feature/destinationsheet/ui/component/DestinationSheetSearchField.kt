/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 27, 2025 by nackko.
 */

package city.ludos.findmybikes.feature.destinationsheet.ui.component

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment.Companion.CenterEnd
import androidx.compose.ui.Alignment.Companion.CenterVertically
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.platform.testTag
import city.ludos.findmybikes.core.design.layout.Size.Medium
import city.ludos.findmybikes.core.design.layout.Size.Small
import city.ludos.findmybikes.feature.destinationsheet.ui.SEARCH_FIELD_TAG
import findmybikes.composeapp.generated.resources.Res
import findmybikes.composeapp.generated.resources.here_power
import findmybikes.composeapp.generated.resources.search_field_label
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun DestinationSheetSearchField(
    searchFieldText: String,
    attributionTextAlpha: Float,
    isProgressIndicatorVisible: Boolean,
    isClearButtonVisible: Boolean,
    onClearButtonClick: () -> Unit,
    onValueChange: (String) -> Unit,
    onFocusChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier,
    ) {
        OutlinedTextField(
            modifier =
                Modifier
                    .testTag(tag = SEARCH_FIELD_TAG)
                    .onFocusChanged { focusState ->
                        onFocusChange(focusState.hasFocus)
                    }.fillMaxWidth(),
            value = searchFieldText,
            onValueChange = onValueChange,
            label = {
                Text(
                    text = stringResource(Res.string.search_field_label),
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
                                    .testTag(PROGRESS_INDICATOR_TAG)
                                    .size(Medium.S),
                        )
                    }

                    DestinationSheetSearchFieldClearButton(
                        isVisible = isClearButtonVisible,
                        onClick = onClearButtonClick,
                    )
                }
            },
            singleLine = true,
            colors =
                OutlinedTextFieldDefaults.colors(
                    focusedLabelColor = MaterialTheme.colorScheme.inverseOnSurface,
                    focusedTextColor = MaterialTheme.colorScheme.inverseOnSurface,
                    unfocusedTextColor = MaterialTheme.colorScheme.inverseOnSurface,
                    unfocusedLabelColor = MaterialTheme.colorScheme.inverseOnSurface,
                ),
        )

        Box(
            contentAlignment = CenterEnd,
            modifier =
                Modifier
                    .alpha(attributionTextAlpha)
                    .fillMaxWidth(),
        ) {
            Text(
                text = stringResource(Res.string.here_power),
                style = MaterialTheme.typography.labelSmall,
            )
        }
    }
}

internal const val PROGRESS_INDICATOR_TAG = "DestinationSheetSearchField:ProgressIndicator"
