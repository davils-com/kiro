/*
 * Copyright 2026 Davils
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.davils.kiro.application.addon.navigation.outlet.internal

import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.snapshots.SnapshotStateList
import com.davils.kiro.application.addon.navigation.stack.Entry

internal class OverlayRetention {
    private val departed: SnapshotStateList<Entry> = mutableStateListOf()
    private var last: List<Entry> = emptyList()

    fun follow(overlays: List<Entry>) {
        val left = last.filterNot { entry -> entry in overlays || entry in departed }
        departed += left
        last = overlays
    }

    fun shownWith(overlays: List<Entry>): List<Entry> = departed.filterNot { entry -> entry in overlays } + overlays

    fun release(entry: Entry) {
        departed -= entry
    }

    override fun toString(): String = "OverlayRetention(departed=${departed.size})"
}
