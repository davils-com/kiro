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

package com.davils.kiro.platform.terminal.process.internal.posix

import com.davils.kiro.platform.terminal.TerminalSize
import com.davils.kiro.platform.terminal.process.internal.foreign.NativeError
import java.lang.foreign.Arena
import java.lang.foreign.MemorySegment
import java.lang.foreign.ValueLayout.JAVA_BYTE

internal class PosixFiles(
    private val calls: PosixCalls,
    private val terminal: PosixTerminal,
    private val wake: WakePipe,
) {
    private var isOpen: Boolean = true

    val master: Int get() = terminal.master

    val waking: Int get() = wake.reading

    val foreground: Int? get() = whileOpen { calls.foreground(terminal.master).takeIf { group -> group > 0 } }

    fun resize(size: TerminalSize) {
        whileOpen { calls.resize(terminal.master, size) }
    }

    fun wake() {
        whileOpen {
            Arena.ofConfined().use { arena ->
                calls.write(file = wake.writing, source = arena.allocate(JAVA_BYTE), error = NativeError(arena))
            }
        }
    }

    fun read(target: MemorySegment, error: NativeError): PosixTransfer = calls.read(terminal.master, target, error)

    fun write(source: MemorySegment, error: NativeError): PosixTransfer = calls.write(terminal.master, source, error)

    fun calm(target: MemorySegment, error: NativeError) {
        val _ = calls.read(wake.reading, target, error)
    }

    @Synchronized
    fun close() {
        if (!isOpen) return
        isOpen = false
        listOf(terminal.master, terminal.held, wake.reading, wake.writing).forEach(calls::close)
    }

    @Synchronized
    private fun <R> whileOpen(block: () -> R): R? = block.takeIf { isOpen }?.invoke()
}
