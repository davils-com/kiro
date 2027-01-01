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

import com.davils.kiro.platform.terminal.process.host.HostFiles
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.Deferred
import kotlinx.coroutines.async

/**
 * Searches the shells of a computer once, when they are asked for the first time, and keeps them.
 *
 * Programs that are not there, two names of one program and programs that are no shell for a person, such as `nologin`,
 * are left out. No program is started.
 *
 * @param sources name the shells. The first one found stays first, the others follow by kind.
 * @param files looks at the programs.
 * @param scope runs the search.
 * @constructor Prepares the search.
 * @since 1.0.0
 */
public class ShellSearch(
    private val sources: List<ShellSource>,
    private val files: HostFiles,
    scope: CoroutineScope,
) {
    private val found: Deferred<List<Shell>> = scope.async(start = CoroutineStart.LAZY) { search() }

    /**
     * Returns the shells, after the search when it is not done yet.
     *
     * @return the shells, the one of the login first.
     * @since 1.0.0
     */
    public suspend fun shells(): List<Shell> = found.await()

    private suspend fun search(): List<Shell> {
        val named = sources.flatMap { source -> source.find() }
        val fitting = named.distinctBy { shell -> shell.program }.filter { shell -> isShell(shell) }
        val real = fitting.associateWith { shell -> files.realOf(shell.program) }
        val single = fitting.distinctBy { shell -> real[shell] }
        val first = single.take(1)
        return first + single.drop(1).sortedBy { shell -> shell.kind.ordinal }
    }

    private suspend fun isShell(shell: Shell): Boolean =
        ShellKind.nameOf(shell.program) !in NO_SHELLS && files.isProgram(shell.program)

    private companion object {
        val NO_SHELLS: Set<String> = setOf("git-shell", "nologin", "false", "true", "sync", "tmux", "screen", "rbash")
    }
}
