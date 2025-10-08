/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on October 07, 2025 by nackko.
 */

package city.ludos.findmybikes.feature.aboutsheet.ui.component

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import city.ludos.findmybikes.core.annotation.KoverExclude
import city.ludos.findmybikes.feature.aboutsheet.ui.AboutExpandableItemUiModel.AboutThanksItemUiModel
import city.ludos.findmybikes.feature.aboutsheet.ui.AboutExpandableItemUiModel.AboutThanksItemUiModel.Testers
import findmybikes.composeapp.generated.resources.Res
import findmybikes.composeapp.generated.resources.about_thks_testers_name
import org.jetbrains.compose.resources.stringResource

@KoverExclude
@Composable
internal fun AboutThanksItem(
    modifier: Modifier = Modifier,
    model: AboutThanksItemUiModel,
) {
    val uriHandler = LocalUriHandler.current

    Column(
        modifier =
            modifier
                .clickable {
                    model.websiteUrl?.let { url ->
                        uriHandler.openUri(uri = url)
                    }
                },
    ) {
        AboutThanksItemName(
            name =
                if (model is Testers) {
                    stringResource(resource = Res.string.about_thks_testers_name)
                } else {
                    model.name
                },
        )
        AboutThanksItemReason(
            reason = stringResource(resource = model.reasonResource),
        )
    }
}
