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

package com.davils.kiro.platform.terminal.process.host.internal

import com.davils.kiro.platform.terminal.process.host.TerminalSystem
import com.davils.kiro.platform.terminal.process.internal.foreign.NativeFunctions
import com.davils.kore.core.failure.isolated
import java.lang.foreign.Arena
import java.lang.foreign.Linker
import java.lang.foreign.ValueLayout.ADDRESS
import java.lang.foreign.ValueLayout.JAVA_BYTE
import java.lang.foreign.ValueLayout.JAVA_INT
import java.lang.foreign.ValueLayout.JAVA_LONG

private const val LONGEST: Long = 256

internal object HostNames {
    fun of(system: TerminalSystem, environment: Map<String, String>): String? = when (system) {
        TerminalSystem.Linux, TerminalSystem.MacOs -> isolated { asked() }.getOrNull()
        TerminalSystem.Windows -> environment["COMPUTERNAME"]
        TerminalSystem.Other -> null
    }

    private fun asked(): String? = Arena.ofConfined().use { arena ->
        val functions = NativeFunctions(Linker.nativeLinker().defaultLookup())
        val call = functions.of("gethostname", JAVA_INT, ADDRESS, JAVA_LONG)
        val name = arena.allocate(LONGEST)
        val isKnown = call.int(name, LONGEST - 1) == 0
        name.set(JAVA_BYTE, LONGEST - 1, 0)
        name.getString(0).takeIf { found -> isKnown && found.isNotEmpty() }
    }
}
