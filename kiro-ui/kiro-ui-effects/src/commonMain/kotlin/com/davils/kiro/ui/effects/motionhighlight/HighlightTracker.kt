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

package com.davils.kiro.ui.effects.motionhighlight

import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.SnapshotStateMap
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect

@Stable
internal class HighlightTracker {
    private val bounds: SnapshotStateMap<Int, Rect> = mutableStateMapOf()
    private val holders: MutableMap<Int, Int> = mutableMapOf()

    var hovered: Int? by mutableStateOf(null)
        private set

    var focused: Int? by mutableStateOf(null)
        private set

    var selected: Int? by mutableStateOf(null)

    var origin: Offset by mutableStateOf(Offset.Zero)

    val current: Int?
        get() = hovered ?: focused ?: selected

    val isFocusCurrent: Boolean
        get() = focused != null && current == focused

    val target: Rect?
        get() {
            val index = current ?: return null
            val rect = bounds[index] ?: return null
            return rect.translate(-origin)
        }

    fun place(index: Int, rect: Rect) {
        if (bounds[index] != rect) bounds[index] = rect
    }

    fun enter(index: Int) {
        holders[index] = (holders[index] ?: 0) + 1
    }

    fun leave(index: Int) {
        val left = (holders[index] ?: 1) - 1
        holders[index] = left
        if (left > 0) return
        holders.remove(index)
        bounds.remove(index)
        hover(index = index, isOver = false)
        focus(index = index, hasFocus = false)
    }

    fun hover(index: Int, isOver: Boolean) {
        hovered = index.takeIf { isOver } ?: hovered.takeUnless { last -> last == index }
    }

    fun focus(index: Int, hasFocus: Boolean) {
        focused = index.takeIf { hasFocus } ?: focused.takeUnless { last -> last == index }
    }
}
