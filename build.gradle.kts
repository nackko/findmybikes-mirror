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
    alias(libs.plugins.androidApplication) apply false
    alias(libs.plugins.androidLibrary) apply false
    alias(libs.plugins.composeHotReload) apply false
    alias(libs.plugins.composeMultiplatform) apply false
    alias(libs.plugins.composeCompiler) apply false
    alias(libs.plugins.kotlinJvm) apply false
    alias(libs.plugins.kotlinMultiplatform) apply false
    alias(libs.plugins.ktlint) apply false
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