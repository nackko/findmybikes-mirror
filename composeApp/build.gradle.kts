/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 06, 2025 by nackko.
 */

import com.codingfeline.buildkonfig.compiler.FieldSpec.Type.BOOLEAN
import com.codingfeline.buildkonfig.compiler.FieldSpec.Type.LONG
import com.codingfeline.buildkonfig.compiler.FieldSpec.Type.STRING
import org.jetbrains.compose.desktop.application.dsl.TargetFormat
import org.jetbrains.kotlin.gradle.ExperimentalKotlinGradlePluginApi
import org.jetbrains.kotlin.gradle.ExperimentalWasmDsl
import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import org.jetbrains.kotlin.gradle.targets.js.webpack.KotlinWebpackConfig

plugins {
    alias(libs.plugins.kotlin.multiplatform)
    alias(libs.plugins.android.application)
    alias(libs.plugins.buildKonfig)
    alias(libs.plugins.compose.multiplatform)
    alias(libs.plugins.compose.compiler)
    alias(libs.plugins.compose.hotReload)
    alias(libs.plugins.kover)
    alias(libs.plugins.serialization)
}

kover {
    currentProject {

        instrumentation {
            // so that the commonMain compose tests don't run against the android platform
            // task desktopTest handles them
            disabledForTestTasks.add("testDebugUnitTest")
            disabledForTestTasks.add("testReleaseUnitTest")
        }
    }

    reports {
        filters {
            excludes {
                annotatedBy(
                    "city.ludos.findmybikes.core.annotation.KoverExclude",
                    "org.jetbrains.compose.resources.ExperimentalResourceApi",
                    "org.jetbrains.compose.resources.InternalResourceApi",
                    "org.jetbrains.compose.ui.tooling.preview.Preview",
                    "androidx.compose.ui.tooling.preview.Preview",
                )
                classes(
                    "*ComposableSingletons*",
                    "*CommonMainDrawable*",
                    "*CommonMainFont*",
                    "city.ludos.findmybikes.BuildKonfig",
                    "*Res*",
                )
            }
        }
    }
}

kotlin {
    androidTarget {
        @OptIn(ExperimentalKotlinGradlePluginApi::class)
        compilerOptions {
            jvmTarget.set(JvmTarget.JVM_11)
        }
    }

    listOf(
        iosX64(),
        iosArm64(),
        iosSimulatorArm64(),
    ).forEach { iosTarget ->
        iosTarget.binaries.framework {
            baseName = "ComposeApp"
            isStatic = true
        }
    }

    jvm("desktop")

    @OptIn(ExperimentalWasmDsl::class)
    wasmJs {
        outputModuleName.set("composeApp")
        browser {
            val rootDirPath = project.rootDir.path
            val projectDirPath = project.projectDir.path
            commonWebpackConfig {
                outputFileName = "composeApp.js"
                devServer =
                    (devServer ?: KotlinWebpackConfig.DevServer()).apply {
                        static =
                            (static ?: mutableListOf()).apply {
                                // Serve sources to debug inside browser
                                add(rootDirPath)
                                add(projectDirPath)
                            }
                    }
            }
        }
        binaries.executable()
    }

    sourceSets {
        val desktopMain by getting

        androidMain.dependencies {
            implementation(compose.preview)
            implementation(libs.androidx.activity.compose)
            implementation(libs.ktor.client.android)
        }
        commonMain.dependencies {
            implementation(compose.runtime)
            implementation(compose.foundation)
            implementation(compose.material3)
            implementation(compose.ui)
            implementation(compose.components.resources)
            implementation(compose.components.uiToolingPreview)
            implementation(libs.androidx.lifecycle.viewmodel)
            implementation(libs.androidx.lifecycle.runtimeCompose)
            implementation(libs.kermit)
            implementation(libs.koin.compose)
            implementation(libs.koin.core)
            implementation(libs.ktor.client.content.negotiation)
            implementation(libs.ktor.client.core)
            implementation(libs.ktor.client.logging)
            implementation(libs.ktor.client.resources)
            implementation(libs.ktor.serialization.json)
            implementation(projects.shared)
        }
        commonTest.dependencies {
            implementation(libs.kotlin.test)
            implementation(libs.koin.test)
            implementation(libs.kotlinx.coroutines.test)
            implementation(libs.ktor.client.mock)
        }
        desktopMain.dependencies {
            implementation(compose.desktop.currentOs)
            implementation(libs.kotlinx.coroutines.swing)
            implementation(libs.ktor.client.desktop)
        }
        wasmJsMain.dependencies {
            implementation(libs.ktor.client.wasmjs)
        }
        appleMain.dependencies {
            implementation(libs.ktor.client.apple)
        }
    }
}

