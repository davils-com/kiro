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

package com.davils.kiro.ui.diagram.sequence.internal

import com.davils.kiro.ui.diagram.model.internal.FrameKind

internal class Frame(val kind: FrameKind, val text: String, val top: Float) {
    var left: Float = Float.MAX_VALUE
        private set

    var right: Float = -Float.MAX_VALUE
        private set

    val divisions: MutableList<Division> = mutableListOf()

    fun touch(from: Float, to: Float) {
        left = minOf(a = left, b = from)
        right = maxOf(a = right, b = to)
    }
}
