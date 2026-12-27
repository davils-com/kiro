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

import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEvent
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.type
import androidx.compose.ui.unit.Density
import com.davils.kiro.ui.components.primitive.interaction.isChord

private val zoomingIn: Set<Key> = setOf(Key.Plus, Key.Equals, Key.NumPadAdd)
private val zoomingOut: Set<Key> = setOf(Key.Minus, Key.NumPadSubtract)

internal fun Density.handleKey(event: KeyEvent, view: MapView, onZoom: (Double) -> Unit): Boolean {
    if (event.type != KeyEventType.KeyDown || event.isChord) return false
    val step = view.style.keyStep.toPx()
    val tileSize = view.style.tileSize.toPx()
    val zoom = view.style.zoomStep.toDouble()
    val pan = panOf(key = event.key, step = step)
    if (pan != null) view.state.panBy(x = pan.first, y = pan.second, tileSize = tileSize)
    if (event.key in zoomingIn) onZoom(zoom)
    if (event.key in zoomingOut) onZoom(-zoom)
    return pan != null || event.key in zoomingIn || event.key in zoomingOut
}

private val directions: Map<Key, Pair<Float, Float>> = mapOf(
    Key.DirectionLeft to (1f to 0f),
    Key.DirectionRight to (-1f to 0f),
    Key.DirectionUp to (0f to 1f),
    Key.DirectionDown to (0f to -1f),
)

private fun panOf(key: Key, step: Float): Pair<Float, Float>? = directions[key]?.let { (x, y) -> x * step to y * step }
