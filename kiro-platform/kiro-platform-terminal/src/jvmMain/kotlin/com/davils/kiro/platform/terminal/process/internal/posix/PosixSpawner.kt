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

import com.davils.kiro.platform.terminal.process.ProcessCommand
import com.davils.kiro.platform.terminal.process.internal.foreign.NativeFunctions
import java.lang.foreign.Arena
import java.lang.foreign.MemorySegment
import java.lang.foreign.ValueLayout.ADDRESS
import java.lang.foreign.ValueLayout.JAVA_INT
import java.lang.foreign.ValueLayout.JAVA_SHORT

private const val ACTIONS_BYTES: Long = 512

private const val TRAITS_BYTES: Long = 1_024

private const val SET_BYTES: Long = 256

private const val ALIGNMENT: Long = 16

private const val READ_WRITE: Int = 2

private const val FIRST_PRIVATE: Int = 3

internal class PosixSpawner(private val system: PosixSystem, functions: NativeFunctions) {
    private val spawn =
        functions.of("posix_spawn", JAVA_INT, ADDRESS, ADDRESS, ADDRESS, ADDRESS, ADDRESS, ADDRESS)
    private val beginActions = functions.of("posix_spawn_file_actions_init", JAVA_INT, ADDRESS)
    private val endActions = functions.of("posix_spawn_file_actions_destroy", JAVA_INT, ADDRESS)
    private val opening =
        functions.of("posix_spawn_file_actions_addopen", JAVA_INT, ADDRESS, JAVA_INT, ADDRESS, JAVA_INT, JAVA_INT)
    private val copying =
        functions.of("posix_spawn_file_actions_adddup2", JAVA_INT, ADDRESS, JAVA_INT, JAVA_INT)
    private val entering = functions.of("posix_spawn_file_actions_addchdir_np", JAVA_INT, ADDRESS, ADDRESS)
    private val closing by lazy {
        functions.of("posix_spawn_file_actions_addclosefrom_np", JAVA_INT, ADDRESS, JAVA_INT)
    }
    private val beginTraits = functions.of("posix_spawnattr_init", JAVA_INT, ADDRESS)
    private val endTraits = functions.of("posix_spawnattr_destroy", JAVA_INT, ADDRESS)
    private val traits = functions.of("posix_spawnattr_setflags", JAVA_INT, ADDRESS, JAVA_SHORT)
    private val usualSignals = functions.of("posix_spawnattr_setsigdefault", JAVA_INT, ADDRESS, ADDRESS)
    private val heldSignals = functions.of("posix_spawnattr_setsigmask", JAVA_INT, ADDRESS, ADDRESS)
    private val everySignal = functions.of("sigfillset", JAVA_INT, ADDRESS)
    private val noSignal = functions.of("sigemptyset", JAVA_INT, ADDRESS)

    fun spawn(command: ProcessCommand, terminal: String): Int? = Arena.ofConfined().use { arena ->
        val actions = arena.allocate(ACTIONS_BYTES, ALIGNMENT)
        val traits = arena.allocate(TRAITS_BYTES, ALIGNMENT)
        val _ = beginActions.int(actions)
        val _ = beginTraits.int(traits)
        describe(arena = arena, traits = traits)
        connect(arena = arena, actions = actions, terminal = terminal, folder = command.folder)
        val line = PosixStartLine.of(system = system, command = command, terminal = terminal)
        val id = arena.allocate(JAVA_INT)
        val values = command.environment.map { [name, value] -> "$name=$value" }
        val program = arena.allocateFrom(line.program)
        val started = spawn.int(
            id,
            program,
            actions,
            traits,
            strings(arena, line.arguments),
            strings(arena, values),
        )
        val _ = endActions.int(actions)
        val _ = endTraits.int(traits)
        id.get(JAVA_INT, 0).takeIf { started == 0 }
    }

    private fun describe(arena: Arena, traits: MemorySegment) {
        val every = arena.allocate(SET_BYTES, ALIGNMENT)
        val none = arena.allocate(SET_BYTES, ALIGNMENT)
        val _ = everySignal.int(every)
        val _ = noSignal.int(none)
        val _ = usualSignals.int(traits, every)
        val _ = heldSignals.int(traits, none)
        val _ = this.traits.int(traits, system.spawnFlags.toShort())
    }

    private fun connect(arena: Arena, actions: MemorySegment, terminal: String, folder: String) {
        val first = when (system) {
            PosixSystem.Macos -> "/dev/null"
            PosixSystem.Linux -> terminal
        }
        val _ = opening.int(actions, 0, arena.allocateFrom(first), READ_WRITE, 0)
        val _ = copying.int(actions, 0, 1)
        val _ = copying.int(actions, 0, 2)
        val _ = entering.int(actions, arena.allocateFrom(folder))
        if (system == PosixSystem.Linux) closing.int(actions, FIRST_PRIVATE)
    }

    private fun strings(arena: Arena, values: List<String>): MemorySegment {
        val table = arena.allocate(ADDRESS, values.size + 1L)
        values.forEachIndexed { index, value -> table.setAtIndex(ADDRESS, index.toLong(), arena.allocateFrom(value)) }
        return table
    }
}
