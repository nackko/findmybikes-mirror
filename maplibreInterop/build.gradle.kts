/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 21, 2025 by nackko.
 */

@file:OptIn(org.jetbrains.kotlin.gradle.ExperimentalKotlinGradlePluginApi::class)

import de.undercouch.gradle.tasks.download.Download
import org.jetbrains.kotlin.gradle.plugin.mpp.KotlinNativeTarget

plugins {
    alias(libs.plugins.kotlin.multiplatform)
    alias(libs.plugins.download)
}

val mapLibreVersion = "6.17.1"
val downloadUrl =
    "https://github.com/maplibre/maplibre-native/releases/download/ios-v$mapLibreVersion/MapLibre.dynamic.xcframework.zip"

val downloadMapLibre =
    tasks.register<Download>("downloadMapLibre") {
        src(downloadUrl)
        dest(layout.buildDirectory.file("MapLibre.xcframework.zip"))
        overwrite(false)
    }

val extractMapLibre =
    tasks.register<Sync>("extractMapLibre") {
        dependsOn(downloadMapLibre)
        from(zipTree(downloadMapLibre.get().dest))
        into(layout.buildDirectory.dir("cinterop/"))
    }

kotlin {

    listOf(iosX64(), iosArm64(), iosSimulatorArm64()).forEach { target: KotlinNativeTarget ->
        target.binaries.framework {
            baseName = "maplibreInterop"
            isStatic = true
        }

        target.compilations.getByName("main") {
            cinterops {
                creating {
                    definitionFile.set(file("src/nativeInterop/cinterop/MapLibre.def"))

                    val frameworkPath =
                        when (target.name) {
                            "iosArm64" -> "build/cinterop/MapLibre.xcframework/ios-arm64"
                            "iosX64" -> "build/cinterop/MapLibre.xcframework/ios-arm64_x86_64-simulator"
                            "iosSimulatorArm64" -> "build/cinterop/MapLibre.xcframework/ios-arm64_x86_64-simulator"
                            else -> throw IllegalArgumentException("Unsupported target: ${target.name}")
                        }

                    compilerOpts("-F$frameworkPath")
                    includeDirs("$frameworkPath/MapLibre.framework/Headers")
                }
            }
        }

        target.binaries.all {
            val frameworkPath =
                when (target.name) {
                    "iosArm64" -> "build/cinterop/MapLibre.xcframework/ios-arm64"
                    "iosX64" -> "build/cinterop/MapLibre.xcframework/ios-arm64_x86_64-simulator"
                    "iosSimulatorArm64" -> "build/cinterop/MapLibre.xcframework/ios-arm64_x86_64-simulator"
                    else -> throw IllegalArgumentException("Unsupported target: ${target.name}")
                }

            linkerOpts("-F$frameworkPath", "-framework", "MapLibre")
        }
    }

    sourceSets {
        iosMain.dependencies {
            implementation(libs.maplibre.compose)
        }
    }
}

tasks.withType(org.jetbrains.kotlin.gradle.tasks.CInteropProcess::class).configureEach {
    if (name.startsWith("cinteropMapLibre")) dependsOn(extractMapLibre)
}
