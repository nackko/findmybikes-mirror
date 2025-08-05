/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 06, 2025 by nackko.
 */

import com.codingfeline.buildkonfig.compiler.FieldSpec.Type.BOOLEAN
import com.codingfeline.buildkonfig.compiler.FieldSpec.Type.LONG
import com.codingfeline.buildkonfig.compiler.FieldSpec.Type.STRING
import com.github.triplet.gradle.androidpublisher.ReleaseStatus.COMPLETED
import org.jetbrains.compose.ExperimentalComposeLibrary
import org.jetbrains.compose.desktop.application.dsl.TargetFormat
import org.jetbrains.kotlin.gradle.ExperimentalKotlinGradlePluginApi
import org.jetbrains.kotlin.gradle.ExperimentalWasmDsl
import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import org.jetbrains.kotlin.gradle.targets.js.webpack.KotlinWebpackConfig
import javax.crypto.Cipher
import javax.crypto.spec.IvParameterSpec
import javax.crypto.spec.SecretKeySpec

plugins {
    alias(libs.plugins.kotlin.multiplatform)
    alias(libs.plugins.android.application)
    alias(libs.plugins.buildKonfig)
    alias(libs.plugins.compose.multiplatform)
    alias(libs.plugins.compose.compiler)
    alias(libs.plugins.compose.hotReload)
    alias(libs.plugins.kover)
    alias(libs.plugins.playPublisher)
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

            freeCompilerArgs +=
                listOf(
                    "-Xbinary=bundleId=city.ludos.findmybikes",
                )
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
            implementation(libs.compass.geolocation.mobile)
            implementation(libs.maplibre.compose)
            implementation(libs.maplibre.android.annotation.plugin)
        }
        iosMain.dependencies {
            implementation(projects.maplibreInterop)
        }
        commonMain.dependencies {
            implementation(compose.runtime)
            implementation(compose.foundation)
            implementation(compose.material3)
            implementation(compose.ui)
            implementation(compose.components.resources)
            implementation(compose.components.uiToolingPreview)
            implementation(libs.androidx.lifecycle.viewmodel)
            implementation(libs.androidx.lifecycle.runtime.compose)
            implementation(libs.calf.permissions)
            implementation(libs.compass.geolocation)
            implementation(libs.kermit)
            implementation(libs.koin.compose)
            implementation(libs.koin.core)
            implementation(libs.ktor.client.content.negotiation)
            implementation(libs.ktor.client.core)
            implementation(libs.ktor.client.logging)
            implementation(libs.ktor.client.resources)
            implementation(libs.ktor.serialization.json)
            implementation(libs.navigation.compose)
            implementation(libs.viewmodel.compose)
            implementation(projects.shared)
        }
        commonTest.dependencies {
            @OptIn(ExperimentalComposeLibrary::class)
            implementation(compose.uiTest)
            implementation(libs.kotlin.test)
            implementation(libs.koin.test)
            implementation(libs.kotlinx.coroutines.test)
            implementation(libs.ktor.client.mock)
            implementation(libs.turbine)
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

fun isBundleRelease(): Boolean =
    gradle.startParameter.taskNames.any { taskName ->
        taskName.contains(ignoreCase = true, other = "bundleRelease")
    }

fun isPublishRelease(): Boolean =
    gradle.startParameter.taskNames.any { taskName ->
        taskName.contains(ignoreCase = true, other = "publishReleaseApps")
    }

fun isDebug(): Boolean =
    gradle.startParameter.taskNames.any { taskName ->
        taskName.contains(ignoreCase = true, other = "Debug")
    }

println("ℹ️ Build type")

if (isDebug()) {
    println("   ↳ 🐛 Debug")
}

if (isBundleRelease()) {
    println("   ↳ 📦 Bundle release")
}

if (isPublishRelease()) {
    println("   ↳ 🌐 Publish release")
}

fun getConnectTimeoutMillisEnvKey() = if (isDebug())"CONNECT_TIMEOUT_MILLIS_DEBUG" else "CONNECT_TIMEOUT_MILLIS"

fun getRequestTimeoutMillisEnvKey() = if (isDebug())"REQUEST_TIMEOUT_MILLIS_DEBUG" else "REQUEST_TIMEOUT_MILLIS"

fun getSocketTimeoutMillisEnvKey() = if (isDebug())"SOCKET_TIMEOUT_MILLIS_DEBUG" else "SOCKET_TIMEOUT_MILLIS"

loadEnvironment()

buildkonfig {

    println("💡 BuildKonfig setup...")
    val versionName = getEnvVar("VERSION_NAME") ?: "local_build"
    val citybikEsBaseUrl = getEnvVar(key = "CITYBIK_ES_BASE_URL")
    val nominatimBaseUrl = getEnvVar(key = "NOMINATIM_BASE_URL")
    val connectTimeoutMillis = getEnvVar(key = getConnectTimeoutMillisEnvKey())
    val requestTimeoutMillis = getEnvVar(key = getRequestTimeoutMillisEnvKey())
    val socketTimeoutMillis = getEnvVar(key = getSocketTimeoutMillisEnvKey())
    val mapTilerApiKey = getEnvVar(key = "MAPTILER_API_KEY")

    packageName = "city.ludos.findmybikes"

    defaultConfigs {
        buildConfigField(type = BOOLEAN, name = "DEBUG", value = isDebug().toString())
        println("ℹ️ Version name")
        buildConfigField(type = STRING, name = "VERSION_NAME", value = versionName)
        println("   ↳ set VERSION_NAME as $versionName")
        println("ℹ️ Citybik.es Base Url")
        buildConfigField(type = STRING, name = "CITYBIK_ES_BASE_URL", value = citybikEsBaseUrl.orEmpty())
        println("   ↳ set CITYBIK_ES_BASE_URL as $citybikEsBaseUrl")
        println("ℹ️ openstreetmap nominatim Base Url")
        buildConfigField(type = STRING, name = "NOMINATIM_BASE_URL", value = nominatimBaseUrl.orEmpty())
        println("   ↳ set NOMINATIM_BASE_URL as $nominatimBaseUrl")
        println("ℹ️ Network Timeout Configuration")
        buildConfigField(type = LONG, name = "CONNECT_TIMEOUT_MILLIS", value = connectTimeoutMillis)
        println("   ↳ set CONNECT_TIMEOUT_MILLIS as $connectTimeoutMillis")
        buildConfigField(type = LONG, name = "REQUEST_TIMEOUT_MILLIS", value = requestTimeoutMillis)
        println("   ↳ set REQUEST_TIMEOUT_MILLIS as $requestTimeoutMillis")
        buildConfigField(type = LONG, name = "SOCKET_TIMEOUT_MILLIS", value = socketTimeoutMillis)
        println("   ↳ set SOCKET_TIMEOUT_MILLIS as $socketTimeoutMillis")
        buildConfigField(type = STRING, name = "MAPTILER_API_KEY", value = mapTilerApiKey.orEmpty())
        println("   ↳ set MAPTILER_API_KEY as ***")
    }

    println("✅ BuildKonfig configured successfully 🎉")
}

fun loadEnvironment() {
    val isCI = System.getenv("CI") == "true"

    println("🤖 I am a CIborg: $isCI")

    val whitelist =
        setOf(
            "CITYBIK_ES_BASE_URL",
            "NOMINATIM_BASE_URL",
            "MAPTILER_API_KEY",
            getConnectTimeoutMillisEnvKey(),
            getRequestTimeoutMillisEnvKey(),
            getSocketTimeoutMillisEnvKey(),
            "ANDROID_KEYSTORE_DECRYPTION_SECRET_KEY",
            "ANDROID_KEYSTORE_DECRYPTION_INITIAL_VECTOR",
            "ANDROID_UPLOAD_KEY_ALIAS",
            "ANDROID_KEYSTORE_AND_KEY_PASSWORD",
            "PLAY_STORE_SERVICE_ACCOUNT_DECRYPTION_SECRET_KEY",
            "PLAY_STORE_SERVICE_ACCOUNT_DECRYPTION_INITIAL_VECTOR",
            "APP_STORE_DISTRIBUTION_CERTIFICATE_DECRYPTION_SECRET_KEY",
            "APP_STORE_DISTRIBUTION_CERTIFICATE_DECRYPTION_INITIAL_VECTOR",
            "APP_STORE_PROVISIONING_PROFILE_DECRYPTION_SECRET_KEY",
            "APP_STORE_PROVISIONING_PROFILE_DECRYPTION_INITIAL_VECTOR",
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

val keystoreDecryptKey = getEnvVar("ANDROID_KEYSTORE_DECRYPTION_SECRET_KEY")
val keystoreDecryptIv = getEnvVar("ANDROID_KEYSTORE_DECRYPTION_INITIAL_VECTOR")
val androidKeyAlias = getEnvVar("ANDROID_UPLOAD_KEY_ALIAS")
val androidKeyPassword = getEnvVar("ANDROID_KEYSTORE_AND_KEY_PASSWORD")
val androidKeystorePassword = getEnvVar("ANDROID_KEYSTORE_AND_KEY_PASSWORD")
val serviceAccountDecryptKey = getEnvVar("PLAY_STORE_SERVICE_ACCOUNT_DECRYPTION_SECRET_KEY")
val serviceAccountDecryptIv = getEnvVar("PLAY_STORE_SERVICE_ACCOUNT_DECRYPTION_INITIAL_VECTOR")
val distributionCertificateDecryptKey = getEnvVar("APP_STORE_DISTRIBUTION_CERTIFICATE_DECRYPTION_SECRET_KEY")
val distributionCertificateDecryptIv = getEnvVar("APP_STORE_DISTRIBUTION_CERTIFICATE_DECRYPTION_INITIAL_VECTOR")
val provisioningProfileDecryptKey = getEnvVar("APP_STORE_PROVISIONING_PROFILE_DECRYPTION_SECRET_KEY")
val provisioningProfileDecryptIv = getEnvVar("APP_STORE_PROVISIONING_PROFILE_DECRYPTION_INITIAL_VECTOR")

println("💡 Encryption setup...")
println("ℹ️ Key Alias")
println("   ↳ found: ${androidKeyAlias != null}")
println("ℹ️ Keystore Decrypt Key")
println("   ↳ found ${keystoreDecryptKey != null}")
println("ℹ️ Keystore Decrypt Initial Vector")
println("   ↳ found ${keystoreDecryptIv != null}")
println("ℹ️ Service Account Decrypt Key")
println("   ↳ found: ${serviceAccountDecryptKey != null}")
println("ℹ️ Service Account Decrypt Initial Vector")
println("   ↳ found: ${serviceAccountDecryptIv != null}")

fun decryptFile(
    encryptedFilePath: String,
    decryptedFilePath: String,
    decryptKey: String?,
    decryptInitialVector: String?,
): File? {
    val encryptedFile = file(encryptedFilePath)
    val decryptedFile = file(decryptedFilePath)

    println("🔍 Looking for encrypted file at: ${encryptedFile.absolutePath}")
    println("   ↳ found: ${encryptedFile.exists()}")

    if (encryptedFile.exists() && (!decryptedFile.exists() || encryptedFile.lastModified() > decryptedFile.lastModified())) {
        if (decryptKey != null && decryptInitialVector != null) {
            try {
                println("🧠 Decrypting file...")

                // Convert hex strings to byte arrays
                val keyBytes = decryptKey.chunked(size = 2).map { it.toInt(radix = 16).toByte() }.toByteArray()
                val ivBytes = decryptInitialVector.chunked(size = 2).map { it.toInt(radix = 16).toByte() }.toByteArray()

                // Initialize cipher
                val cipher = Cipher.getInstance("AES/CBC/PKCS5Padding")
                val secretKey = SecretKeySpec(keyBytes, "AES")
                val ivSpec = IvParameterSpec(ivBytes)
                cipher.init(Cipher.DECRYPT_MODE, secretKey, ivSpec)

                // Decrypt
                val encryptedData = encryptedFile.readBytes()
                val decryptedData = cipher.doFinal(encryptedData)

                // Write decrypted data
                decryptedFile.writeBytes(array = decryptedData)
                return decryptedFile
            } catch (e: Exception) {
                println("❌ File decryption failure: ${e.message}")
                e.printStackTrace()
            }
        } else {
            println("⁉️ Encryption key or IV not found")
        }
    } else if (decryptedFile.exists()) {
        // Already decrypted, nothing to do
        println("⁉️⁉️⁉️ Decrypted file exists. That should not happen")
    }

    return if (decryptedFile.exists()) decryptedFile else null
}

fun performRequiredDecryption() {
    val isBundle = isBundleRelease()
    val isPublish = isPublishRelease()

    if (isBundle) {
        println("ℹ️ Release bundle job - keystore required")
    }

    if (isPublish) {
        println("ℹ️ Publish job - service account key required")
    }

    if (isBundle || isPublish) {
        println("🔔 Starting decryption...")
    }

    if (isPublish) {
        println("🔐 Decrypting service account key...")
        val serviceAccountFile =
            decryptFile(
                encryptedFilePath = "play-store-service-account-key.json.enc",
                decryptedFilePath = "play-store-service-account-key.json",
                decryptKey = serviceAccountDecryptKey,
                decryptInitialVector = serviceAccountDecryptIv,
            )

        if (serviceAccountFile != null) {
            println("   ↳✅ success! 🎉")
        } else {
            println("   ↳❌ Failure")
        }
    }

    // Decrypt keystore only for release builds
    if (isBundle) {
        println("🔐 Decrypting release keystore...")
        val keystoreFile =
            decryptFile(
                encryptedFilePath = "release.keystore.enc",
                decryptedFilePath = "release.keystore",
                decryptKey = keystoreDecryptKey,
                decryptInitialVector = keystoreDecryptIv,
            )

        if (keystoreFile != null) {
            println("   ↳✅ success! 🎉")
        } else {
            println("   ↳❌ Failure")
        }
    }
}

performRequiredDecryption()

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
        versionName = getEnvVar("VERSION_NAME") ?: "local_build"
        versionCode = getEnvVar("VERSION_CODE")?.toIntOrNull() ?: 1
    }
    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
    }
    signingConfigs {
        getByName("debug") {
            storeFile = file("debug.keystore")
            storePassword = "android"
            keyAlias = "androiddebugkey"
            keyPassword = "android"
        }
        create("release") {
            println("🔔 Creating release signing config...")
            if (isBundleRelease()) {
                val keystoreFile = file("release.keystore")
                println("🔍 Looking for decrypted keystore at: ${keystoreFile.absolutePath}")
                println("   ↳ found: ${keystoreFile.exists()}")

                if (keystoreFile.exists()) {
                    println("⚙️ Setting up release signing with decrypted keystore")
                    keyAlias = androidKeyAlias
                    keyPassword = androidKeyPassword
                    storeFile = keystoreFile
                    storePassword = androidKeystorePassword
                    println("✅ Release signing config created 🎉")
                } else {
                    println("⚠️ No decrypted keystore found, release signing not configured")
                }
            } else {
                println("ℹ️ Not a release build - will be unsigned")
            }
        }
    }
    buildTypes {
        debug {
            signingConfig = signingConfigs.getByName("debug")
        }
        release {
            isMinifyEnabled = true
            println("🔔 Configuring release build type...")
            val keystoreFile = file("release.keystore")
            signingConfig = signingConfigs.getByName("release")
            if (isBundleRelease() && keystoreFile.exists()) {
                println("⚙️ Setting release signing config...")
                signingConfig = signingConfigs.getByName("release")

                println("✅ Signed release build type configured 🎉")
            } else {
                println("ℹ️ Unsigned release build type configured")
            }
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
}

play {
    serviceAccountCredentials.set(file("play-store-service-account-key.json"))
    releaseName.set(getEnvVar("VERSION_NAME") ?: "0.0.0")
    artifactDir.set(file("build/outputs/bundle-final/release"))
    defaultToAppBundles.set(true)
    releaseStatus.set(COMPLETED)
}

tasks.register<Copy>("copyFinalBundle") {
    description = "Copies the output aab to rename it"
    group = "distribution"

    val versionName = android.defaultConfig.versionName
    val versionCode = android.defaultConfig.versionCode

    doFirst {
        println("🔔 Finalizing aab path and name...")
    }

    from(layout.buildDirectory.dir("outputs/bundle/release"))
    include("*.aab")

    into(layout.buildDirectory.dir("outputs/bundle-final/release"))

    rename { _ ->
        val newName = "#findmybikes-v$versionName-$versionCode.aab"

        println("📦 Final name is $newName")
        newName
    }

    doLast {
        println("✅ 🎉🎉🎉 Success! 🎉🎉🎉")
        println("   ↳ℹ️ final aab placed in outputs/bundle-final/release")
    }
}

tasks.register("decryptIosSigningAssets") {
    group = "build"
    description = "Decrypts iOS configuration files for packaging"

    doLast {
        println("🔐 Decrypting distribution certificate...")
        val distributionCertificateFile =
            decryptFile(
                encryptedFilePath = "app-store-distribution-certificate.p12.enc",
                decryptedFilePath = "app-store-distribution-certificate.p12",
                decryptKey = distributionCertificateDecryptKey,
                decryptInitialVector = distributionCertificateDecryptIv,
            )

        if (distributionCertificateFile != null) {
            println("   ↳✅ success! 🎉")
        } else {
            println("   ↳❌ Failure")
        }

        println("🔐 Decrypting provisioning profile...")
        val provisioningProfileFile =
            decryptFile(
                encryptedFilePath = "app-store-provisioning-profile.mobileprovision.enc",
                decryptedFilePath = "app-store-provisioning-profile.mobileprovision",
                decryptKey = provisioningProfileDecryptKey,
                decryptInitialVector = provisioningProfileDecryptIv,
            )

        if (provisioningProfileFile != null) {
            println("   ↳✅ success! 🎉")
        } else {
            println("   ↳❌ Failure")
        }
    }
}

afterEvaluate {
    tasks.named("bundleRelease").configure {
        finalizedBy("copyFinalBundle")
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
