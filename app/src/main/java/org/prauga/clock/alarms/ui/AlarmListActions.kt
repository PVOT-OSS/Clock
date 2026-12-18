/*
 * SPDX-FileCopyrightText: 2026 Saalim Quadri <danascape@gmail.com>
 * SPDX-License-Identifier: Apache-2.0
 */

package org.prauga.clock.alarms.ui

internal class AlarmListActions(
    val selected: Long?,
    val onOpen: (Long) -> Unit,
    val onEvent: (AlarmEvent) -> Unit,
    val onGroupLongPress: (Long) -> Unit,
)
