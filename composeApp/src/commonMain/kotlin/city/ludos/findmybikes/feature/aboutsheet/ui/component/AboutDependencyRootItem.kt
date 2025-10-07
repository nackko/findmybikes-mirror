/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on October 04, 2025 by nackko.
 */

package city.ludos.findmybikes.feature.aboutsheet.ui.component

import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import city.ludos.findmybikes.core.design.theme.FindMyBikesTheme
import city.ludos.findmybikes.feature.aboutsheet.ui.AboutExpandableItemUiModel.AboutDependencyLeafItemUiModel
import city.ludos.findmybikes.feature.aboutsheet.ui.AboutExpandableItemUiModel.AboutDependencyRootItemUiModel
import city.ludos.findmybikes.feature.aboutsheet.ui.LicenseName
import city.ludos.findmybikes.feature.aboutsheet.ui.LicenseText
import org.jetbrains.compose.ui.tooling.preview.Preview

@Composable
internal fun AboutDependencyRootItem(
    modifier: Modifier = Modifier,
    model: AboutDependencyRootItemUiModel,
    level: Int,
    onLicenseClick: (LicenseName, LicenseText) -> Unit,
) {
    var expandedIds by remember { mutableStateOf(setOf<String>()) }

    AboutExpandableItem(
        modifier = modifier,
        model = model,
        level = level,
        expandedIds = expandedIds,
        onClick = { id ->
            expandedIds =
                if (expandedIds.contains(id)) {
                    expandedIds - id
                } else {
                    expandedIds + id
                }
        },
        childrenContent = {
            Column {
                model.childrenList.forEach { child ->
                    AboutDependencyLeafItem(
                        model = child as AboutDependencyLeafItemUiModel,
                        level = level + 1,
                        expandedIds = expandedIds,
                        onLicenseClick = onLicenseClick,
                    )
                }
            }
        },
    ) {
        AboutDependencyRootItemContent(
            modifier =
                Modifier
                    .weight(1f),
            name = model.dependencyName,
            description = model.description,
        )
    }
}

@Preview(heightDp = 200, showBackground = true)
@Composable
private fun InfoNestedExpandableItemPreviewWithChildren() {
    FindMyBikesTheme {
        AboutDependencyRootItem(
            model =
                AboutDependencyRootItemUiModel(
                    id = "id",
                    dependencyName = "Ktor",
                    description = "Ktor is a framework for quickly creating web applications in Kotlin woth minimal effort.",
                    childrenList =
                        listOf(
                            AboutDependencyLeafItemUiModel(
                                id = "idchild",
                                artifactName = "blabla",
                                artifactVersion = "1.0.0",
                                websiteUrl = "https://ludos.city",
                                copyright = "The Android open source project",
                                licenseMap =
                                    mapOf(
                                        "MIT License" to "MIT License",
                                        "Apache License 2.0" to "Apache 2.0",
                                    ),
                            ),
                        ),
                ),
            level = 0,
            onLicenseClick = { _, _ -> },
        )
    }
}
