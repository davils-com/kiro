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

package com.davils.kiro.platform.terminal.process.shell

import com.davils.kiro.platform.terminal.process.host.HostFacts

private const val GIT: String = "Git Bash"

/**
 * Names the shells of Windows where they are installed: PowerShell, the command prompt, Git Bash and WSL.
 *
 * @param facts what is known of the computer.
 * @constructor Describes the source.
 * @since 1.0.0
 */
public class WindowsShells(private val facts: HostFacts) : ShellSource {
    /**
     * Names the shells.
     *
     * @return the shells, of which some may not be there.
     * @since 1.0.0
     */
    override suspend fun find(): List<Shell> {
        val system = "${variable("SystemRoot") ?: "C:\\Windows"}\\System32"
        val programs = listOfNotNull(variable("ProgramFiles"), variable("ProgramW6432"))
        val own = variable("LocalAppData")?.let { folder -> "$folder\\Programs" }
        val git = (programs + listOfNotNull(own)).map { folder ->
            Shell(program = """$folder\Git\bin\bash.exe""", label = GIT)
        }
        val newest = programs.map { folder -> Shell(program = """$folder\PowerShell\7\pwsh.exe""") }
        val old = Shell(program = """$system\WindowsPowerShell\v1.0\powershell.exe""", label = "Windows PowerShell")
        val plain = Shell(variable("ComSpec") ?: "$system\\cmd.exe")
        return newest + old + plain + git + Shell("$system\\wsl.exe")
    }

    private fun variable(name: String): String? {
        val found = facts.environment.entries.firstOrNull { [key, _] -> key.equals(name, ignoreCase = true) }
        val value = found?.value.orEmpty()
        return value.takeIf(String::isNotBlank)
    }
}
