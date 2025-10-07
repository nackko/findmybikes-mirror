/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on October 07, 2025 by nackko.
 */

package city.ludos.findmybikes.feature.aboutsheet.ui.component

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.times
import city.ludos.findmybikes.core.annotation.KoverExclude
import city.ludos.findmybikes.core.design.layout.Padding
import city.ludos.findmybikes.feature.aboutsheet.ui.AboutExpandableItemUiModel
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
    onClick: (String) -> Unit,
    onLicenseClick: (LicenseName, LicenseText) -> Unit,
) {
    AboutExpandableItem(
        modifier = modifier,
        model = model,
        level = level,
        expandedIds = expandedIds,
        onClick = onClick,
        childrenContent = {
            Column {
                model.childrenList.forEach { child ->
                    when (child) {
                        is AboutDependencyRootItemUiModel -> {
                            AboutDependencyRootItem(
                                model = child,
                                level = 1,
                                onLicenseClick = onLicenseClick,
                            )
                        }
                        is AboutExpandableItemUiModel.AboutThanksItemUiModel -> {
                            AboutThanksItem(
                                modifier =
                                    Modifier
                                        .padding(horizontal = 2 * INDENT_SIZE)
                                        .padding(vertical = Padding.Small.M),
                                model = child,
                            )
                        }
                        is AboutRootExpandableItemUiModel,
                        is AboutExpandableItemUiModel.AboutDependencyLeafItemUiModel,
                        -> {
                            throw IllegalArgumentException("Unsupported about root item child type: ${child::class.simpleName}")
                        }
                    }
                }
            }
        },
    ) {
        AboutExpandableRootItemContent(
            title = stringResource(resource = model.nameResource),
        )
    }
}
