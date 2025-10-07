/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on October 04, 2025 by nackko.
 */

package city.ludos.findmybikes.feature.aboutsheet.ui.component

import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import city.ludos.findmybikes.BuildKonfig
import city.ludos.findmybikes.core.annotation.KoverExclude
import city.ludos.findmybikes.feature.aboutsheet.ui.AboutExpandableItemUiModel
import city.ludos.findmybikes.feature.aboutsheet.ui.AboutExpandableItemUiModel.AboutDependencyLeafItemUiModel
import city.ludos.findmybikes.feature.aboutsheet.ui.AboutExpandableItemUiModel.AboutDependencyRootItemUiModel
import city.ludos.findmybikes.feature.aboutsheet.ui.AboutExpandableItemUiModel.AboutRootExpandableItemUiModel
import city.ludos.findmybikes.feature.aboutsheet.ui.AboutExpandableItemUiModel.AboutThanksItemUiModel
import city.ludos.findmybikes.feature.aboutsheet.ui.LicenseName
import city.ludos.findmybikes.feature.aboutsheet.ui.LicenseText
import findmybikes.composeapp.generated.resources.Res
import findmybikes.composeapp.generated.resources.about_feedback_email_subject
import org.jetbrains.compose.resources.stringResource

@KoverExclude
@Composable
internal fun AboutSheetExpandableList(
    modifier: Modifier = Modifier,
    dependencyList: List<AboutExpandableItemUiModel>,
    onLicenseClick: (LicenseName, LicenseText) -> Unit,
) {
    val uriHandler = LocalUriHandler.current

    var expandedIds by remember { mutableStateOf(setOf<String>()) }

    LazyColumn(
        modifier = modifier,
    ) {
        items(
            items = dependencyList,
            key = { model -> model.id },
        ) { model ->
            when (model) {
                is AboutRootExpandableItemUiModel -> {
                    val feedbackEmailSubject = stringResource(resource = Res.string.about_feedback_email_subject)

                    AboutExpandableRootItem(
                        model = model,
                        level = 0,
                        expandedIds = expandedIds,
                        onClick = { id ->
                            if (model.hasChildren) {
                                expandedIds =
                                    if (expandedIds.contains(id)) {
                                        expandedIds - id
                                    } else {
                                        expandedIds + id
                                    }
                            } else {
                                val uri =
                                    if (model.websiteUrl.contains("mailto:")) {
                                        "${model.websiteUrl}?subject=$feedbackEmailSubject ${BuildKonfig.VERSION_NAME}"
                                    } else {
                                        model.websiteUrl
                                    }
                                uriHandler.openUri(uri = uri)
                            }
                        },
                        onLicenseClick = onLicenseClick, // todo: FMB-260 -- this should not be here
                    )
                }

                is AboutDependencyRootItemUiModel,
                is AboutDependencyLeafItemUiModel,
                is AboutThanksItemUiModel,
                -> {
                    throw IllegalArgumentException("Unsupported about root item type: ${model::class.simpleName}")
                }
            }
        }
    }
}
