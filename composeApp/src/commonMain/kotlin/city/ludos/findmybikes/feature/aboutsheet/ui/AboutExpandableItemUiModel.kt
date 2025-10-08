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
import findmybikes.composeapp.generated.resources.Res
import findmybikes.composeapp.generated.resources.about_thks_eskerda_reason
import findmybikes.composeapp.generated.resources.about_thks_issa_reason
import findmybikes.composeapp.generated.resources.about_thks_julien_reason
import findmybikes.composeapp.generated.resources.about_thks_manue_reason
import findmybikes.composeapp.generated.resources.about_thks_testers_name
import findmybikes.composeapp.generated.resources.about_thks_testers_reason
import findmybikes.composeapp.generated.resources.about_thks_tim_reason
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
        val nameResource: StringResource,
        val websiteUrl: String,
        override val childrenList: List<AboutExpandableItemUiModel> = emptyList(),
    ) : AboutExpandableItemUiModel(id = id, childrenList = childrenList)

    @KoverExclude
    sealed class AboutThanksItemUiModel(
        override val id: String,
        open val name: String,
        open val reasonResource: StringResource,
        open val websiteUrl: String? = null,
    ) : AboutExpandableItemUiModel(id = id, childrenList = emptyList()) {
        @KoverExclude
        data class Tim(
            override val id: String = THANKS_TIM,
            override val name: String = THANKS_TIM,
            override val reasonResource: StringResource = Res.string.about_thks_tim_reason,
        ) : AboutThanksItemUiModel(id = id, name = name, reasonResource = reasonResource)

        @KoverExclude
        data class Issa(
            override val id: String = THANKS_ISSA,
            override val name: String = THANKS_ISSA,
            override val reasonResource: StringResource = Res.string.about_thks_issa_reason,
        ) : AboutThanksItemUiModel(id = id, name = name, reasonResource = reasonResource)

        @KoverExclude
        data class Manue(
            override val id: String = THANKS_MANUE,
            override val name: String = THANKS_MANUE,
            override val reasonResource: StringResource = Res.string.about_thks_manue_reason,
        ) : AboutThanksItemUiModel(id = id, name = name, reasonResource = reasonResource)

        @KoverExclude
        data class Julien(
            override val id: String = THANKS_JULIEN,
            override val name: String = THANKS_JULIEN,
            override val reasonResource: StringResource = Res.string.about_thks_julien_reason,
        ) : AboutThanksItemUiModel(id = id, name = name, reasonResource = reasonResource)

        @KoverExclude
        data class Eskerda(
            override val id: String = THANKS_ESKERDA,
            override val name: String = THANKS_ESKERDA,
            override val reasonResource: StringResource = Res.string.about_thks_eskerda_reason,
            override val websiteUrl: String? = "https://eskerda.com/",
        ) : AboutThanksItemUiModel(id = id, name = name, reasonResource = reasonResource)

        @KoverExclude
        data class Testers(
            override val id: String = THANKS_TESTERS_ID,
            override val reasonResource: StringResource = Res.string.about_thks_testers_reason,
            val nameResource: StringResource = Res.string.about_thks_testers_name,
        ) : AboutThanksItemUiModel(id = id, name = "", reasonResource = reasonResource)
    }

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

private const val THANKS_TIM = "Tim"
private const val THANKS_MANUE = "Manue"
private const val THANKS_ISSA = "Issa"
private const val THANKS_JULIEN = "Julien"
private const val THANKS_ESKERDA = "eskerda"
private const val THANKS_TESTERS_ID = "testers"
