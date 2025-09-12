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
    alias(libs.plugins.sqldelight) apply false
    alias(libs.plugins.kover)
    alias(libs.plugins.sonar)
}

sonar {
    properties {
        property("sonar.projectKey", "nackko_findmybikes_b73c424a-9108-4f91-a605-51d001e15abb")
        property("sonar.projectName", "findmybikes")
        property("sonar.qualitygate.wait", true)

        property("sonar.coverage.exclusions",

                "**/wasmJsMain/**" + "," +
                "**/city/ludos/findmybikes/core/location/data/datasource/LocalSearchLocationDataSource.android.kt" + "," +
                "**/city/ludos/findmybikes/core/location/data/datasource/LocalSearchLocationDataSource.ios.kt" + "," +

                "**/city/ludos/findmybikes/core/mobility/domain/usecase/OpenNavigationAppUseCase.android.kt" + "," +
                "**/city/ludos/findmybikes/core/mobility/domain/usecase/OpenNavigationAppUseCase.ios.kt" + "," +
                "**/city/ludos/findmybikes/core/mobility/domain/usecase/OpenNavigationAppUseCase.desktop.kt" + "," +

                "**/city/ludos/findmybikes/framework/device/location/CompassGeolocator.desktop.kt" + "," +
                "**/city/ludos/findmybikes/core/data/database/DatabaseBuilder.kt" + "," +
                "**/city/ludos/findmybikes/framework/network/config/KtorHttpClientConfiguration.kt" + "," +

                "**/di/**" + "," +
                "**/city/ludos/findmybikes/core/map/AndroidMapLibreController.kt" + "," +
                "**/city/ludos/findmybikes/core/map/IosMapLibreController.kt" + "," +

                "**/city/ludos/findmybikes/core/map/ui/MapView.android.kt" + "," +
                "**/city/ludos/findmybikes/core/location/domain/usecase/ThrottledSearchUseCase.kt" + "," +
                "**/city/ludos/findmybikes/core/location/domain/usecase/ThrottledSearchUseCase.kt" + "," +
                "**/FindmybikesDatabase.kt" + "," +
                "**/city/ludos/findmybikes/core/data/database/Note.kt" + "," +
                "**/city/ludos/findmybikes/core/data/database/NoteQueries.kt" + "," +
                "**/city/ludos/findmybikes/FindMyBikesApp.kt" + "," +
                "**/city/ludos/findmybikes/navigation/NavGraph.kt" + "," +
                "**/city/ludos/findmybikes/core/map/ui/MapView.android.kt" + "," +
                "**/city/ludos/findmybikes/core/map/ui/MapView.ios.kt" + "," +

                "**/city/ludos/findmybikes/feature/find/ui/FindUi.android.kt" + "," +
                "**/city/ludos/findmybikes/feature/find/ui/FindUi.desktop.kt" + "," +
                "**/city/ludos/findmybikes/feature/find/ui/FindUi.ios.kt" + "," +
                "**/city/ludos/findmybikes/feature/find/ui/FindUi.wasm.kt" + "," +

                "**/city/ludos/findmybikes/core/data/database/DatabaseBuilder.android.kt" + "," +
                "**/city/ludos/findmybikes/core/data/database/DatabaseBuilder.desktop.kt" + "," +
                "**/city/ludos/findmybikes/core/data/database/DatabaseBuilder.ios.kt" + "," +
                "**/city/ludos/findmybikes/core/data/database/DatabaseBuilder.wasm.kt" + "," +
                "**/city/ludos/findmybikes/Platform.android.kt" + "," +
                "**/city/ludos/findmybikes/Platform.jvm.kt" + "," +

                "**/city/ludos/findmybikes/core/design/theme/Theme.kt" + "," +
                "**/navigation/**" + "," +
                "**/city/ludos/findmybikes/feature/find/view/FindNavigation.kt" + "," +
                "**/city/ludos/findmybikes/MainActivity.kt" + "," +
                "**/city/ludos/findmybikes/MainViewController.kt" + "," +
                "**/city/ludos/findmybikes/App.kt" + "," +
                "**/city/ludos/findmybikes/main.kt")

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

// Post-archive: embed MapLibre.framework into .app and sign it
tasks.register("embedMapLibreInArchive") {
    group = "build"
    description = "Copy MapLibre.framework into the archived .app and sign it"
    dependsOn("archiveIos")

    doLast {
        val archiveDir = file("$projectDir/composeApp/build/outputs/archive-final/release/iosApp.xcarchive")
        require(archiveDir.exists()) { "Archive not found at: $archiveDir" }

        val appBundle = archiveDir
            .resolve("Products/Applications")
            .listFiles { f -> f.isDirectory && f.extension == "app" }
            ?.firstOrNull() ?: error("No .app found in archive")

        val frameworksDir = appBundle.resolve("Frameworks").apply { mkdirs() }

        val srcFramework = file("$projectDir/maplibreInterop/build/cinterop/MapLibre.xcframework/ios-arm64/MapLibre.framework")
        require(srcFramework.exists()) {
            "Device slice not found at $srcFramework. Run :maplibreInterop:extractMapLibre and :composeApp:linkReleaseFrameworkIosArm64 first."
        }

        copy {
            from(srcFramework.parentFile) { include("${srcFramework.name}/**") }
            into(frameworksDir)
        }
        println("Embedded MapLibre.framework into ${frameworksDir.relativeTo(project.rootDir)}")

        val identity = providers.environmentVariable("CODE_SIGN_IDENTITY")
            .orElse(providers.gradleProperty("codesignIdentity"))
            .orNull

        if (!identity.isNullOrBlank()) {
            exec {
                commandLine("bash","-lc",
                    "xattr -dr com.apple.quarantine '${appBundle.absolutePath}/Frameworks/MapLibre.framework' || true"
                )
            }
            exec {
                commandLine("bash","-lc",
                    "codesign --force --sign '${identity}' --timestamp=none '${appBundle.absolutePath}/Frameworks/MapLibre.framework'"
                )
            }
            exec {
                commandLine("bash","-lc",
                    "codesign --force --deep --sign '${identity}' --timestamp=none '${appBundle.absolutePath}'"
                )
            }
            exec {
                commandLine("bash","-lc",
                    "codesign --verify --deep --strict '${appBundle.absolutePath}' || true"
                )
            }
            println("Signed MapLibre.framework and re-signed ${appBundle.name} with identity: $identity")
        } else {
            println("No CODE_SIGN_IDENTITY or -PcodesignIdentity provided. Skipping codesign.")
        }
    }
}

// Make export include the embed/sign step so assembleIosRelease works end-to-end
tasks.named("exportIos").configure {
    dependsOn("embedMapLibreInArchive")
}
