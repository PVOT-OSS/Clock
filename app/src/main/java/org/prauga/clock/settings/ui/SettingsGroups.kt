/*
 * SPDX-FileCopyrightText: 2026 Saalim Quadri <danascape@gmail.com>
 * SPDX-License-Identifier: Apache-2.0
 */

package org.prauga.clock.settings.ui

import android.content.Context
import android.content.Intent
import android.provider.Settings
import androidx.annotation.ArrayRes
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import com.prauga.pvot.designsystem.components.button.PvotIconButtonDefaults
import com.prauga.pvot.designsystem.components.list.PvotListGroup
import com.prauga.pvot.designsystem.components.list.PvotListGroupScope
import com.prauga.pvot.designsystem.components.list.PvotPreferenceRow
import com.prauga.pvot.designsystem.components.list.PvotSwitchRow
import com.prauga.pvot.designsystem.components.slider.PvotSlider
import com.prauga.pvot.designsystem.theme.PvotSpacing
import java.util.TimeZone
import org.prauga.clock.R
import org.prauga.clock.ScreensaverActivity
import org.prauga.clock.Utils
import org.prauga.clock.alarms.AlarmGestures
import org.prauga.clock.alarms.Sunrise
import org.prauga.clock.events.Events
import org.prauga.clock.ringtone.RingtonePickerActivity
import org.prauga.clock.settings.ScreensaverSettingsActivity
import org.prauga.clock.settings.SettingsActivity.Companion.KEY_ALARM_CRESCENDO
import org.prauga.clock.settings.SettingsActivity.Companion.KEY_ALARM_SNOOZE
import org.prauga.clock.settings.SettingsActivity.Companion.KEY_AUTO_HOME_CLOCK
import org.prauga.clock.settings.SettingsActivity.Companion.KEY_AUTO_SILENCE
import org.prauga.clock.settings.SettingsActivity.Companion.KEY_CLOCK_DISPLAY_SECONDS
import org.prauga.clock.settings.SettingsActivity.Companion.KEY_CLOCK_STYLE
import org.prauga.clock.settings.SettingsActivity.Companion.KEY_FLIP_ACTION
import org.prauga.clock.settings.SettingsActivity.Companion.KEY_HOME_TZ
import org.prauga.clock.settings.SettingsActivity.Companion.KEY_SHAKE_ACTION
import org.prauga.clock.settings.SettingsActivity.Companion.KEY_TIMER_CRESCENDO
import org.prauga.clock.settings.SettingsActivity.Companion.KEY_TIMER_VIBRATE
import org.prauga.clock.settings.SettingsActivity.Companion.KEY_VOLUME_BUTTONS
import org.prauga.clock.settings.SettingsActivity.Companion.KEY_WEEK_START
import org.prauga.clock.settings.data.AlarmVolume

private class ListSpec(
    val key: String,
    @StringRes val title: Int,
    @ArrayRes val entries: Int,
    @ArrayRes val values: Int,
    val default: String,
)

private val AUTO_SILENCE =
    ListSpec(
        KEY_AUTO_SILENCE,
        R.string.auto_silence_title,
        R.array.auto_silence_entries,
        R.array.auto_silence_values,
        "10",
    )
private val SNOOZE =
    ListSpec(
        KEY_ALARM_SNOOZE,
        R.string.snooze_duration_title,
        R.array.snooze_duration_entries,
        R.array.snooze_duration_values,
        "10",
    )
private val ALARM_CRESCENDO =
    ListSpec(
        KEY_ALARM_CRESCENDO,
        R.string.crescendo_duration_title,
        R.array.crescendo_entries,
        R.array.crescendo_values,
        "0",
    )
private val SUNRISE =
    ListSpec(
        Sunrise.KEY_MINUTES,
        R.string.sunrise_title,
        R.array.sunrise_entries,
        R.array.sunrise_values,
        "0",
    )
private val VOLUME_BUTTONS =
    ListSpec(
        KEY_VOLUME_BUTTONS,
        R.string.volume_button_setting_title,
        R.array.volume_button_setting_entries,
        R.array.volume_button_setting_values,
        "0",
    )
private val DISMISS_GESTURE =
    ListSpec(
        AlarmGestures.KEY_DISMISS_GESTURE,
        R.string.dismiss_gesture_title,
        R.array.dismiss_gesture_entries,
        R.array.dismiss_gesture_values,
        "swipe",
    )
