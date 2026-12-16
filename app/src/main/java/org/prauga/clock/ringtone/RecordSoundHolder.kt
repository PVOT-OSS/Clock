/*
 * SPDX-FileCopyrightText: 2026 Saalim Quadri <danascape@gmail.com>
 * SPDX-License-Identifier: Apache-2.0
 */

package org.prauga.clock.ringtone

import android.net.Uri
import androidx.recyclerview.widget.RecyclerView
import org.prauga.clock.ItemAdapter

class RecordSoundHolder : ItemAdapter.ItemHolder<Uri>(null, RecyclerView.NO_ID) {
    override fun getItemViewType(): Int = RecordSoundViewHolder.VIEW_TYPE_RECORD
}
