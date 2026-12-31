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

package com.davils.kiro.ui.window.titlebar

import androidx.compose.ui.layout.Placeable

internal class SlotEdges(
    private val left: Int,
    private val right: Int,
    private val height: Int,
    private val isRtl: Boolean,
) {
    fun Placeable.PlacementScope.placeAtStart(placeable: Placeable?, before: Int) {
        val shown = placeable ?: return
        val mirrored = right - before - shown.width
        shown.place(x = mirrored.takeIf { isRtl } ?: (left + before), y = (height - shown.height) / 2)
    }

    fun Placeable.PlacementScope.placeAtEnd(placeable: Placeable?) {
        val shown = placeable ?: return
        shown.place(x = left.takeIf { isRtl } ?: (right - shown.width), y = (height - shown.height) / 2)
    }

    override fun toString(): String = "SlotEdges(left=$left, right=$right, rtl=$isRtl)"
}
