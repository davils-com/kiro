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

package com.davils.kiro.ui.terminal.fixture

import androidx.compose.ui.input.key.KeyEvent
import com.davils.kiro.ui.terminal.input.TerminalGrid
import com.davils.kiro.ui.terminal.input.TerminalInput
import com.davils.kiro.ui.terminal.input.TerminalPointer

internal class Heard : TerminalInput {
    val grids: MutableList<TerminalGrid> = mutableListOf()
    val keys: MutableList<KeyEvent> = mutableListOf()
    val texts: MutableList<String> = mutableListOf()
    val pointers: MutableList<TerminalPointer> = mutableListOf()
    val turns: MutableList<Int> = mutableListOf()
    val tops: MutableList<Long> = mutableListOf()
    val focuses: MutableList<Boolean> = mutableListOf()
    var isPointerUsed: Boolean = true

    override fun resize(grid: TerminalGrid) {
        grids += grid
    }

    override fun key(event: KeyEvent): Boolean = keys.add(event)

    override fun text(text: String) {
        texts += text
    }

    override fun point(pointer: TerminalPointer): Boolean {
        pointers += pointer
        return isPointerUsed
    }

    override fun scroll(lines: Int, pointer: TerminalPointer) {
        turns += lines
    }

    override fun scrollTo(top: Long) {
        tops += top
    }

    override fun focus(isFocused: Boolean) {
        focuses += isFocused
    }
}
