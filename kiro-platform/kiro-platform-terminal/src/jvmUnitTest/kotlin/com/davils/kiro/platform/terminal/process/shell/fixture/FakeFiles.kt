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

package com.davils.kiro.platform.terminal.process.shell.fixture

import com.davils.kiro.platform.terminal.process.host.HostFiles

internal class FakeFiles(
    private val programs: Set<String>,
    private val texts: Map<String, String> = emptyMap(),
    private val links: Map<String, String> = emptyMap(),
) : HostFiles {
    override suspend fun text(path: String): String? = texts[path]

    override suspend fun isProgram(path: String): Boolean = path in programs

    override suspend fun isFile(path: String): Boolean = path in programs || path in texts

    override suspend fun isFolder(path: String): Boolean = programs.any { program -> program.startsWith("$path/") }

    override suspend fun realOf(path: String): String = links[path] ?: path

    override suspend fun close(): Unit = Unit
}
