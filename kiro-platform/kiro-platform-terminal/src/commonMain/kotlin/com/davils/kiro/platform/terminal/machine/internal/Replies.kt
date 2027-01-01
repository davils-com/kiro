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

package com.davils.kiro.platform.terminal.machine.internal

private const val LIMIT: Int = 65_536

private const val ESCAPE: Char = '\u001B'

internal class Replies {
    private val text: StringBuilder = StringBuilder()

    fun sequence(form: ReplyForm, vararg numbers: Int) {
        val parts = form.text.split('#')
        val written = parts.withIndex().joinToString(separator = "") { [index, part] ->
            val number = numbers.getOrNull(index).takeIf { index < parts.lastIndex }
            "$part${number ?: ""}"
        }
        add(written)
    }

    fun raw(written: ReplyText) {
        add(written.text)
    }

    fun take(): String {
        val written = text.toString()
        text.clear()
        return written
    }

    private fun add(written: String) {
        if (text.length + written.length > LIMIT) return
        text.append(ESCAPE)
        text.append(written)
    }
}
