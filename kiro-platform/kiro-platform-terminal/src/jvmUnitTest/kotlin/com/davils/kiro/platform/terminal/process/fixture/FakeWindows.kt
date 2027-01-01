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

package com.davils.kiro.platform.terminal.process.fixture

import java.lang.foreign.MemorySegment
import java.lang.foreign.ValueLayout.ADDRESS
import java.lang.foreign.ValueLayout.JAVA_BYTE
import java.lang.foreign.ValueLayout.JAVA_INT
import java.lang.foreign.ValueLayout.JAVA_LONG
import java.util.concurrent.CompletableFuture
import java.util.concurrent.ConcurrentLinkedQueue
import java.util.concurrent.LinkedBlockingQueue
import java.util.concurrent.atomic.AtomicLong

private const val TRAITS: Long = 48

private const val LIMITS: Long = 144

private const val START: Long = 112

private const val CREATED: Long = 24

private const val LIMIT_FLAGS: Long = 16

private const val START_FLAGS: Long = 60

private const val IDENTITY: Long = 16

private const val HEX: Int = 16

private const val COLUMNS: Int = 0xFFFF

private const val ROWS: Int = 16

private const val PROCESS_ID: Int = 77

private const val TEXT: Long = 4_096

@Suppress("FunctionName", "FunctionNameMaxLength", "LongParameterList", "TooManyFunctions", "UnusedParameter")
internal class FakeWindows(private val refused: String = "", private val isDeaf: Boolean = false) {
    private val handles = AtomicLong(0x100)
    private val said = LinkedBlockingQueue<ByteArray>()
    private val code = CompletableFuture<Int>()

    val calls: ConcurrentLinkedQueue<String> = ConcurrentLinkedQueue()

    val typed: StringBuffer = StringBuffer()

    val opened: ConcurrentLinkedQueue<Long> = ConcurrentLinkedQueue()

    val closed: ConcurrentLinkedQueue<Long> = ConcurrentLinkedQueue()

    private val nextHandle: MemorySegment
        get() = MemorySegment.ofAddress(handles.incrementAndGet().also { handle -> opened += handle })

    fun say(text: String) {
        said += text.encodeToByteArray()
    }

    fun exit(number: Int) {
        val _ = code.complete(number)
    }

    fun CreatePipe(reading: MemorySegment, writing: MemorySegment, traits: MemorySegment, size: Int): Int {
        if (refused == "CreatePipe") return 0
        reading.reinterpret(ADDRESS.byteSize()).set(ADDRESS, 0, nextHandle)
        writing.reinterpret(ADDRESS.byteSize()).set(ADDRESS, 0, nextHandle)
        return 1
    }

    fun CreatePseudoConsole(
        size: Int,
        input: MemorySegment,
        output: MemorySegment,
        flags: Int,
        place: MemorySegment,
    ): Int {
        if (refused == "CreatePseudoConsole") return -1
        calls += "console ${sizeOf(size)}"
        place.reinterpret(ADDRESS.byteSize()).set(ADDRESS, 0, MemorySegment.ofAddress(1))
        return 0
    }

    fun ResizePseudoConsole(console: MemorySegment, size: Int): Int {
        calls += "resize ${sizeOf(size)}"
        return 0
    }

    fun ClosePseudoConsole(console: MemorySegment) {
        calls += "end console"
        if (!isDeaf) exit(-1)
        said += ByteArray(0)
    }

    fun CreateJobObjectW(traits: MemorySegment, name: MemorySegment): MemorySegment {
        if (refused == "CreateJobObjectW") return MemorySegment.NULL
        return nextHandle
    }

    fun SetInformationJobObject(job: MemorySegment, kind: Int, limits: MemorySegment, size: Int): Int {
        calls += "limit $kind ${limits.reinterpret(LIMITS).get(JAVA_INT, LIMIT_FLAGS)} $size"
        return 1
    }

