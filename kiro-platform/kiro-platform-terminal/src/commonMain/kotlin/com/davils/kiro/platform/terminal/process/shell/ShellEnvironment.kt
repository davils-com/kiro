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
 * Makes the environment a program in a terminal starts with: the one of this process without what belongs to the
 * terminal this process was started from, and with what names this one.
 *
 * @param facts what is known of the computer.
 * @param name the name of this application, which programs find in `TERM_PROGRAM`.
 * @param version the version of this application, which programs find in `TERM_PROGRAM_VERSION`.
 * @constructor Prepares the environment.
 * @since 1.0.0
 */
public class ShellEnvironment(private val facts: HostFacts, private val name: String, private val version: String) {
    private val own: String = "${name.uppercase()}_"

    /**
     * Returns the environment for a shell.
     *
     * @param program the absolute path of the shell.
     * @param added variables that are set as well and go before all others.
     * @return the variables.
     * @since 1.0.0
     */
    public fun of(program: String, added: Map<String, String>): Map<String, String> {
        val kept = facts.environment.filterKeys { name -> !isForeign(name) }
        val language = mapOf("LANG" to "${facts.language}.UTF-8")
        val named = mapOf(
            "TERM" to "xterm-256color",
            "COLORTERM" to "truecolor",
            "TERM_PROGRAM" to name,
            "TERM_PROGRAM_VERSION" to version,
        )
        val shell = mapOf("SHELL" to program)
        val spoken = kept + language.filterKeys { isSilent(kept) } + named
        return spoken + shell.filterKeys { facts.system != TerminalSystem.Windows } + added
    }

    private fun isSilent(kept: Map<String, String>): Boolean =
        facts.system == TerminalSystem.MacOs && kept.keys.none { name -> name in LANGUAGE }

    private fun isForeign(name: String): Boolean {
        val isOwn = name.startsWith(own)
        return isOwn || name in FOREIGN || STARTS.any(name::startsWith)
    }

    private companion object {
        val LANGUAGE: Set<String> = setOf("LANG", "LC_ALL", "LC_CTYPE")
        val FOREIGN: Set<String> = setOf(
            "TERM_SESSION_ID",
            "TERMINFO",
            "TERMINFO_DIRS",
            "VTE_VERSION",
            "TMUX",
            "TMUX_PANE",
            "STY",
            "WINDOW",
            "WINDOWID",
            "COLUMNS",
            "LINES",
            "SHLVL",
            "OLDPWD",
            "PWD",
            "_",
        )
        val STARTS: List<String> = listOf(
            "KITTY_",
            "GHOSTTY_",
            "WEZTERM_",
            "ITERM_",
            "ALACRITTY_",
            "KONSOLE_",
            "WT_",
            "VSCODE_",
            "ZELLIJ",
            "_JPACKAGE_",
        )
    }
}
