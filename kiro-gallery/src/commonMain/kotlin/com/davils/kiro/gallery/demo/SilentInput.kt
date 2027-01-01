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

package com.davils.kiro.gallery.demo

import androidx.compose.ui.input.key.KeyEvent
import com.davils.kiro.ui.terminal.input.TerminalGrid
import com.davils.kiro.ui.terminal.input.TerminalInput
import com.davils.kiro.ui.terminal.input.TerminalPointer

internal object SilentInput : TerminalInput {
    override fun resize(grid: TerminalGrid): Unit = Unit

    override fun key(event: KeyEvent): Boolean = false

    override fun text(text: String): Unit = Unit

    override fun point(pointer: TerminalPointer): Boolean = false

    override fun scroll(lines: Int, pointer: TerminalPointer): Unit = Unit

    override fun scrollTo(top: Long): Unit = Unit

    override fun focus(isFocused: Boolean): Unit = Unit
}
