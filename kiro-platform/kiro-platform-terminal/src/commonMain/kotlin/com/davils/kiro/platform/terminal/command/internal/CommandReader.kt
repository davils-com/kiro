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

import com.davils.kiro.platform.terminal.frame.TerminalCommand
import com.davils.kiro.platform.terminal.frame.TerminalPlace
import com.davils.kiro.platform.terminal.frame.TerminalRange
import com.davils.kiro.platform.terminal.screen.internal.Screen

private const val TALLEST: Long = 16

internal class CommandReader(private val screen: Screen) {
    private val first: Long get() = screen.history.dropped

    private val end: Long get() = screen.top + screen.height

    fun at(line: Long): TerminalCommand? = screen.lineAt(line)?.prompt?.let { block -> commandOf(block, line) }

    fun shown(top: Long, rows: Int): List<TerminalCommand> {
        val above = (top - TALLEST until top).mapNotNull(::at).lastOrNull()
        val reaching = above?.takeIf { command -> command.input?.run { line >= top } == true }
        return listOfNotNull(reaching) + (top until top + rows).mapNotNull(::at)
    }

    fun before(line: Long): TerminalCommand? {
        for (number in line - 1 downTo first) at(number)?.let { command -> return command }
        return null
    }

    fun after(line: Long): TerminalCommand? {
        for (number in line + 1 until end) at(number)?.let { command -> return command }
        return null
    }

    fun output(line: Long): TerminalRange? {
        val block = screen.lineAt(line)?.prompt
        val last = after(line)?.line ?: end
        val numbers = (line until last).takeIf { block != null }
        val start = numbers?.firstOrNull { number -> screen.lineAt(number)?.output === block } ?: return null
        val end = TerminalPlace(line = last, column = 0)
        return TerminalRange.of(from = TerminalPlace(line = start, column = 0), to = end)
    }

    private fun commandOf(block: Block, line: Long): TerminalCommand {
        val started = block.startedAt
        val ended = block.endedAt
        return TerminalCommand(
            number = block.number,
            line = line,
            text = block.commandLine,
            startedAt = started,
            duration = started?.let { start -> ended?.minus(start) },
            exitCode = block.exitCode,
            input = inputOf(block, line),
        )
    }

    private fun inputOf(block: Block, line: Long): TerminalPlace? {
        val column = block.inputColumn ?: return null
        val lines = line until minOf(a = end, b = line + TALLEST)
        val found = lines.firstOrNull { number -> screen.lineAt(number)?.input === block }
        return found?.let { number -> TerminalPlace(line = number, column = column) }
    }
}
