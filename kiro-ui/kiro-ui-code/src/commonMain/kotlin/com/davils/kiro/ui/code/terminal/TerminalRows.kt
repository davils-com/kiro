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

package com.davils.kiro.ui.code.terminal

internal class TerminalRows(private val length: Int) {
    private var lines: List<String> = emptyList()
    private var parts: List<List<TerminalRow>> = emptyList()

    fun of(next: List<String>): List<TerminalRow> {
        val shown = next.toList()
        val known = lines
        parts = shown.mapIndexed { index, line ->
            parts.getOrNull(index)?.takeIf { known[index] == line } ?: terminalRowsOf(line = line, length = length)
        }
        lines = shown
        return parts.flatten()
    }
}
