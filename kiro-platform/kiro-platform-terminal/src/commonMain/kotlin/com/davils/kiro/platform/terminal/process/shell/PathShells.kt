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
import com.davils.kiro.platform.terminal.process.host.TerminalSystem

/**
 * Names every known shell in the folders of the variable `PATH` and, except on Windows, in the usual ones beside it,
 * because an application started from a desktop knows a short `PATH` only.
 *
 * @param facts what is known of the computer.
 * @constructor Describes the source.
 * @since 1.0.0
 */
public class PathShells(private val facts: HostFacts) : ShellSource {
    private val isWindows: Boolean = facts.system == TerminalSystem.Windows

    /**
     * Names the shells.
     *
     * @return the shells, of which some may not be there.
     * @since 1.0.0
     */
    override suspend fun find(): List<Shell> {
        val path = facts.environment.entries.firstOrNull { [name, _] -> name.equals("PATH", ignoreCase = true) }
        val named = path?.value.orEmpty().split(';'.takeIf { isWindows } ?: ':')
        val folders = named.filter(::isComplete) + usualFolders()
        return folders.distinct().flatMap(::shellsIn)
    }

    private fun isComplete(folder: String): Boolean = folder.startsWith('/') || folder.drop(1).startsWith(":\\")

    private fun shellsIn(folder: String): List<Shell> {
        if (!isWindows) return ShellKind.programs.map { name -> Shell("${folder.trimEnd('/')}/$name") }
        return PORTABLE.map { name -> Shell("${folder.trimEnd('\\')}\\$name.exe") }
    }

    private fun usualFolders(): List<String> {
        if (isWindows) return emptyList()
        return USUAL + OWN.map { folder -> "${facts.home}/$folder" }
    }

    private companion object {
        val PORTABLE: List<String> = listOf("pwsh", "nu", "elvish", "xonsh")
        val USUAL: List<String> = listOf(
            "/opt/homebrew/bin",
            "/usr/local/bin",
            "/usr/bin",
            "/bin",
            "/opt/local/bin",
            "/home/linuxbrew/.linuxbrew/bin",
            "/run/current-system/sw/bin",
            "/nix/var/nix/profiles/default/bin",
            "/snap/bin",
        )
        val OWN: List<String> = listOf(".local/bin", ".cargo/bin", ".nix-profile/bin")
    }
}
