/*
 * SPDX-FileCopyrightText: 2026 Saalim Quadri <danascape@gmail.com>
 * SPDX-License-Identifier: Apache-2.0
 */

package org.prauga.clock.alarms

import android.animation.ArgbEvaluator
import android.animation.ValueAnimator
import android.os.Bundle
import android.view.View
import android.view.WindowManager
import android.view.animation.LinearInterpolator
import androidx.activity.ComponentActivity
import androidx.core.app.NotificationManagerCompat

class SunriseActivity : ComponentActivity() {

    private var animator: ValueAnimator? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setShowWhenLocked(true)
        setTurnScreenOn(true)
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        val view = View(this).apply { setOnClickListener { finish() } }
        setContentView(view)
        NotificationManagerCompat.from(this).cancel(Sunrise.NOTIFICATION_ID)

        val alarmTime = intent.getLongExtra(Sunrise.EXTRA_ALARM_TIME, 0L)
        val remaining = alarmTime - System.currentTimeMillis()
        if (remaining <= 0) {
            finish()
            return
        }
        val colors = ArgbEvaluator()
        animator =
            ValueAnimator.ofFloat(0f, 1f).apply {
                duration = remaining
                interpolator = LinearInterpolator()
                addUpdateListener {
                    val f = it.animatedValue as Float
                    view.setBackgroundColor(
                        if (f < 0.5f) colors.evaluate(f * 2, DAWN, SUNRISE) as Int
                        else colors.evaluate((f - 0.5f) * 2, SUNRISE, DAY) as Int
                    )
                    window.attributes =
                        window.attributes.apply { screenBrightness = 0.01f + 0.99f * f }
                }
                start()
            }
        view.postDelayed({ finish() }, remaining + 1_000)
    }

    override fun onDestroy() {
        animator?.cancel()
        super.onDestroy()
    }

    private companion object {
        const val DAWN = 0xFF1A0500.toInt()
        const val SUNRISE = 0xFFC1440E.toInt()
        const val DAY = 0xFFFFE6B3.toInt()
    }
}
