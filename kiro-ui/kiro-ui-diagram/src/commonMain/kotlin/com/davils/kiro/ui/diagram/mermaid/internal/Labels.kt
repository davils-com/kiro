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

package com.davils.kiro.ui.diagram.mermaid.internal

private const val LONGEST_ENTITY: Int = 8
private const val LAST_CODE: Int = 0xFFFF

internal object Labels {
    private val Entities: Map<String, String> =
        mapOf("quot" to "\"", "amp" to "&", "lt" to "<", "gt" to ">", "nbsp" to " ", "colon" to ":", "semi" to ";")
    private val Breaks: List<String> = listOf("<br/>", "<br />", "<br>", "\\n")

    fun clean(raw: String): String {
        val text = raw.trim().removeSurrounding("\"")
        val plain = text.trim().removeSurrounding("`")
        val broken = Breaks.fold(plain) { shown, mark -> shown.replace(oldValue = mark, newValue = "\n") }
        return decoded(broken).trim()
    }

    private fun decoded(text: String): String = buildString {
        var index = 0
        while (index < text.length) {
            val end = text.indexOf(char = ';', startIndex = index).takeIf { text[index] == '#' } ?: -1
            val name = nameOf(text = text, start = index + 1, end = end)
            val sign = name?.let(::signOf)
            append(sign ?: text[index])
            val last = end.takeIf { sign != null } ?: index
            index = last + 1
        }
    }

    private fun nameOf(text: String, start: Int, end: Int): String? {
        val isName = end in start..start + LONGEST_ENTITY
        return text.takeIf { isName }?.substring(startIndex = start, endIndex = end)
    }

    private fun signOf(name: String): String? {
        val code = name.toIntOrNull()?.takeIf { code -> code in 1..LAST_CODE }
        return Entities[name] ?: code?.let { found -> Char(found).toString() }
    }
}
