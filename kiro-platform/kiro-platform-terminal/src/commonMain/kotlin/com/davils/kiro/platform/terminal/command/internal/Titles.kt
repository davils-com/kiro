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

package com.davils.kiro.platform.terminal.command.internal

import com.davils.kiro.platform.terminal.TerminalEvent
import com.davils.kiro.platform.terminal.machine.internal.Machine

private const val LONGEST: Int = 256

private const val MOST: Int = 16

internal class Titles(private val machine: Machine) {
    private val stack: ArrayDeque<String> = ArrayDeque()
    private var title: String = ""

    fun change(text: String) {
        title = PlainTexts.line(text, LONGEST)
        machine.tell(TerminalEvent.Title(title))
    }

    fun push() {
        if (stack.size == MOST) stack.removeFirst()
        stack.addLast(title)
    }

    fun pop() {
        stack.removeLastOrNull()?.let(::change)
    }

    fun clear() {
        stack.clear()
        if (title.isNotEmpty()) change("")
    }
}
