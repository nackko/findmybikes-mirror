/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 06, 2025 by nackko.
 */

import org.jlleitschuh.gradle.ktlint.KtlintExtension
import org.jlleitschuh.gradle.ktlint.reporter.ReporterType
import org.jlleitschuh.gradle.ktlint.tasks.BaseKtLintCheckTask

plugins {
    // this is necessary to avoid the plugins to be loaded multiple times
    // in each subproject's classloader
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.android.multiplatform.library) apply false
    alias(libs.plugins.buildKonfig) apply false
    alias(libs.plugins.compose.hotReload) apply false
    alias(libs.plugins.compose.multiplatform) apply false
    alias(libs.plugins.compose.compiler) apply false
    alias(libs.plugins.kotlin.jvm) apply false
    alias(libs.plugins.kotlin.multiplatform) apply false
    alias(libs.plugins.ktlint) apply false
    alias(libs.plugins.playPublisher) apply false
    alias(libs.plugins.serialization) apply false
    alias(libs.plugins.kover)
    alias(libs.plugins.sonar)
}

sonar {
    properties {
        property("sonar.projectKey", "nackko_findmybikes_b73c424a-9108-4f91-a605-51d001e15abb")
        property("sonar.projectName", "findmybikes")
        property("sonar.qualitygate.wait", true)

        property("sonar.coverage.exclusions", "**/di/**," +
                "**/city/ludos/findmybikes/core/map/AndroidMapLibreController.kt," +
                "**/city/ludos/findmybikes/core/map/IosMapLibreController.kt," +

                "**/city/ludos/findmybikes/core/map/ui/MapView.android.kt," +
                "**/city/ludos/findmybikes/core/location/domain/usecase/ThrottledSearchUseCase.kt," +
                "**/city/ludos/findmybikes/FindMyBikesApp.kt," +
                "**/city/ludos/findmybikes/navigation/NavGraph.kt," +
                "**/city/ludos/findmybikes/core/map/ui/MapView.android.kt," +
                "**/city/ludos/findmybikes/core/map/ui/MapView.ios.kt," +
                "**/city/ludos/findmybikes/Platform.android.kt," +
                "**/city/ludos/findmybikes/Platform.jvm.kt," +
                "**/city/ludos/findmybikes/core/design/theme/Theme.kt," +
                "**/navigation/**," +
                "**/city/ludos/findmybikes/feature/find/view/FindNavigation.kt," +
                "**/city/ludos/findmybikes/MainActivity.kt," +
                "**/city/ludos/findmybikes/MainViewController.kt," +
                "**/city/ludos/findmybikes/App.kt," +
                "**/city/ludos/findmybikes/main.kt,")

        // no wildcard support, let's generate the report names dynamically
        property("sonar.androidLint.reportPaths", subprojects.flatMap { subproject ->
            fileTree(subproject.layout.buildDirectory.dir("reports").get().asFile) {
                include("lint-*.xml")
            }.files.map { it.absolutePath }
        }.joinToString(","))
        property("sonar.kotlin.ktlint.reportPaths", subprojects.flatMap { subproject ->
            fileTree(subproject.layout.buildDirectory.dir("reports/ktlint").get().asFile) {
                include("**/*.xml") /* */
            }.files.map { it.absolutePath }
        }.joinToString(","))
        property("sonar.coverage.jacoco.xmlReportPaths", subprojects.flatMap { subproject ->
            fileTree(subproject.layout.buildDirectory.dir("reports/kover").get().asFile) {
                include("report.xml")
            }.files.map { it.absolutePath }
        }.joinToString(","))
    }
}

subprojects {
    apply(plugin = rootProject.libs.plugins.ktlint.get().pluginId)

    configure<KtlintExtension> {
        version = "1.3.1"
        verbose = true
        outputToConsole = true
        outputColorName = "RED"
        coloredOutput = true
        enableExperimentalRules = true
        reporters {
            reporter(ReporterType.CHECKSTYLE)
        }

        // a few funky bits around. Could not get any @Ignore to work
        additionalEditorconfig = mapOf(
            "ktlint_standard_class-naming" to "disabled",
            "ktlint_standard_filename" to "disabled",
            "ktlint_standard_function-naming" to "disabled",
        )
    }

    tasks.matching { task ->
        task.name.contains("ktlint", ignoreCase = true)
    }.configureEach {
        if (this is BaseKtLintCheckTask) {
            exclude { element ->
                element.file.path.contains("generated") ||
                        element.file.path.contains("buildkonfig")
            }
        }
    }
}

tasks.register<Exec>("archiveIos") {
    group = "build"
    description = "Clean & archive the iOS app to .xcarchive"

    dependsOn(
        ":maplibreInterop:downloadMapLibre",
        ":maplibreInterop:extractMapLibre",
        ":maplibreInterop:cinteropMapLibreIosArm64",
        ":composeApp:linkReleaseFrameworkIosArm64"
    )

    // Create output folder
    doFirst {
        file("$projectDir/composeApp/build/outputs/archive-final/release").apply {
            mkdirs()
            resolve("iosApp.xcarchive").deleteRecursively()
        }
    }

    commandLine(
        "xcodebuild",
        "-project", "iosApp/iosApp.xcodeproj",
        "-scheme",    "iosApp",
        "-configuration", "Release",
        "clean", "archive",
        "-archivePath", "$projectDir/composeApp/build/outputs/archive-final/release/iosApp.xcarchive",
        "MARKETING_VERSION=${System.getenv("VERSION_NAME") ?: "local_build"}",
        "CURRENT_PROJECT_VERSION=${System.getenv("VERSION_CODE") ?: "1"}"
    )
}

tasks.register<Exec>("exportIos") {
    group = "build"
    description = "Export the .xcarchive to an .ipa"

    dependsOn("archiveIos")

    doFirst {
        file("$projectDir/composeApp/build/outputs/ipa-final").mkdirs()
    }

    commandLine(
        "xcodebuild",
        "-exportArchive",
        "-archivePath", "$projectDir/composeApp/build/outputs/archive-final/release/iosApp.xcarchive",
        "-exportOptionsPlist", "ExportOptions.plist",
        "-exportPath", "$projectDir/composeApp/build/outputs/ipa-final"
    )
}

tasks.register("assembleIosRelease") {
    group = "build"
    description = "Archive then export iOS release .ipa"
    dependsOn("exportIos")
}
