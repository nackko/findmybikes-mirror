/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on September 07, 2025 by nackko.
 */

package city.ludos.findmybikes.feature.destinationsheet.ui.component

import androidx.compose.animation.core.EaseInOutCubic
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextAlign

@Composable
internal fun DestinationSheetFavoriteListItemName(
    text: String,
    isEditMode: Boolean,
    onTextChange: (String) -> Unit,
    onEditDone: () -> Unit,
    textAlign: TextAlign,
    textAlpha: Float,
    staticTextAlpha: Boolean,
    modifier: Modifier = Modifier,
) {
    val focusRequester = remember { FocusRequester() }
    val keyboardController = LocalSoftwareKeyboardController.current

    // Only maintain selection state locally, text comes from ViewModel
    var selection by remember { mutableStateOf(TextRange.Zero) }

    // Create TextFieldValue from ViewModel text + local selection
    val textFieldValue = TextFieldValue(text = text, selection = selection)

    LaunchedEffect(isEditMode) {
        if (isEditMode) {
            selection = TextRange(0, text.length)
            focusRequester.requestFocus()
            keyboardController?.show()
        } else {
            keyboardController?.hide()
        }
    }

    val animatedAlpha by animateFloatAsState(
        targetValue = textAlpha,
        animationSpec =
            tween(
                durationMillis = TEXT_ALPHA_ANIMATION_DURATION_MILLIS,
                easing = EaseInOutCubic,
            ),
        label = TEXT_ALPHA_ANIMATION_LABEL,
    )

    if (isEditMode) {
        BasicTextField(
            value = textFieldValue,
            onValueChange = { newValue ->
                // Update local selection state
                selection = newValue.selection
                // Send text changes to ViewModel
                onTextChange(newValue.text)
            },
            modifier =
                modifier
                    .focusRequester(focusRequester),
            textStyle =
                LocalTextStyle.current.copy(
                    textAlign = textAlign,
                    color = LocalTextStyle.current.color.copy(alpha = textAlpha),
                ),
            cursorBrush = SolidColor(MaterialTheme.colorScheme.secondary),
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
            keyboardActions =
                KeyboardActions(
                    onDone = {
                        onEditDone()
                        keyboardController?.hide()
                    },
                ),
            singleLine = true,
        )
    } else {
        Text(
            modifier =
                modifier
                    .testTag(tag = DESTINATION_FAVORITE_ITEM_NAME_TAG)
                    .alpha(if (staticTextAlpha) textAlpha else animatedAlpha),
            text = text,
            style = MaterialTheme.typography.titleMedium,
            textAlign = textAlign,
        )
    }
}

internal const val DESTINATION_FAVORITE_ITEM_NAME_TAG = "DestinationSheetFavoriteListItem:Name"

private const val TEXT_ALPHA_ANIMATION_DURATION_MILLIS = 180
private const val TEXT_ALPHA_ANIMATION_LABEL = "nameAlpha"
