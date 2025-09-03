/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on August 24, 2025 by nackko.
 */

package city.ludos.findmybikes.feature.find.ui.component

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign.Companion.Center
import city.ludos.findmybikes.core.design.theme.Colors
import findmybikes.composeapp.generated.resources.Res
import findmybikes.composeapp.generated.resources.status_string_template
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun FindStatusBar(
    statusText: StatusText?,
    modifier: Modifier = Modifier,
) {
    Text(
        text = statusText?.asString().orEmpty(),
        textAlign = Center,
        color = Colors.onPrimaryDark,
        modifier =
            modifier
                .testTag(tag = FIND_STATUS_BAR_TAG),
    )
}

internal sealed interface StatusText {
    data class Plain(
        val stringResource: StringResource,
    ) : StatusText

    data class Compounded(
        val template: StringResource = Res.string.status_string_template,
        val args: List<Any?> = emptyList(),
    ) : StatusText
}

@Composable
internal fun StatusText.asString(): String =
    when (this) {
        is StatusText.Plain -> stringResource(resource = stringResource)
        is StatusText.Compounded ->
            stringResource(
                resource = template,
                formatArgs = resolveArgs(args = args),
            )
    }

@Composable
private fun resolveArgs(args: List<Any?>) =
    args
        .map { arg ->
            when (arg) {
                null -> ""
                is StatusText -> arg.asString()
                else -> arg
            }
        }.toTypedArray()

internal const val FIND_STATUS_BAR_TAG = "FindStatusBar"
