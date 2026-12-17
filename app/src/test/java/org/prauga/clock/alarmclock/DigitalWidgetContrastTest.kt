/*
 * SPDX-FileCopyrightText: 2026 Saalim Quadri <danascape@gmail.com>
 * SPDX-License-Identifier: Apache-2.0
 */

package org.prauga.clock.alarmclock

import android.content.Context
import android.graphics.Color
import android.view.ContextThemeWrapper
import androidx.core.graphics.ColorUtils
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.prauga.clock.R
import org.prauga.clock.ThemeUtils
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class DigitalWidgetContrastTest {

    private val context = ApplicationProvider.getApplicationContext<Context>()

    @Test
    fun solidWidgetIsReadableOnItsBackground() {
        assertReadable(R.style.Theme_DeskClock_DigitalWidgetLightBg)
        assertReadable(R.style.Theme_DeskClock_DigitalWidgetDarkBg)
    }

    @Test
    fun transparentWidgetIsReadableOnTheWallpaperItIsFor() {
        assertReadable(R.style.Theme_DeskClock_DigitalWidgetTransparentLightBg, Color.WHITE)
        assertReadable(R.style.Theme_DeskClock_DigitalWidgetTransparentDarkBg, Color.BLACK)
    }

    private fun assertReadable(theme: Int, wallpaper: Int? = null) {
        val themed = ContextThemeWrapper(context, theme)
        val background =
            wallpaper ?: ThemeUtils.resolveColor(themed, R.attr.appWidgetBackgroundTint)
        val label = ThemeUtils.resolveColor(themed, R.attr.appWidgetLabelTint)
        val texts = TEXT_APPEARANCES.map { textColor(themed, it) }
        (texts + label).forEachIndexed { index, color ->
            val contrast = ColorUtils.calculateContrast(color, background)
            assertTrue(
                "${context.resources.getResourceEntryName(theme)} colour $index: $contrast",
                contrast >= MIN_CONTRAST,
            )
        }
    }

    private fun textColor(themed: Context, appearance: Int): Int {
        val outer = themed.obtainStyledAttributes(intArrayOf(appearance))
        val style = outer.getResourceId(0, 0)
        outer.recycle()
        val inner = themed.obtainStyledAttributes(style, intArrayOf(android.R.attr.textColor))
        return inner.getColor(0, Color.TRANSPARENT).also { inner.recycle() }
    }

    private companion object {
        const val MIN_CONTRAST = 4.5
        val TEXT_APPEARANCES =
            listOf(
                R.attr.appWidgetTextAppearancePrimary,
                R.attr.appWidgetTextAppearancePrimaryLabel,
                R.attr.appWidgetTextAppearanceSecondary,
                R.attr.appWidgetTextAppearanceSecondaryLabel,
            )
    }
}
