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
import com.davils.kiro.platform.terminal.process.internal.foreign.NativeFunctions
import java.lang.foreign.Arena
import java.lang.foreign.MemorySegment
import java.lang.foreign.SymbolLookup
import java.lang.foreign.ValueLayout.ADDRESS
import java.lang.foreign.ValueLayout.JAVA_INT
import java.lang.foreign.ValueLayout.JAVA_LONG
import java.lang.foreign.ValueLayout.JAVA_SHORT

private const val FD_SET: Int = 2

private const val STATUS_SET: Int = 4

private const val CLOSE_ON_EXEC: Int = 1

private const val LONGEST_NAME: Long = 128

private const val WINDOW_BYTES: Long = 8

private const val INTERRUPTED: Int = 4

private const val SIGNALED: Int = 0x7F

private const val EXIT_SHIFT: Int = 8

private const val EXIT: Int = 0xFF

private const val BY_SIGNAL: Int = 128

internal class PosixCalls(val system: PosixSystem, symbols: SymbolLookup) {
    private val functions = NativeFunctions(symbols)
    private val openMaster = functions.of("posix_openpt", JAVA_INT, JAVA_INT)
    private val grant = functions.of("grantpt", JAVA_INT, JAVA_INT)
    private val unlock = functions.of("unlockpt", JAVA_INT, JAVA_INT)
    private val nameOf = functions.of("ptsname", ADDRESS, JAVA_INT)
    private val control = functions.varied("fcntl", fixed = 2, result = JAVA_INT, JAVA_INT, JAVA_INT, JAVA_INT)
    private val device = functions.varied("ioctl", fixed = 2, result = JAVA_INT, JAVA_INT, JAVA_LONG, ADDRESS)
    private val open = functions.varied("open", fixed = 2, result = JAVA_INT, ADDRESS, JAVA_INT, JAVA_INT)
    private val pipe = functions.of("pipe", JAVA_INT, ADDRESS)
    private val close = functions.of("close", JAVA_INT, JAVA_INT)
    private val read = functions.watched("read", JAVA_LONG, JAVA_INT, ADDRESS, JAVA_LONG)
    private val write = functions.watched("write", JAVA_LONG, JAVA_INT, ADDRESS, JAVA_LONG)
    private val poll = functions.of("poll", JAVA_INT, ADDRESS, system.countLayout, JAVA_INT)
    private val kill = functions.of("kill", JAVA_INT, JAVA_INT, JAVA_INT)
    private val front = functions.of("tcgetpgrp", JAVA_INT, JAVA_INT)
    private val wait = functions.watched("waitpid", JAVA_INT, JAVA_INT, ADDRESS, JAVA_INT)

    val spawner: PosixSpawner = PosixSpawner(system = system, functions = functions)

    fun terminal(): PosixTerminal? {
        val master = openMaster.int(system.openFlags)
        if (master < 0) return null
        val isReady = grant.int(master) == 0 && unlock.int(master) == 0
        val address = nameOf.address(master).takeIf { found -> isReady && found != MemorySegment.NULL }
        val slave = address?.reinterpret(LONGEST_NAME)?.getString(0)
        val held = slave?.let(::hold) ?: -1
        val known = slave?.takeIf { held >= 0 }
        val opened = known?.let { name -> PosixTerminal(master = master, held = held, name = name) }
        opened?.let(::prepare) ?: close(master)
        return opened
    }

    fun wake(): WakePipe? = Arena.ofConfined().use { arena ->
        val ends = arena.allocate(JAVA_INT, 2)
        if (pipe.int(ends) != 0) return null
        val wake = WakePipe(reading = ends.getAtIndex(JAVA_INT, 0), writing = ends.getAtIndex(JAVA_INT, 1))
        keepPrivate(wake.reading)
        keepPrivate(wake.writing)
        wake
    }

    fun resize(file: Int, size: TerminalSize) {
        Arena.ofConfined().use { arena ->
            val window = arena.allocate(WINDOW_BYTES, JAVA_SHORT.byteSize())
            val parts = listOf(size.rows, size.columns, size.columns * size.cellWidth, size.rows * size.cellHeight)
            parts.forEachIndexed { index, part -> window.setAtIndex(JAVA_SHORT, index.toLong(), part.toShort()) }
            val _ = device.int(file, system.sizeRequest, window)
        }
    }

    fun poll(places: MemorySegment, count: Int, millis: Int): Int = poll.int(places, system.count(count), millis)

    fun read(file: Int, target: MemorySegment, error: NativeError): PosixTransfer =
        transferred(read.long(error.state, file, target, target.byteSize()), error)

    fun write(file: Int, source: MemorySegment, error: NativeError): PosixTransfer =
        transferred(write.long(error.state, file, source, source.byteSize()), error)

    fun signal(process: Int, number: Int): Boolean = kill.int(process, number) == 0

    fun foreground(file: Int): Int = front.int(file)

    fun await(process: Int): Int = Arena.ofConfined().use { arena ->
        val error = NativeError(arena)
        val status = arena.allocate(JAVA_INT)
        do {
            val found = wait.int(error.state, process, status, 0)
        } while (found < 0 && error.code == INTERRUPTED)
        codeOf(status.get(JAVA_INT, 0))
    }

    fun close(file: Int) {
        val _ = close.int(file)
    }

    private fun hold(name: String): Int = Arena.ofConfined().use { arena ->
        val held = open.int(arena.allocateFrom(name), system.openFlags, 0)
        if (held >= 0) keepPrivate(held)
        held
    }

    private fun keepPrivate(file: Int) {
        val _ = control.int(file, FD_SET, CLOSE_ON_EXEC)
    }

    private fun transferred(count: Long, error: NativeError): PosixTransfer {
        if (count > 0) return PosixTransfer.Moved(count.toInt())
        val isLater = count < 0 && error.code in setOf(INTERRUPTED, system.again)
        return PosixTransfer.Later.takeIf { isLater } ?: PosixTransfer.Ended
    }

    private fun prepare(terminal: PosixTerminal) {
        keepPrivate(terminal.master)
        val _ = control.int(terminal.master, STATUS_SET, system.nonBlocking)
    }

    private fun codeOf(status: Int): Int {
        val signal = status and SIGNALED
        val exited = status shr EXIT_SHIFT and EXIT
        return (BY_SIGNAL + signal).takeIf { signal != 0 } ?: exited
    }
}
