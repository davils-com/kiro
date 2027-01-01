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

package com.davils.kiro.platform.terminal.machine.internal

import com.davils.kiro.platform.terminal.cell.internal.Pen
import com.davils.kiro.platform.terminal.charset.internal.Charsets

internal class CursorState {
    val pen: Pen = Pen()
    val charsets: Charsets = Charsets()
    var x: Int = 0
    var y: Int = 0
    var isWrapPending: Boolean = false
    var isOrigin: Boolean = false

    fun move(x: Int, y: Int) {
        this.x = x
        this.y = y
        isWrapPending = false
    }

    fun take(other: CursorState) {
        pen.take(other.pen)
        charsets.take(other.charsets)
        x = other.x
        y = other.y
        isWrapPending = other.isWrapPending
        isOrigin = other.isOrigin
    }

    fun reset() {
        pen.clear()
        charsets.reset()
        move(x = 0, y = 0)
        isOrigin = false
    }
}
