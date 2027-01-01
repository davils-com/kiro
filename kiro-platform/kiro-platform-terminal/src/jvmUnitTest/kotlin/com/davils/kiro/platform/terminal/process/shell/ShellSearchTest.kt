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
import com.davils.kiro.platform.terminal.process.host.HostFiles
import com.davils.kiro.platform.terminal.process.host.TerminalSystem
import com.davils.kiro.platform.terminal.process.shell.fixture.FakeFiles
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContainAll
import io.kotest.matchers.collections.shouldNotContainAnyOf
import io.kotest.matchers.maps.shouldContainAll
import io.kotest.matchers.shouldBe
import kotlinx.coroutines.coroutineScope

private const val ZSH: String = "/bin/zsh"

private const val BASH: String = "/bin/bash"

private const val OTHER_BASH: String = "/opt/homebrew/bin/bash"

private const val SAME_BASH: String = "/usr/bin/bash"

private const val FISH: String = "/opt/homebrew/bin/fish"

private const val OWN: String = "SHELL"

private const val SH: String = "/bin/sh"

private const val GIT_SHELL: String = "/usr/bin/git-shell"

private const val NO_LOGIN: String = "/sbin/nologin"

private fun facts(system: TerminalSystem, vararg environment: Pair<String, String>): HostFacts =
    HostFacts(system = system, environment = mapOf(*environment), home = "/home/ada", language = "de_DE")

private suspend fun found(files: HostFiles, vararg sources: ShellSource): List<Shell> = coroutineScope {
    val search = ShellSearch(sources = sources.toList(), files = files, scope = this)
    search.shells()
}

class ShellSearchTest : FunSpec({
    context("the shells of this machine") {
        test("are those of the system and of the path, the own one first and each only once") {
            val programs = setOf(
                ZSH, BASH, SAME_BASH, FISH, OTHER_BASH,
                SH, GIT_SHELL, NO_LOGIN, "/home/ada/.cargo/bin/nu",
            )
            val files = FakeFiles(
                programs = programs,
                texts = mapOf(
                    "/etc/shells" to listOf("# known", BASH, SH, GIT_SHELL, NO_LOGIN, "/gone", "").joinToString(
                        separator = "\n",
                    ),
                ),
                links = mapOf(SAME_BASH to BASH),
            )
            val facts = facts(TerminalSystem.MacOs, OWN to ZSH, "PATH" to "/usr/bin:relative:/bin")
            val shells = found(files, LoginShells(facts, files), PathShells(facts))
            shells.map { shell -> shell.program } shouldBe listOf(
                ZSH,
                BASH,
                OTHER_BASH,
                FISH,
                "/home/ada/.cargo/bin/nu",
                SH,
            )
            shells.map { shell -> shell.name } shouldBe listOf("Zsh", "Bash", "Bash", "Fish", "Nushell", "sh")
        }

        test("are found on Windows at their usual places") {
            val programs = setOf(
                """C:\Program Files\PowerShell\7\pwsh.exe""",
                """C:\Windows\System32\WindowsPowerShell\v1.0\powershell.exe""",
                """C:\Windows\System32\cmd.exe""",
                """C:\Program Files\Git\bin\bash.exe""",
                """C:\Windows\System32\wsl.exe""",
                """D:\tools\nu.exe""",
            )
            val files = FakeFiles(programs)
            val facts = facts(
                TerminalSystem.Windows,
                "SYSTEMROOT" to """C:\Windows""",
                "ProgramFiles" to """C:\Program Files""",
                "LOCALAPPDATA" to """C:\Users\Ada\AppData\Local""",
                "Path" to """D:\tools;relative""",
            )
            val shells = found(files, WindowsShells(facts), PathShells(facts))
            shells.map { shell -> shell.name } shouldBe listOf(
                "PowerShell",
                "Git Bash",
                "Windows PowerShell",
                "Nushell",
                "Command Prompt",
                "WSL",
            )
        }

        test("may be none") {
            val files = FakeFiles(emptySet())
            val facts = facts(TerminalSystem.Linux)
            val shells = found(files, LoginShells(facts, files), PathShells(facts))
            shells shouldBe emptyList()
        }
    }

    context("the environment of a shell") {
        test("says what this terminal is and nothing of another one") {
            val facts = facts(
                TerminalSystem.MacOs,
                "TERM" to "ghostty",
                "KITTY_PID" to "1",
                "TMUX" to "x",
                "HOME" to "/me",
            )
            val environment = ShellEnvironment(facts = facts, name = "Kide", version = "1.2.3").of(
                ZSH,
                mapOf("A" to "b"),
            )
            environment shouldContainAll mapOf(
                "TERM" to "xterm-256color",
                "TERM_PROGRAM" to "Kide",
                "TERM_PROGRAM_VERSION" to "1.2.3",
                "LANG" to "de_DE.UTF-8",
                OWN to ZSH,
                "HOME" to "/me",
                "A" to "b",
            )
            environment.keys shouldNotContainAnyOf setOf("KITTY_PID", "TMUX")
        }

        test("keeps the language that is set, and has no shell on Windows") {
            val known = facts(TerminalSystem.MacOs, "LC_ALL" to "C")
            val kept = ShellEnvironment(facts = known, name = "Kide", version = "1").of(SH, emptyMap())
            ("LANG" in kept) shouldBe false
            val windows = ShellEnvironment(facts = facts(TerminalSystem.Windows), name = "Kide", version = "1").of(
                "cmd.exe",
                emptyMap(),
            )
            windows.keys shouldContainAll setOf("TERM", "COLORTERM")
            (OWN in windows) shouldBe false
        }
    }
})
