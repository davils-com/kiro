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

package com.davils.kiro.ui.ai.picker

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.PointerInputScope
import androidx.compose.ui.input.pointer.PointerType
import androidx.compose.ui.layout.LayoutCoordinates

private const val STEP: Float = 1f

internal class PointerMotion {
    private var place: Offset? = null

    var area: LayoutCoordinates? = null

    var isMoving: Boolean = false
        private set

    fun follow(position: Offset) {
        val at = area?.takeIf(LayoutCoordinates::isAttached)?.localToWindow(position) ?: position
        val before = place ?: at
        isMoving = (at - before).getDistance() >= STEP
        if (isMoving || place == null) place = at
    }

    fun rest() {
        place = null
        isMoving = false
    }
}

internal suspend fun PointerInputScope.watchMotion(motion: PointerMotion) {
    awaitPointerEventScope {
        while (true) {
            val change = awaitPointerEvent(PointerEventPass.Initial).changes.first()
            if (change.type != PointerType.Touch) motion.follow(change.position)
        }
    }
}

internal suspend fun PointerInputScope.awaitMotion(motion: PointerMotion, onMove: () -> Unit) {
    awaitPointerEventScope {
        while (true) {
            awaitPointerEvent()
            if (motion.isMoving) onMove()
        }
    }
}
