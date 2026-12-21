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

package com.davils.kiro.ui.effects.animatedbeam

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path

internal fun controlOf(start: Offset, end: Offset, curvature: Float): Offset {
    val middle = (start + end) / 2f
    val along = end - start
    val normal = Offset(x = -along.y, y = along.x)
    return middle + normal * curvature
}

internal fun Path.traceBeam(start: Offset, end: Offset, curvature: Float) {
    reset()
    moveTo(x = start.x, y = start.y)
    val control = controlOf(start = start, end = end, curvature = curvature)
    quadraticTo(x1 = control.x, y1 = control.y, x2 = end.x, y2 = end.y)
}
