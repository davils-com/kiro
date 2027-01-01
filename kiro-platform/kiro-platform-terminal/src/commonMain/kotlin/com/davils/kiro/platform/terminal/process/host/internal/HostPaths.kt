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

package com.davils.kiro.platform.terminal.process.host.internal

private const val UP: String = ".."

internal object HostPaths {
    fun nameOf(path: String): String = path.substringAfterLast('/').substringAfterLast('\\')

    fun normal(path: String): String {
        val kept = ArrayDeque<String>()
        val parts = path.split('/').filterNot { part -> part.isEmpty() || part == "." }
        parts.forEach { part ->
            if (part == UP) kept.removeLastOrNull()
            if (part != UP) kept.addLast(part)
        }
        return kept.joinToString(prefix = "/", separator = "/")
    }
}
