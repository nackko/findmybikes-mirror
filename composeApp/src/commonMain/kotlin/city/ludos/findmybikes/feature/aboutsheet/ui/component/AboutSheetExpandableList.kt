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
import city.ludos.findmybikes.core.annotation.KoverExclude
import city.ludos.findmybikes.feature.aboutsheet.ui.AboutExpandableItemUiModel
import city.ludos.findmybikes.feature.aboutsheet.ui.AboutExpandableItemUiModel.AboutDependencyRootItemUiModel
import city.ludos.findmybikes.feature.aboutsheet.ui.AboutExpandableItemUiModel.AboutRootExpandableItemUiModel
import city.ludos.findmybikes.feature.aboutsheet.ui.LicenseName
import city.ludos.findmybikes.feature.aboutsheet.ui.LicenseText

@KoverExclude
@Composable
internal fun AboutSheetExpandableList(
    modifier: Modifier = Modifier,
    dependencyList: List<AboutExpandableItemUiModel>,
    onLicenseClick: (LicenseName, LicenseText) -> Unit,
) {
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
                    AboutExpandableRootItem(
                        model = model,
                        level = 0,
                        expandedIds = expandedIds,
                        onToggle = { id ->
                            expandedIds =
                                if (expandedIds.contains(id)) {
                                    expandedIds - id
                                } else {
                                    expandedIds + id
                                }
                        },
                        onLicenseClick = onLicenseClick, // todo: FMB-260 -- this should not be here
                    )
                }

                is AboutDependencyRootItemUiModel,
                is AboutExpandableItemUiModel.AboutDependencyLeafItemUiModel,
                -> { /* no op */ }
            }
        }
    }
}
