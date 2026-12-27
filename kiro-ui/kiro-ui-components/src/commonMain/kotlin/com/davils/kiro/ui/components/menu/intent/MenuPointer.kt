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

package com.davils.kiro.ui.components.menu.intent

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect

internal class MenuPointer {
    var subBounds: Rect? = null

    private var point: Offset? = null
    private var anchor: Offset? = null

    var isResting: Boolean = false
        private set

    val isHeadingForSub: Boolean
        get() {
            val apex = anchor
            val target = subBounds
            val current = point
            if (apex == null || target == null || current == null) return false
            return isInSafeArea(apex = apex, target = target, point = current)
        }

    fun moveTo(point: Offset, isOverSub: Boolean) {
        isResting = isResting && (this.point == null || this.point == point)
        this.point = point
        if (isOverSub) anchor = point
    }

    fun rest() {
        isResting = point != null
    }

    fun awaitFirst() {
        isResting = true
    }

    fun turnAway() {
        anchor = null
    }

    fun reset() {
        subBounds = null
        point = null
        anchor = null
        isResting = false
    }
}
