/*
 * SPDX-FileCopyrightText: 2026 Saalim Quadri <danascape@gmail.com>
 * SPDX-License-Identifier: Apache-2.0
 */

package org.prauga.clock.quality

import com.lemonappdev.konsist.api.Konsist
import com.lemonappdev.konsist.api.verify.assertFalse
import com.lemonappdev.konsist.api.verify.assertTrue
import org.junit.Test

class HouseRulesTest {
    private val scope =
        Konsist.scopeFromProject().slice { file ->
            SKIPPED.none { file.projectPath.removePrefix("/").startsWith(it) }
        }

    @Test
    fun codeNeverSpellsOutAFullyQualifiedName() {
        scope.files.assertFalse { file ->
            file.text
                .lineSequence()
                .filterNot { it.startsWith("package ") || it.startsWith("import ") }
                .map(::code)
                .any(QUALIFIED::containsMatchIn)
        }
    }

    @Test
    fun logsGoThroughLogUtils() {
        scope.files.assertFalse { file -> file.hasImport { it.name == "android.util.Log" } }
    }

    @Test
    fun viewModelsAreNamedSoAndLiveInUi() {
        viewModels().assertTrue { it.name.endsWith(VIEW_MODEL) && it.resideInPackage("..ui") }
    }

    @Test
    fun viewModelsHoldNoContextOrView() {
        viewModels().assertFalse { viewModel ->
            val constructor =
                viewModel.primaryConstructor?.parameters.orEmpty().map { it.type.name }
            val properties = viewModel.properties().mapNotNull { it.type?.name }
            (constructor + properties).any { it.removeSuffix("?") in ANDROID_OWNERS }
        }
    }

    @Test
    fun dataNeverDependsOnUi() {
        scope.files
            .filter { it.packagee?.name.orEmpty().endsWith(".data") }
            .assertFalse { file -> file.hasImport { UI_IMPORT.containsMatchIn(it.name) } }
    }

    @Test
    fun featuresNeverUseEachOthersUi() {
        scope.files.assertFalse { file ->
            val feature = FEATURE.find(file.packagee?.name.orEmpty())?.groupValues?.get(1)
            feature != null &&
                file.hasImport { import ->
                    UI_IMPORT.find(import.name)?.groupValues?.get(1)?.let { it != feature } == true
                }
        }
    }

    private fun viewModels() =
        scope.classes().filter { cls -> cls.parents().any { it.name == VIEW_MODEL } }

    private companion object {
        const val VIEW_MODEL = "ViewModel"
        val SKIPPED = listOf("PvotLib/", ".claude/")
        val ANDROID_OWNERS = setOf("Context", "Activity", "Application", "Fragment", "View")
        val FEATURE = Regex("""^org\.prauga\.clock\.([a-z]+)""")
        val UI_IMPORT = Regex("""^org\.prauga\.clock\.([a-z]+)\.ui\.""")
        val QUALIFIED =
            Regex(
                """\b(?:org|com|android|androidx|java|javax|kotlinx)""" +
                    """(?:\.[a-z][a-z0-9_]*)+\.[A-Z]"""
            )

        fun code(line: String): String {
            val withoutStrings = line.replace(Regex(""""(?:[^"\\]|\\.)*""""), "\"\"")
            val start = withoutStrings.trimStart()
            return if (start.startsWith("*") || start.startsWith("/*")) ""
            else withoutStrings.substringBefore("//")
        }
    }
}
