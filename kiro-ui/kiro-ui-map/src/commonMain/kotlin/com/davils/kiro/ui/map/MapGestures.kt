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

package com.davils.kiro.ui.map

import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.PointerInputScope
import kotlin.math.log2

internal suspend fun PointerInputScope.dragAndPinch(view: MapView) {
    detectTransformGestures { centroid, pan, zoom, _ ->
        val tileSize = view.style.tileSize.toPx()
        view.state.zoomAround(
            levels = log2(zoom.toDouble()),
            fromMiddleX = centroid.x - size.width / 2f,
            fromMiddleY = centroid.y - size.height / 2f,
            tileSize = tileSize,
        )
        view.state.panBy(x = pan.x, y = pan.y, tileSize = tileSize)
    }
}

internal suspend fun PointerInputScope.wheel(view: MapView) {
    awaitPointerEventScope {
        while (true) {
            val event = awaitPointerEvent()
            val change = event.changes.firstOrNull()?.takeIf { event.type == PointerEventType.Scroll } ?: continue
            view.state.zoomAround(
                levels = -change.scrollDelta.y.toDouble() * view.style.wheelStep,
                fromMiddleX = change.position.x - size.width / 2f,
                fromMiddleY = change.position.y - size.height / 2f,
                tileSize = view.style.tileSize.toPx(),
            )
            change.consume()
        }
    }
}
