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

import com.davils.kiro.platform.terminal.process.host.internal.HostPaths

/**
 * What language a shell speaks.
 *
 * @property label the name to show, empty when there is none for all of them.
 * @property programs the names of its programs without an ending.
 * @since 1.0.0
 */
public enum class ShellKind(public val label: String, public val programs: List<String>) {
    /**
     * The Z shell.
     *
     * @since 1.0.0
     */
    Zsh(label = "Zsh", programs = listOf("zsh")),

    /**
     * The Bourne Again Shell.
     *
     * @since 1.0.0
     */
    Bash(label = "Bash", programs = listOf("bash")),

    /**
     * The friendly interactive shell.
     *
     * @since 1.0.0
     */
    Fish(label = "Fish", programs = listOf("fish")),

    /**
     * PowerShell, the old one of Windows as well.
     *
     * @since 1.0.0
     */
    PowerShell(label = "PowerShell", programs = listOf("pwsh", "powershell")),

    /**
     * Nushell.
     *
     * @since 1.0.0
     */
    Nushell(label = "Nushell", programs = listOf("nu")),

    /**
     * Elvish.
     *
     * @since 1.0.0
     */
    Elvish(label = "Elvish", programs = listOf("elvish")),

    /**
     * The command prompt of Windows.
     *
     * @since 1.0.0
     */
    Cmd(label = "Command Prompt", programs = listOf("cmd")),

    /**
     * The Linux inside Windows.
     *
     * @since 1.0.0
     */
    Wsl(label = "WSL", programs = listOf("wsl")),

    /**
     * Any other shell.
     *
     * @since 1.0.0
     */
    Other(label = "", programs = listOf("xonsh", "ksh", "mksh", "tcsh", "csh", "dash", "ash", "sh")),
    ;

    /**
     * Tells the kinds apart.
     *
     * @since 1.0.0
     */
    public companion object {
        /**
         * The names of the programs of every kind.
         *
         * @since 1.0.0
         */
        public val programs: List<String> = entries.flatMap { kind -> kind.programs }

        /**
         * Returns the kind of a program.
         *
         * @param program its name or its path.
         * @return the kind, [Other] when it is not known.
         * @since 1.0.0
         */
        public fun of(program: String): ShellKind {
            val name = nameOf(program)
            return entries.firstOrNull { kind -> name.lowercase() in kind.programs } ?: Other
        }

        /**
         * Returns the name of a program without its folder and without the ending of Windows.
         *
         * @param program its name or its path.
         * @return the name.
         * @since 1.0.0
         */
        public fun nameOf(program: String): String = HostPaths.nameOf(program).removeSuffix(".exe")
    }
}
