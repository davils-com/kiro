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
import kotlin.time.Clock

private const val LONGEST: Int = 4_096

internal class CommandLog(private val machine: Machine, private val clock: Clock) {
    private var count: Long = 0
    private var current: Block? = null

    val isAtPrompt: Boolean get() = current?.run { startedAt == null } == true

    val running: Block? get() = current?.takeIf { block -> block.startedAt != null && block.endedAt == null }

    fun promptStarts() {
        if (machine.isAlternate) return
        commandEnds(null)
        count += 1
        val block = Block(count)
        machine.row.prompt = block
        current = block
    }

    fun inputStarts() {
        if (!isAtPrompt) promptStarts()
        val block = current ?: return
        block.inputColumn = machine.cursor.x
        machine.row.input = block
    }

    fun commandIs(text: String) {
        current?.commandLine = PlainTexts.lines(text, LONGEST).ifEmpty { null }
    }

    fun outputStarts() {
        if (machine.isAlternate || !isAtPrompt) return
        val block = current ?: return
        block.startedAt = clock.now()
        machine.row.output = block
        machine.tell(TerminalEvent.CommandStarted(block.number))
    }

    fun commandEnds(exitCode: Int?) {
        val block = running ?: return
        val started = block.startedAt ?: return
        val now = clock.now()
        block.endedAt = now
        block.exitCode = exitCode
        val millis = (now - started).inWholeMilliseconds.coerceAtLeast(0)
        machine.tell(TerminalEvent.CommandEnded(number = block.number, exitCode = exitCode, millis = millis))
    }
}
