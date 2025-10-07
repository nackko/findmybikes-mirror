/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on October 04, 2025 by nackko.
 */

package city.ludos.findmybikes.feature.aboutsheet.ui.component

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import city.ludos.findmybikes.core.annotation.KoverExclude
import city.ludos.findmybikes.core.design.theme.FindMyBikesTheme
import city.ludos.findmybikes.feature.aboutsheet.ui.AboutExpandableItemUiModel.AboutDependencyLeafItemUiModel
import city.ludos.findmybikes.feature.aboutsheet.ui.LicenseName
import city.ludos.findmybikes.feature.aboutsheet.ui.LicenseText
import org.jetbrains.compose.ui.tooling.preview.Preview

@Composable
@KoverExclude
internal fun AboutDependencyLeafItem(
    modifier: Modifier = Modifier,
    model: AboutDependencyLeafItemUiModel,
    level: Int,
    expandedIds: Set<String>,
    onLicenseClick: (LicenseName, LicenseText) -> Unit,
) {
    val uriHandler = LocalUriHandler.current

    AboutExpandableItem(
        modifier = modifier,
        model = model,
        level = level,
        expandedIds = expandedIds,
        childrenContent = {},
        onClick = {
            uriHandler.openUri(uri = model.websiteUrl)
        },
    ) {
        with(model) {
            AboutDependencyLeafItemContent(
                artifactName = artifactName,
                artifactVersion = artifactVersion,
                websiteUrl = websiteUrl,
                copyright = copyright,
                licenseMap = licenseMap,
                onLicenseClick = onLicenseClick,
            )
        }
    }
}

@Preview(heightDp = 200, showBackground = true) // provide previews with multiple lenghts and shit
@Composable
private fun InfoNestedExpandableItemPreviewNoChildren() {
    FindMyBikesTheme {
        AboutDependencyLeafItem(
            model =
                AboutDependencyLeafItemUiModel(
                    id = "id",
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
            level = 1,
            expandedIds = emptySet(),
            onLicenseClick = { _, _ -> },
        )
    }
}