private val FLIP =
    ListSpec(
        KEY_FLIP_ACTION,
        R.string.flip_action_title,
        R.array.action_setting_entries,
        R.array.volume_button_setting_values,
        "0",
    )
private val SHAKE =
    ListSpec(
        KEY_SHAKE_ACTION,
        R.string.shake_action_title,
        R.array.action_setting_entries,
        R.array.volume_button_setting_values,
        "0",
    )
private val TIMER_CRESCENDO =
    ListSpec(
        KEY_TIMER_CRESCENDO,
        R.string.crescendo_duration_title,
        R.array.crescendo_entries,
        R.array.crescendo_values,
        "0",
    )

@Composable
private fun list(spec: ListSpec, default: String = spec.default) =
    list(spec.key, spec.title, spec.entries, spec.values, default)

internal fun SettingsContent.value(setting: ListSetting) = string(setting.key, setting.default)

private fun SettingsContent.entry(setting: ListSetting): String {
    val index = setting.values.indexOf(value(setting))
    return if (index >= 0) setting.entries[index] else ""
}

private fun PvotListGroupScope.choiceRow(
    setting: ListSetting,
    content: SettingsContent,
    choose: (ListSetting) -> Unit,
    enabled: Boolean = true,
    summary: String? = null,
) = item {
    PvotPreferenceRow(
        title = stringResource(setting.title),
        value = summary ?: content.entry(setting),
        enabled = enabled,
        onClick = { choose(setting) },
    )
}

@Composable
internal fun ClockGroup(
    content: SettingsContent,
    choose: (ListSetting) -> Unit,
    onEvent: (SettingsEvent) -> Unit,
) {
    val context = LocalContext.current
    val autoHome = content.boolean(KEY_AUTO_HOME_CLOCK, true)
    val homeZone =
        ListSetting(
            KEY_HOME_TZ,
            R.string.home_time_zone,
            content.zoneNames,
            content.zoneIds,
            TimeZone.getDefault().id,
        )
    val clockStyle =
        list(
            KEY_CLOCK_STYLE,
            R.string.clock_style,
            R.array.clock_style_entries,
            R.array.clock_style_values,
            stringResource(R.string.default_clock_style),
        )
    PvotListGroup(title = stringResource(R.string.clock_settings)) {
        choiceRow(clockStyle, content, choose)
        item {
            PvotSwitchRow(
                title = stringResource(R.string.display_clock_seconds_pref),
                checked = content.boolean(KEY_CLOCK_DISPLAY_SECONDS, false),
                onCheckedChange = {
                    onEvent(SettingsEvent.SetBoolean(KEY_CLOCK_DISPLAY_SECONDS, it))
                },
            )
        }
        item {
            PvotSwitchRow(
                title = stringResource(R.string.automatic_home_clock),
                summary = stringResource(R.string.automatic_home_clock_summary),
                checked = autoHome,
                onCheckedChange = { onEvent(SettingsEvent.SetBoolean(KEY_AUTO_HOME_CLOCK, it)) },
            )
        }
        // A zone the list doesn't name (an alias such as Asia/Calcutta) shows by name.
        choiceRow(
            homeZone,
            content,
            choose,
            enabled = autoHome,
            summary =
                content.entry(homeZone).ifEmpty {
                    TimeZone.getTimeZone(content.value(homeZone)).displayName
                },
        )
        item {
            PvotPreferenceRow(
                title = stringResource(R.string.open_date_settings),
                onClick = { context.startActivity(Intent(Settings.ACTION_DATE_SETTINGS)) },
            )
        }
    }
}

@Composable
internal fun ScreensaverGroup() {
    val context = LocalContext.current
    PvotListGroup(title = stringResource(R.string.screensaver_settings_title)) {
        item {
            PvotPreferenceRow(
                title = stringResource(R.string.screensaver_preview),
                summary = stringResource(R.string.screensaver_preview_summary),
                onClick = {
                    context.startActivity(
                        Intent(context, ScreensaverActivity::class.java)
                            .putExtra(Events.EXTRA_EVENT_LABEL, R.string.label_deskclock)
                    )
                },
            )
        }
        item {
            PvotPreferenceRow(
                title = stringResource(R.string.screensaver_change_settings),
                summary = stringResource(R.string.screensaver_change_settings_summary),
                onClick = {
                    context.startActivity(Intent(context, ScreensaverSettingsActivity::class.java))
                },
            )
        }
        item {
            PvotPreferenceRow(
                title = stringResource(R.string.screensaver_daydream_settings),
                summary = stringResource(R.string.screensaver_daydream_settings_summary),
                onClick = { context.startActivity(Intent(Settings.ACTION_DREAM_SETTINGS)) },
            )
        }
    }
}

