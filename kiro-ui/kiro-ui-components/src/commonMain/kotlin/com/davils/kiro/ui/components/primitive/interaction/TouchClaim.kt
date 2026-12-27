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

package com.davils.kiro.ui.components.primitive.interaction

import androidx.compose.ui.geometry.Offset
import com.davils.kiro.ui.components.Orientation
import kotlin.math.abs

internal class TouchClaim(private val orientation: Orientation, val isUnclaimedTaken: Boolean) {
    fun isAlong(moved: Offset, slop: Float): Boolean {
        val along = abs(alongOf(moved))
        return along > slop && along >= abs(acrossOf(moved))
    }

    private fun alongOf(moved: Offset): Float = when (orientation) {
        Orientation.Horizontal -> moved.x
        Orientation.Vertical -> moved.y
    }

    private fun acrossOf(moved: Offset): Float = when (orientation) {
        Orientation.Horizontal -> moved.y
        Orientation.Vertical -> moved.x
    }

    companion object {
        val Plane: TouchClaim = TouchClaim(orientation = Orientation.Horizontal, isUnclaimedTaken = true)
    }
}
