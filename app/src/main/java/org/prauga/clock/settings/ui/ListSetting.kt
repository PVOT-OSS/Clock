/*
 * SPDX-FileCopyrightText: 2026 Saalim Quadri <danascape@gmail.com>
 * SPDX-License-Identifier: Apache-2.0
 */

package org.prauga.clock.settings.ui

import androidx.annotation.StringRes

internal class ListSetting(
    val key: String,
    @StringRes val title: Int,
    val entries: List<String>,
    val values: List<String>,
    val default: String,
)
