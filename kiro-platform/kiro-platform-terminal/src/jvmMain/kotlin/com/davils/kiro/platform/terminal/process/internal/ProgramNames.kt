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

package com.davils.kiro.platform.terminal.process.internal

import com.davils.kiro.platform.terminal.process.host.internal.HostPaths
import kotlin.jvm.optionals.getOrNull

internal object ProgramNames {
    fun of(process: Int): String {
        val found = ProcessHandle.of(process.toLong()).getOrNull()
        return found?.let(::nameOf).orEmpty()
    }

    fun belowOf(process: Long): String? {
        val found = ProcessHandle.of(process).getOrNull() ?: return null
        val children = found.children().toList()
        val last = children.lastOrNull { child -> child.isAlive }
        return last?.let(::nameOf)
    }

    private fun nameOf(process: ProcessHandle): String {
        val program = process.info().command()
        return HostPaths.nameOf(program.getOrNull().orEmpty())
    }
}
