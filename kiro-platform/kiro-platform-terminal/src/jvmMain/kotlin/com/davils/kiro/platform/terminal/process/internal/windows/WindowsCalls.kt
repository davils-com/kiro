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
import com.davils.kiro.platform.terminal.process.internal.foreign.NativeFunctions
import java.lang.foreign.Arena
import java.lang.foreign.MemorySegment
import java.lang.foreign.SymbolLookup
import java.lang.foreign.ValueLayout.ADDRESS
import java.lang.foreign.ValueLayout.JAVA_INT
import java.lang.foreign.ValueLayout.JAVA_LONG

private const val FOREVER: Int = -1

private const val HEIGHT_SHIFT: Int = 16

private const val LIMITS_CLASS: Int = 9

private const val LIMITS_BYTES: Long = 144

private const val LIMITS_FLAGS: Long = 16

private const val END_WITH_JOB: Int = 0x2000

internal class WindowsCalls(symbols: SymbolLookup) {
    private val functions = NativeFunctions(symbols)
    private val pipe = functions.of("CreatePipe", JAVA_INT, ADDRESS, ADDRESS, ADDRESS, JAVA_INT)
    private val console = functions.of("CreatePseudoConsole", JAVA_INT, JAVA_INT, ADDRESS, ADDRESS, JAVA_INT, ADDRESS)
    private val resize = functions.of("ResizePseudoConsole", JAVA_INT, ADDRESS, JAVA_INT)
    private val endConsole = functions.silent("ClosePseudoConsole", ADDRESS)
    private val job = functions.of("CreateJobObjectW", ADDRESS, ADDRESS, ADDRESS)
    private val limit = functions.of("SetInformationJobObject", JAVA_INT, ADDRESS, JAVA_INT, ADDRESS, JAVA_INT)
    private val join = functions.of("AssignProcessToJobObject", JAVA_INT, ADDRESS, ADDRESS)
    private val endJob = functions.of("TerminateJobObject", JAVA_INT, ADDRESS, JAVA_INT)
    private val resume = functions.of("ResumeThread", JAVA_INT, ADDRESS)
    private val wait = functions.of("WaitForSingleObject", JAVA_INT, ADDRESS, JAVA_INT)
    private val code = functions.of("GetExitCodeProcess", JAVA_INT, ADDRESS, ADDRESS)
    private val read = functions.of("ReadFile", JAVA_INT, ADDRESS, ADDRESS, JAVA_INT, ADDRESS, ADDRESS)
    private val write = functions.of("WriteFile", JAVA_INT, ADDRESS, ADDRESS, JAVA_INT, ADDRESS, ADDRESS)
    private val close = functions.of("CloseHandle", JAVA_INT, ADDRESS)

    val creator: WindowsCreator = WindowsCreator(functions)

    fun pipe(): WindowsPipe? = Arena.ofConfined().use { arena ->
        val ends = arena.allocate(ADDRESS, 2)
        val second = ends.asSlice(ADDRESS.byteSize())
        if (pipe.int(ends, second, MemorySegment.NULL, 0) == 0) return null
        WindowsPipe(reading = ends.getAtIndex(ADDRESS, 0), writing = ends.getAtIndex(ADDRESS, 1))
    }

    fun console(size: TerminalSize, input: MemorySegment, output: MemorySegment): MemorySegment? =
        Arena.ofConfined().use { arena ->
            val place = arena.allocate(ADDRESS)
            val result = console.int(placeOf(size), input, output, 0, place)
            place.get(ADDRESS, 0).takeIf { result == 0 }
        }

    fun resize(console: MemorySegment, size: TerminalSize) {
        val _ = resize.int(console, placeOf(size))
    }

    fun endConsole(console: MemorySegment) {
        endConsole.run(console)
    }

    fun job(): MemorySegment? = Arena.ofConfined().use { arena ->
        val job = job.address(MemorySegment.NULL, MemorySegment.NULL)
        if (job == MemorySegment.NULL) return null
        val limits = arena.allocate(LIMITS_BYTES, JAVA_LONG.byteSize())
        limits.set(JAVA_INT, LIMITS_FLAGS, END_WITH_JOB)
        val _ = limit.int(job, LIMITS_CLASS, limits, LIMITS_BYTES.toInt())
        job
    }

    fun begin(job: MemorySegment, process: WindowsCreated) {
        val _ = join.int(job, process.process)
        val _ = resume.int(process.thread)
        close(process.thread)
    }

    fun endJob(job: MemorySegment) {
        val _ = endJob.int(job, 1)
    }

    fun await(process: MemorySegment): Int = Arena.ofConfined().use { arena ->
        val _ = wait.int(process, FOREVER)
        val found = arena.allocate(JAVA_INT)
        val _ = code.int(process, found)
        found.get(JAVA_INT, 0)
    }

    fun read(file: MemorySegment, target: MemorySegment, count: MemorySegment): Int {
        val isRead = read.int(file, target, target.byteSize().toInt(), count, MemorySegment.NULL) != 0
        return count.get(JAVA_INT, 0).takeIf { isRead } ?: -1
    }

    fun write(file: MemorySegment, source: MemorySegment, count: MemorySegment): Int {
        val isWritten = write.int(file, source, source.byteSize().toInt(), count, MemorySegment.NULL) != 0
        return count.get(JAVA_INT, 0).takeIf { isWritten } ?: -1
    }

    fun close(handle: MemorySegment) {
        val _ = close.int(handle)
    }

    private fun placeOf(size: TerminalSize): Int = size.rows shl HEIGHT_SHIFT or size.columns
}
