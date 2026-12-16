/*
 * SPDX-FileCopyrightText: 2026 Saalim Quadri <danascape@gmail.com>
 * SPDX-License-Identifier: Apache-2.0
 */

plugins { alias(libs.plugins.kotlin.jvm) }

dependencies {
    testImplementation(libs.junit)
    testImplementation(libs.konsist)
}

// Konsist reads the sources itself, so Gradle only knows to run the rules again if told of them.
tasks.test {
    inputs
        .files(
            rootProject.fileTree(rootProject.rootDir) {
                include("app/src/**/*.kt", "app/src/**/*.java", "quality/**/*.kt")
                exclude("**/build/**")
            }
        )
        .withPathSensitivity(PathSensitivity.RELATIVE)
}
