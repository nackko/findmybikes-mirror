/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on October 06, 2025 by nackko.
 */

package city.ludos.findmybikes.feature.aboutsheet.ui

import city.ludos.findmybikes.core.annotation.KoverExclude
import city.ludos.findmybikes.core.domain.appstate.entity.Dependency
import city.ludos.findmybikes.feature.aboutsheet.ui.AboutExpandableItemUiModel.AboutDependencyLeafItemUiModel
import city.ludos.findmybikes.feature.aboutsheet.ui.AboutExpandableItemUiModel.AboutDependencyRootItemUiModel
import org.jetbrains.compose.resources.StringResource
import kotlin.collections.component1
import kotlin.collections.component2

internal typealias LicenseName = String
internal typealias LicenseText = String

@KoverExclude
sealed class AboutExpandableItemUiModel(
    open val id: String,
    open val childrenList: List<AboutExpandableItemUiModel> = emptyList(),
) {
    val hasChildren: Boolean get() = childrenList.isNotEmpty()

    @KoverExclude
    data class AboutRootExpandableItemUiModel(
        override val id: String,
        val nameResource: StringResource? = null,
        override val childrenList: List<AboutExpandableItemUiModel> = emptyList(),
    ) : AboutExpandableItemUiModel(id = id, childrenList = childrenList)

    @KoverExclude
    data class AboutDependencyRootItemUiModel(
        override val id: String,
        override val childrenList: List<AboutExpandableItemUiModel>,
        val dependencyName: String,
        val description: String,
    ) : AboutExpandableItemUiModel(id = id, childrenList = childrenList)

    @KoverExclude
    data class AboutDependencyLeafItemUiModel(
        override val id: String,
        val artifactName: String,
        val artifactVersion: String,
        val websiteUrl: String,
        val copyright: String,
        val licenseMap: Map<LicenseName, LicenseText>,
    ) : AboutExpandableItemUiModel(id = id)
}

@KoverExclude
internal fun List<Dependency>.toExpandableUiModelList(): List<AboutDependencyRootItemUiModel> =
    map { dependency ->
        dependency.copy(
            name =
                when {
                    dependency.name.contains("ktor") -> "Ktor"
                    dependency.name.contains("kotlinx") -> "Kotlinx"
                    dependency.name.contains("Lifecycle") -> "Lifecycle"
                    dependency.name.contains("LiveData") -> "Lifecycle"
                    dependency.name.contains("play-services") -> "Play Services"
                    dependency.name.contains("MapLibre") -> "MapLibre"
                    dependency.name.contains("Support") -> "Support"
                    else -> dependency.name
                },
        )
    }.groupBy { it.name }
        .map { (name, childrenList) ->
            val descriptionList = childrenList.map { it.description }.distinct()

            AboutDependencyRootItemUiModel(
                id = name,
                dependencyName = name,
                description = descriptionList.joinToString(separator = ","),
                childrenList =
                    childrenList
                        .map { child -> child.toUiModel() },
            )
        }

@KoverExclude
private fun Dependency.toUiModel(): AboutDependencyLeafItemUiModel =
    AboutDependencyLeafItemUiModel(
        id = id,
        artifactName = id,
        artifactVersion = version.orEmpty(),
        websiteUrl = website.orEmpty(),
        copyright = copyright,
        licenseMap = licenseList.associate { license -> license.name to license.content.orEmpty() },
    )
