/*
 * SPDX-FileCopyrightText: 2026 Saalim Quadri <danascape@gmail.com>
 * SPDX-License-Identifier: Apache-2.0
 */

import dev.detekt.gradle.extensions.DetektExtension

plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.kotlin.compose) apply false
    alias(libs.plugins.kotlin.jvm) apply false
    alias(libs.plugins.dependency.guard) apply false
    alias(libs.plugins.detekt) apply false
    alias(libs.plugins.spotless)
}

val composeRules = libs.compose.rules.detekt

subprojects {
    pluginManager.apply("dev.detekt")
    extensions.configure<DetektExtension> {
        config.setFrom(rootProject.file("config/detekt/detekt.yml"))
        buildUponDefaultConfig = true
        baseline = file("detekt-baseline.xml")
        parallel = true
    }
    dependencies { add("detektPlugins", composeRules) }
}

val generated = listOf("**/build/**", "**/dependencies/**", ".*/**", "PvotLib/**", "app/release/**")

spotless {
    val ktfmtVersion = libs.versions.ktfmt.get()
    kotlin {
        target("**/*.kt")
        targetExclude(generated)
        ktfmt(ktfmtVersion).kotlinlangStyle()
    }
    kotlinGradle {
        target("**/*.gradle.kts")
        targetExclude(generated)
        ktfmt(ktfmtVersion).kotlinlangStyle()
    }
    format("misc") {
        target(
            "**/*.java",
            "**/*.md",
            "**/*.pro",
            "**/*.properties",
            "**/*.toml",
            "**/*.txt",
            "**/*.xml",
            "**/*.yml",
            ".github/**/*.yml",
            ".editorconfig",
            ".gitignore",
        )
        targetExclude(
            generated - ".*/**" +
                ".gradle/**" +
                ".idea/**" +
                ".claude/**" +
                "local.properties" +
                "app/lint-baseline.xml"
        )
        trimTrailingWhitespace()
        endWithNewline()
    }
}

ext {
    val versionMajor = 1
    val versionMinor = 1
    val versionPatch = 2

    set("versionMajor", versionMajor)
    set("versionMinor", versionMinor)
    set("versionPatch", versionPatch)
    set("computedVersionCode", versionMajor * 10000 + versionMinor * 100 + versionPatch)
    set("computedVersionName", "$versionMajor.$versionMinor.$versionPatch")
}
