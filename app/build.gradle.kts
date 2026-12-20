/*
 * SPDX-FileCopyrightText: 2026 Saalim Quadri <danascape@gmail.com>
 * SPDX-License-Identifier: Apache-2.0
 */

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.dependency.guard)
}

dependencyGuard { configuration("releaseRuntimeClasspath") { tree = true } }

// The baselines record PvotLib from Maven; a source build in PvotLib/ resolves differently.
val pvotLibFromSource = rootProject.file("PvotLib/settings.gradle.kts").exists()

tasks
    .matching { it.name.startsWith("dependencyGuard") || it.name.startsWith("dependencyTreeDiff") }
    .configureEach { enabled = !pvotLibFromSource }

val versionMajor = rootProject.extra["versionMajor"] as Int
val versionMinor = rootProject.extra["versionMinor"] as Int
val versionPatch = rootProject.extra["versionPatch"] as Int
val computedVersionCode = rootProject.extra["computedVersionCode"] as Int
val computedVersionName = rootProject.extra["computedVersionName"] as String

base { archivesName = "PvotClock-v$computedVersionName" }

android {
    namespace = "org.prauga.clock"
    compileSdk { version = release(37) { minorApiLevel = 1 } }

    defaultConfig {
        applicationId = "org.prauga.clock"
        minSdk = 31
        targetSdk = 36
        versionCode = computedVersionCode
        versionName = computedVersionName

        buildConfigField("int", "VERSION_MAJOR", "$versionMajor")
        buildConfigField("int", "VERSION_MINOR", "$versionMinor")
        buildConfigField("int", "VERSION_PATCH", "$versionPatch")

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        debug { applicationIdSuffix = ".dev" }
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles("proguard-rules.pro")
        }
    }

    androidResources { generateLocaleConfig = true }

    buildFeatures {
        buildConfig = true
        compose = true
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }

    testOptions {
        unitTests {
            isIncludeAndroidResources = true
            all { it.jvmArgs("--add-opens=java.base/jdk.internal.access=ALL-UNNAMED") }
        }
    }

    lint {
        lintConfig = file("lint.xml")
        baseline = file("lint-baseline.xml")
    }
}

dependencies {
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui.tooling.preview)
    debugImplementation(libs.androidx.compose.ui.tooling)
    implementation(libs.material)
    implementation(libs.androidx.appcompat)
    implementation(libs.androidx.core)
    implementation(libs.androidx.recyclerview)
    implementation(libs.androidx.constraintlayout)
    implementation(libs.androidx.lifecycle.viewmodel.ktx)
    implementation(libs.androidx.loader)
    implementation(libs.pvot.design.system)
    implementation(libs.pvot.design.system.views)
    implementation(libs.pvot.core.ui)
    implementation(libs.androidx.activity.compose)
    // recyclerview asks for a beta of viewpager2, which material brings in.
    constraints { implementation(libs.androidx.viewpager2) }
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.lifecycle.runtime.compose)

    testImplementation(libs.androidx.test.core)
    testImplementation(libs.junit)
    testImplementation(libs.kotlinx.coroutines.test)
    testImplementation(libs.robolectric)

    androidTestImplementation(libs.androidx.test.core)
    androidTestImplementation(libs.androidx.test.rules)
    androidTestImplementation(libs.androidx.test.runner)
    androidTestImplementation(libs.junit)
}

tasks.withType<JavaCompile>().configureEach { options.compilerArgs.add("-Xlint:unchecked") }
