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

import com.davils.kiro.platform.terminal.process.ProcessCommand
import com.davils.kiro.platform.terminal.process.internal.foreign.NativeFunctions
import java.lang.foreign.Arena
import java.lang.foreign.MemorySegment
import java.lang.foreign.ValueLayout.ADDRESS
import java.lang.foreign.ValueLayout.JAVA_INT
import java.lang.foreign.ValueLayout.JAVA_LONG

private const val START_BYTES: Long = 112

private const val START_FLAGS: Long = 60

private const val START_TRAITS: Long = 104

private const val OWN_HANDLES: Int = 0x100

private const val CONSOLE_TRAIT: Long = 0x20016

private const val CREATED_BYTES: Long = 24

private const val CREATED_THREAD: Long = 8

private const val CREATED_ID: Long = 16

private const val SUSPENDED: Int = 0x4

private const val UNICODE: Int = 0x400

private const val EXTENDED: Int = 0x80000

internal class WindowsCreator(functions: NativeFunctions) {
    private val begin =
        functions.of("InitializeProcThreadAttributeList", JAVA_INT, ADDRESS, JAVA_INT, JAVA_INT, ADDRESS)
    private val change = functions.of(
        "UpdateProcThreadAttribute",
        JAVA_INT,
        ADDRESS,
        JAVA_INT,
        JAVA_LONG,
        ADDRESS,
        JAVA_LONG,
        ADDRESS,
        ADDRESS,
    )
    private val end = functions.silent("DeleteProcThreadAttributeList", ADDRESS)
    private val create = functions.of(
        "CreateProcessW",
        JAVA_INT,
        ADDRESS,
        ADDRESS,
        ADDRESS,
        ADDRESS,
        JAVA_INT,
        JAVA_INT,
        ADDRESS,
        ADDRESS,
        ADDRESS,
        ADDRESS,
    )

    fun create(command: ProcessCommand, console: MemorySegment): WindowsCreated? = Arena.ofConfined().use { arena ->
        val traits = traits(arena, console) ?: return null
        val created = arena.allocate(CREATED_BYTES, ADDRESS.byteSize())
        val none = MemorySegment.NULL
        val isCreated = create.int(
            none,
            WindowsTexts.wide(arena, WindowsTexts.line(command)),
            none,
            none,
            0,
            SUSPENDED or UNICODE or EXTENDED,
            WindowsTexts.wide(arena, WindowsTexts.environment(command.environment)),
            WindowsTexts.wide(arena, command.folder),
            start(arena, traits),
            created,
        ) != 0
        end.run(traits)
        val found = WindowsCreated(
            process = created.get(ADDRESS, 0),
            thread = created.get(ADDRESS, CREATED_THREAD),
            id = created.get(JAVA_INT, CREATED_ID),
        )
        found.takeIf { isCreated }
    }

    private fun start(arena: Arena, traits: MemorySegment): MemorySegment {
        val start = arena.allocate(START_BYTES, ADDRESS.byteSize())
        start.set(JAVA_INT, 0, START_BYTES.toInt())
        start.set(JAVA_INT, START_FLAGS, OWN_HANDLES)
        start.set(ADDRESS, START_TRAITS, traits)
        return start
    }

    private fun traits(arena: Arena, console: MemorySegment): MemorySegment? {
        val size = arena.allocate(JAVA_LONG)
        val none = MemorySegment.NULL
        val _ = begin.int(none, 1, 0, size)
        val traits = arena.allocate(size.get(JAVA_LONG, 0), ADDRESS.byteSize() * 2)
        if (begin.int(traits, 1, 0, size) == 0) return null
        val isSet = change.int(traits, 0, CONSOLE_TRAIT, console, ADDRESS.byteSize(), none, none) != 0
        if (!isSet) end.run(traits)
        return traits.takeIf { isSet }
    }
}