    fun AssignProcessToJobObject(job: MemorySegment, process: MemorySegment): Int {
        calls += "join"
        return 1
    }

    fun TerminateJobObject(job: MemorySegment, number: Int): Int {
        calls += "end job"
        exit(number)
        return 1
    }

    fun ResumeThread(thread: MemorySegment): Int {
        calls += "resume"
        return 1
    }

    fun WaitForSingleObject(process: MemorySegment, millis: Int): Int {
        val _ = code.join()
        return 0
    }

    fun GetExitCodeProcess(process: MemorySegment, place: MemorySegment): Int {
        place.reinterpret(JAVA_INT.byteSize()).set(JAVA_INT, 0, code.join())
        return 1
    }

    fun ReadFile(
        file: MemorySegment,
        target: MemorySegment,
        most: Int,
        count: MemorySegment,
        none: MemorySegment,
    ): Int {
        val bytes = said.take()
        if (bytes.isEmpty()) return 0
        target.reinterpret(most.toLong()).copyFrom(MemorySegment.ofArray(bytes))
        count.reinterpret(JAVA_INT.byteSize()).set(JAVA_INT, 0, bytes.size)
        return 1
    }

    fun WriteFile(
        file: MemorySegment,
        source: MemorySegment,
        size: Int,
        count: MemorySegment,
        none: MemorySegment,
    ): Int {
        if (refused == "WriteFile") return 0
        val bytes = source.reinterpret(size.toLong()).toArray(JAVA_BYTE)
        typed.append(bytes.decodeToString())
        count.reinterpret(JAVA_INT.byteSize()).set(JAVA_INT, 0, size)
        return 1
    }

    fun CloseHandle(handle: MemorySegment): Int {
        closed += handle.address()
        return 1
    }

    fun InitializeProcThreadAttributeList(list: MemorySegment, count: Int, flags: Int, size: MemorySegment): Int {
        size.reinterpret(JAVA_LONG.byteSize()).set(JAVA_LONG, 0, TRAITS)
        return 1.takeIf { list != MemorySegment.NULL && refused != "InitializeProcThreadAttributeList" } ?: 0
    }

    fun UpdateProcThreadAttribute(
        list: MemorySegment,
        flags: Int,
        kind: Long,
        value: MemorySegment,
        size: Long,
        before: MemorySegment,
        after: MemorySegment,
    ): Int {
        calls += "trait ${kind.toString(HEX)} ${value.address()} $size"
        return 1.takeIf { refused != "UpdateProcThreadAttribute" } ?: 0
    }

    fun DeleteProcThreadAttributeList(list: MemorySegment) {
        calls += "end traits"
    }

    fun CreateProcessW(
        program: MemorySegment,
        line: MemorySegment,
        processTraits: MemorySegment,
        threadTraits: MemorySegment,
        isInheriting: Int,
        flags: Int,
        environment: MemorySegment,
        folder: MemorySegment,
        start: MemorySegment,
        created: MemorySegment,
    ): Int {
        if (refused == "CreateProcessW") return 0
        val given = start.reinterpret(START)
        val numbers = listOf(isInheriting, given.get(JAVA_INT, 0), given.get(JAVA_INT, START_FLAGS))
        calls += "create ${flags.toString(HEX)} ${numbers.joinToString(separator = " ")}"
        calls += "line ${wide(line)}"
        calls += "folder ${wide(folder)}"
        calls += "first ${wide(environment)}"
        val place = created.reinterpret(CREATED)
        place.set(ADDRESS, 0, nextHandle)
        place.set(ADDRESS, ADDRESS.byteSize(), nextHandle)
        place.set(JAVA_INT, IDENTITY, PROCESS_ID)
        return 1
    }

    private fun sizeOf(size: Int): String = "${size and COLUMNS}x${size shr ROWS}"

    private fun wide(text: MemorySegment): String = text.reinterpret(TEXT).getString(0, Charsets.UTF_16LE)
}
