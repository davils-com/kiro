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

package com.davils.kiro.ui.terminal.drawing.internal

internal enum class CrossSide(val isFlat: Boolean, val isForward: Boolean, val beforeOffset: Int) {
    Up(isFlat = false, isForward = false, beforeOffset = -1),
    Right(isFlat = true, isForward = true, beforeOffset = -1),
    Down(isFlat = false, isForward = true, beforeOffset = 1),
    Left(isFlat = true, isForward = false, beforeOffset = 1),
    ;

    fun turned(by: Int): CrossSide = entries[(ordinal + by) % entries.size]
}