@Composable
internal fun AlarmGroup(
    content: SettingsContent,
    choose: (ListSetting) -> Unit,
    onTurnOffAll: () -> Unit,
    onEvent: (SettingsEvent) -> Unit,
) {
    val context = LocalContext.current
    val autoSilence = list(AUTO_SILENCE)
    val flip = list(FLIP)
    val shake = list(SHAKE)
    val snooze = list(SNOOZE)
    val alarmCrescendo = list(ALARM_CRESCENDO)
    val sunrise = list(SUNRISE)
    val volumeButtons = list(VOLUME_BUTTONS)
    val dismissGesture = list(DISMISS_GESTURE)
    val weekStart =
        list(
            KEY_WEEK_START,
            R.string.week_start_title,
            R.array.week_start_entries,
            R.array.week_start_values,
            content.firstDayOfWeek,
        )
    PvotListGroup(title = stringResource(R.string.alarm_settings)) {
        choiceRow(
            autoSilence,
            content,
            choose,
            summary = autoSilenceText(context, content.value(autoSilence)),
        )
        choiceRow(snooze, content, choose)
        item { AlarmVolumeRow(content.alarmVolume, onEvent) }
        choiceRow(alarmCrescendo, content, choose)
        choiceRow(sunrise, content, choose)
        choiceRow(volumeButtons, content, choose)
        choiceRow(dismissGesture, content, choose)
        if (content.hasMotionSensor) {
            choiceRow(flip, content, choose)
            choiceRow(shake, content, choose)
        }
        choiceRow(weekStart, content, choose)
        item {
            PvotPreferenceRow(
                title = stringResource(R.string.turn_off_all_alarms),
                onClick = onTurnOffAll,
            )
        }
    }
}

@Composable
internal fun TimerGroup(
    content: SettingsContent,
    choose: (ListSetting) -> Unit,
    onEvent: (SettingsEvent) -> Unit,
) {
    val context = LocalContext.current
    val timerCrescendo = list(TIMER_CRESCENDO)
    PvotListGroup(title = stringResource(R.string.timer_settings)) {
        item {
            PvotPreferenceRow(
                title = stringResource(R.string.timer_sound),
                value = content.timerRingtoneTitle,
                onClick = {
                    context.startActivity(
                        RingtonePickerActivity.createTimerRingtonePickerIntent(context)
                    )
                },
            )
        }
        choiceRow(timerCrescendo, content, choose)
        if (content.hasVibrator) {
            item {
                PvotSwitchRow(
                    title = stringResource(R.string.timer_vibrate_title),
                    checked = content.boolean(KEY_TIMER_VIBRATE, false),
                    onCheckedChange = { onEvent(SettingsEvent.SetBoolean(KEY_TIMER_VIBRATE, it)) },
                )
            }
        }
    }
}

private fun autoSilenceText(context: Context, value: String): String {
    val minutes = value.toIntOrNull() ?: return ""
    return if (minutes == -1) context.getString(R.string.auto_silence_never)
    else Utils.getNumberFormattedQuantityString(context, R.plurals.auto_silence_summary, minutes)
}

@Composable
private fun AlarmVolumeRow(volume: AlarmVolume, onEvent: (SettingsEvent) -> Unit) {
    var dragged by remember(volume.current) { mutableFloatStateOf(volume.current.toFloat()) }
    Column(Modifier.padding(horizontal = PvotSpacing.L, vertical = PvotSpacing.M)) {
        Text(
            stringResource(R.string.alarm_volume_title),
            style = MaterialTheme.typography.bodyLarge,
        )
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                painterResource(R.drawable.ic_t_bell),
                contentDescription = null,
                modifier =
                    Modifier.padding(end = PvotSpacing.M).size(PvotIconButtonDefaults.IconSize),
            )
            // Do Not Disturb with total silence keeps alarms quiet, so the volume can't be set
            // then.
            PvotSlider(
                value = dragged,
                onValueChange = {
                    dragged = it
                    onEvent(SettingsEvent.SetAlarmVolume(it.toInt()))
                },
                valueRange = volume.min.toFloat()..volume.max.toFloat(),
                steps = (volume.max - volume.min - 1).coerceAtLeast(0),
                enabled = volume.adjustable,
                onValueChangeFinished = { onEvent(SettingsEvent.PreviewAlarmVolume) },
            )
        }
    }
}
