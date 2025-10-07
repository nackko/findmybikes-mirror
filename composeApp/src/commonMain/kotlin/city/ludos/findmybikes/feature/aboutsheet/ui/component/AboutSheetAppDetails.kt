/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on October 07, 2025 by nackko.
 */

package city.ludos.findmybikes.feature.aboutsheet.ui.component

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement.Center
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment.Companion.CenterVertically
import androidx.compose.ui.Modifier
import city.ludos.findmybikes.BuildKonfig
import city.ludos.findmybikes.core.annotation.KoverExclude
import city.ludos.findmybikes.core.design.graphic.Icons
import city.ludos.findmybikes.core.design.layout.Padding
import findmybikes.composeapp.generated.resources.Res
import findmybikes.composeapp.generated.resources.app_name
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

@KoverExclude
@Composable
internal fun AboutSheetAppDetails(modifier: Modifier = Modifier) {
    Row(
        modifier =
            modifier
                .padding(all = Padding.Small.S),
        verticalAlignment = CenterVertically,
        horizontalArrangement = Center,
    ) {
        Image(
            painter =
                painterResource(resource = Icons.appLogo),
            contentDescription = null,
        )

        Text(
            modifier = Modifier.padding(start = Padding.Small.M),
            text = "${stringResource(resource = Res.string.app_name)} -- v${BuildKonfig.VERSION_NAME}\n© ludos.city inc.",
            style = MaterialTheme.typography.headlineMedium,
        )
    }
}
