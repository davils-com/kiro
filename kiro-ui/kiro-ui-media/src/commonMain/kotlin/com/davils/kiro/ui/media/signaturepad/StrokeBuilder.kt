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

package com.davils.kiro.ui.media.signaturepad

import androidx.compose.runtime.mutableStateListOf
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size

internal class StrokeBuilder(private val spacing: Float) {
    private val points = mutableStateListOf<Offset>()

    val current: List<Offset>
        get() = points

    fun start(point: Offset, size: Size) {
        points.clear()
        points += clamped(point = point, size = size)
    }

    fun add(point: Offset, size: Size) {
        val inside = clamped(point = point, size = size)
        val last = points.lastOrNull()
        val isFar = last == null || (inside - last).getDistance() >= spacing
        if (isFar) points += inside
    }

    fun finish(size: Size): SignatureStroke? {
        val isDrawn = points.isNotEmpty() && size.width > 0f && size.height > 0f
        val fractions = points.map { point -> Offset(x = point.x / size.width, y = point.y / size.height) }
        val stroke = SignatureStroke(points = fractions)
        points.clear()
        return stroke.takeIf { isDrawn }
    }

    fun cancel() {
        points.clear()
    }

    private fun clamped(point: Offset, size: Size): Offset = Offset(
        x = point.x.coerceIn(minimumValue = 0f, maximumValue = size.width),
        y = point.y.coerceIn(minimumValue = 0f, maximumValue = size.height),
    )
}
