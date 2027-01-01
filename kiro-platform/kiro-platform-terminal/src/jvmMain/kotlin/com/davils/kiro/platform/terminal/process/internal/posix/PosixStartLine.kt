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

private const val STEP: String = "/bin/bash"

private const val ENTER: String =
    $$"""exec <>"$1" >&0 2>&0; n=$2 p=$3; shift 3; exec -a "$n" "$p" "$@""""

internal class PosixStartLine private constructor(val program: String, val arguments: List<String>) {
    companion object {
        fun of(system: PosixSystem, command: ProcessCommand, terminal: String): PosixStartLine {
            val name = "-${command.name}".takeIf { command.isLogin } ?: command.name
            return when (system) {
                PosixSystem.Linux -> PosixStartLine(command.program, listOf(name) + command.arguments)
                PosixSystem.Macos -> PosixStartLine(STEP, stepped(command, name, terminal))
            }
        }

        private fun stepped(command: ProcessCommand, name: String, terminal: String): List<String> {
            val step = listOf("bash", "--norc", "--noprofile", "-p", "-c", ENTER, "bash")
            return step + listOf(terminal, name, command.program) + command.arguments
        }
    }
}