fun getEnvVar(key: String): String? = System.getenv(key) ?: System.getProperty(key)

loadEnvironment()

buildkonfig {

    println("💡 BuildKonfig setup...")
    val citybikEsBaseUrl = getEnvVar("CITYBIK_ES_BASE_URL")
    val connectTimeoutMillis = getEnvVar("CONNECT_TIMEOUT_MILLIS")
    val requestTimeoutMillis = getEnvVar("REQUEST_TIMEOUT_MILLIS")
    val socketTimeoutMillis = getEnvVar("SOCKET_TIMEOUT_MILLIS")

    println("ℹ️ Citybik.es Base Url")
    println("   ↳ found CITYBIK_ES_BASE_URL: $citybikEsBaseUrl")
    println("ℹ️ Network Timeout Configuration")
    println("   ↳ found CONNECT_TIMEOUT_MILLIS: $connectTimeoutMillis")
    println("   ↳ found REQUEST_TIMEOUT_MILLIS: $requestTimeoutMillis")
    println("   ↳ found SOCKET_TIMEOUT_MILLIS: $socketTimeoutMillis")

    packageName = "city.ludos.findmybikes"

    defaultConfigs {
        buildConfigField(type = BOOLEAN, name = "DEBUG", value = "false")
        buildConfigField(type = STRING, name = "CITYBIK_ES_BASE_URL", value = citybikEsBaseUrl.orEmpty())
        buildConfigField(type = LONG, name = "CONNECT_TIMEOUT_MILLIS", value = connectTimeoutMillis)
        buildConfigField(type = LONG, name = "REQUEST_TIMEOUT_MILLIS", value = requestTimeoutMillis)
        buildConfigField(type = LONG, name = "SOCKET_TIMEOUT_MILLIS", value = socketTimeoutMillis)
    }

    defaultConfigs(flavor = "debug") {
        buildConfigField(type = BOOLEAN, name = "DEBUG", value = "true")
    }

    defaultConfigs(flavor = "release") {
        buildConfigField(type = BOOLEAN, name = "DEBUG", value = "false")
    }

    println("✅ BuildKonfig configured successfully 🎉")
}

fun loadEnvironment() {
    val isCI = System.getenv("CI") == "true"

    println("🤖 I am a CI bot: $isCI")

    val whitelist =
        setOf(
            "CITYBIK_ES_BASE_URL",
            "CONNECT_TIMEOUT_MILLIS",
            "REQUEST_TIMEOUT_MILLIS",
            "SOCKET_TIMEOUT_MILLIS",
        )

    if (!isCI) {
        val envFile = rootProject.file(".env")
        println("🔔🔍 Looking for .env file at: ${envFile.absolutePath}")
        if (envFile.exists()) {
            println("💡 Found. Loading only whitelisted values…")
            envFile.readLines().forEach { line ->
                if (!line.contains(other = "=")) return@forEach
                val (key, value) = line.split("=", limit = 2).map(transform = String::trim)
                if (key in whitelist) {
                    println("   ↳ setting system property for $key")
                    System.setProperty(key, value)
                }
            }
            println("✅ Whitelist complete")
        }
    }
}

android {
    namespace = "city.ludos.findmybikes"
    compileSdk =
        libs.versions.android.compileSdk
            .get()
            .toInt()

    defaultConfig {
        applicationId = "city.ludos.findmybikes"
        minSdk =
            libs.versions.android.minSdk
                .get()
                .toInt()
        targetSdk =
            libs.versions.android.targetSdk
                .get()
                .toInt()
        versionCode = 1
        versionName = "1.0"
    }
    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
    }
    buildTypes {
        getByName("release") {
            isMinifyEnabled = true
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
}

dependencies {
    debugImplementation(compose.uiTooling)
}

compose.desktop {
    application {
        mainClass = "city.ludos.findmybikes.MainKt"

        nativeDistributions {
            targetFormats(TargetFormat.Dmg, TargetFormat.Msi, TargetFormat.Deb)
            packageName = "city.ludos.findmybikes"
            packageVersion = "1.0.0"
        }
    }
}
