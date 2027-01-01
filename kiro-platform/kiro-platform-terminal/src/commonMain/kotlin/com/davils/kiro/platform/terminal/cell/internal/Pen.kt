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

package com.davils.kiro.platform.terminal.cell.internal

import com.davils.kiro.platform.terminal.cell.TerminalLink

internal class Pen {
    var front: Int = 0
    var back: Int = 0
    var style: Int = 0
    var underline: Int = 0
    var link: TerminalLink? = null

    fun reset() {
        front = 0
        back = 0
        style = style and StyleBits.PROTECTED
        underline = 0
    }

    fun clear() {
        reset()
        style = 0
        link = null
    }

    fun take(other: Pen) {
        front = other.front
        back = other.back
        style = other.style
        underline = other.underline
        link = other.link
    }
}
