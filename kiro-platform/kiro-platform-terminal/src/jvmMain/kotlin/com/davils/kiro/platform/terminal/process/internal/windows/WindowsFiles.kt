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

package com.davils.kiro.platform.terminal.process.internal.windows

import com.davils.kiro.platform.terminal.TerminalSize
import java.lang.foreign.MemorySegment

internal class WindowsFiles private constructor(
    private val calls: WindowsCalls,
    val console: MemorySegment,
    val job: MemorySegment,
    val input: MemorySegment,
    val output: MemorySegment,
) {
    private var isConsoleOpen: Boolean = true

    @Synchronized
    fun resize(size: TerminalSize) {
        if (isConsoleOpen) calls.resize(console, size)
    }

    fun endConsole() {
        if (isLastUse()) calls.endConsole(console)
    }

    fun close() {
        listOf(input, output, job).forEach(calls::close)
    }

    @Synchronized
    private fun isLastUse(): Boolean {
        val isLast = isConsoleOpen
        isConsoleOpen = false
        return isLast
    }

    companion object {
        fun open(calls: WindowsCalls, size: TerminalSize): WindowsFiles? {
            val typed = calls.pipe()
            val said = calls.pipe()
            if (typed == null || said == null) {
                listOfNotNull(typed, said).forEach { pipe -> listOf(pipe.reading, pipe.writing).forEach(calls::close) }
                return null
            }
            val opened = openOn(calls = calls, size = size, typed = typed, said = said)
            listOf(typed.reading, said.writing).forEach(calls::close)
            if (opened == null) listOf(typed.writing, said.reading).forEach(calls::close)
            return opened
        }

        private fun openOn(
            calls: WindowsCalls,
            size: TerminalSize,
            typed: WindowsPipe,
            said: WindowsPipe,
        ): WindowsFiles? {
            val job = calls.job()
            val console = calls.console(size = size, input = typed.reading, output = said.writing)
            if (job == null || console == null) {
                job?.let(calls::close)
                console?.let(calls::endConsole)
                return null
            }
            return WindowsFiles(
                calls = calls,
                console = console,
                job = job,
                input = typed.writing,
                output = said.reading,
            )
        }
    }
}
