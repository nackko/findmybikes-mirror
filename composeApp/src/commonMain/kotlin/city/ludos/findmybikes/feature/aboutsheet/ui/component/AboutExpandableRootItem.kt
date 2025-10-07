/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on October 07, 2025 by nackko.
 */

package city.ludos.findmybikes.feature.aboutsheet.ui.component

import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import city.ludos.findmybikes.core.annotation.KoverExclude
import city.ludos.findmybikes.feature.aboutsheet.ui.AboutExpandableItemUiModel.AboutDependencyRootItemUiModel
import city.ludos.findmybikes.feature.aboutsheet.ui.AboutExpandableItemUiModel.AboutRootExpandableItemUiModel
import city.ludos.findmybikes.feature.aboutsheet.ui.LicenseName
import city.ludos.findmybikes.feature.aboutsheet.ui.LicenseText
import org.jetbrains.compose.resources.stringResource

@KoverExclude
@Composable
internal fun AboutExpandableRootItem(
    modifier: Modifier = Modifier,
    model: AboutRootExpandableItemUiModel,
    level: Int,
    expandedIds: Set<String>,
    onToggle: (String) -> Unit,
    onLicenseClick: (LicenseName, LicenseText) -> Unit,
) {
    AboutExpandableItem(
        modifier = modifier,
        model = model,
        level = level,
        expandedIds = expandedIds,
        onClick = onToggle,
        childrenContent = {
            Column {
                model.childrenList.forEach { child ->
                    if (child is AboutDependencyRootItemUiModel) {
                        AboutDependencyRootItem(
                            model = child,
                            level = 1,
                            onLicenseClick = onLicenseClick,
                        )
                    }
                }
            }
        },
    ) {
        AboutExpandableRootItemContent(
            title =
                if (model.nameResource != null) {
                    stringResource(resource = model.nameResource)
                } else {
                    ""
                },
        )
    }
}
