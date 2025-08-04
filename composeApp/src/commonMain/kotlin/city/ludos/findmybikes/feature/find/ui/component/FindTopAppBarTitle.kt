/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 20, 2025 by nackko.
 */

package city.ludos.findmybikes.feature.find.ui.component

import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withStyle
import city.ludos.findmybikes.core.design.theme.Colors
import city.ludos.findmybikes.core.design.theme.FindMyBikesTheme
import findmybikes.composeapp.generated.resources.Res
import findmybikes.composeapp.generated.resources.hashtag_template
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.ui.tooling.preview.Preview

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun FindTopAppBarTitle(
    mobilityNetworkName: String?,
    modifier: Modifier = Modifier,
) {
    Text(
        text =
            buildTitle(
                mobilityNetworkName = mobilityNetworkName,
            ),
        color = Colors.onPrimaryLight,
        modifier = modifier,
    )
}

@Composable
private fun buildTitle(mobilityNetworkName: String?): AnnotatedString =
    buildAnnotatedString {
        val template = stringResource(resource = Res.string.hashtag_template)
        val networkName = mobilityNetworkName.orEmpty().lowercase().replace(oldValue = " ", newValue = "")

        // Split the template at the placeholder
        val parts = template.split("%1\$s")

        // Add the first part (before placeholder)
        append(parts[0].replace(oldValue = "\\", newValue = ""))

        // Add the network name with underline
        withStyle(style = SpanStyle(textDecoration = TextDecoration.Underline)) {
            append(networkName)
        }

        // Add the remaining part (after placeholder) if it exists
        if (parts.size > 1) {
            append(parts[1])
        }
    }.let { annotatedString ->
        // Apply lowercase to the entire string
        AnnotatedString(
            text = annotatedString.text.lowercase(),
            spanStyles = annotatedString.spanStyles,
        )
    }

@Preview
@Composable
private fun FindTopAppBarPreview() {
    FindMyBikesTheme {
        FindTopAppBarTitle(
            mobilityNetworkName = "bixi",
        )
    }
}
