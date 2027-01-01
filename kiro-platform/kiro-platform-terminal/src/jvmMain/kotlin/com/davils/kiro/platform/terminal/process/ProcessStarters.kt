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

package com.davils.kiro.platform.terminal.process

import com.davils.kiro.platform.terminal.process.host.TerminalSystem
import com.davils.kiro.platform.terminal.process.internal.posix.PosixCalls
import com.davils.kiro.platform.terminal.process.internal.posix.PosixStarter
import com.davils.kiro.platform.terminal.process.internal.posix.PosixSystem
import com.davils.kiro.platform.terminal.process.internal.windows.WindowsCalls
import com.davils.kiro.platform.terminal.process.internal.windows.WindowsStarter
import com.davils.kore.core.failure.isolated
import java.lang.foreign.Arena
import java.lang.foreign.Linker
import java.lang.foreign.SymbolLookup

private val NONE = ProcessStarter { _, _, _ -> ProcessStart.Failed(ProcessProblem.NoTerminal) }

/**
 * Returns what starts programs in a terminal of an operating system.
 *
 * On Linux and macOS a program gets a pseudo terminal, on Windows the pseudo console. Nothing is loaded before the
 * first call. Where the system offers neither, every start fails with [ProcessProblem.NoTerminal].
 *
 * @param system the operating system this runs on.
 * @return the starter.
 * @since 1.0.0
 */
public fun processStarter(system: TerminalSystem): ProcessStarter {
    val starter = isolated { starterOf(system) }
    return starter.getOrNull() ?: NONE
}

private fun starterOf(system: TerminalSystem): ProcessStarter = when (system) {
    TerminalSystem.MacOs -> PosixStarter(PosixCalls(system = PosixSystem.Macos, symbols = usualSymbols()))
    TerminalSystem.Linux -> PosixStarter(PosixCalls(system = PosixSystem.Linux, symbols = usualSymbols()))
    TerminalSystem.Windows -> WindowsStarter(WindowsCalls(SymbolLookup.libraryLookup("kernel32", Arena.global())))
    TerminalSystem.Other -> NONE
}

private fun usualSymbols(): SymbolLookup = Linker.nativeLinker().defaultLookup()
