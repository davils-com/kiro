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

package com.davils.kiro.platform.web.drive.internal

import com.davils.kiro.platform.web.address.WebOrigin

internal object ScriptText {
    const val LONGEST_ANSWER: Int = 1_048_576

    private const val PLACE: String = "location.protocol + '//' + location.host"

    const val NAME: String = "__kiroPlace"

    const val HERE: String = "(globalThis.origin === 'null' ? '' : $PLACE)"

    private const val RADIX: Int = 16
    private const val DIGITS: Int = 4

    fun quoted(text: String): String {
        val letters = text.asIterable().joinToString("") { letter ->
            letter.toString().takeIf { isPlain(letter) } ?: escaped(letter)
        }
        return "\"$letters\""
    }

    fun guarded(script: String, origin: String): String {
        val place = PLACE.takeIf { origin == WebOrigin.Text.toString() } ?: "globalThis.$NAME"
        return "if ($place !== ${quoted(origin)}) throw 'This is another page';\n$script"
    }

    fun answered(script: String, origin: WebOrigin): String {
        val body = listOf(
            "const result = await (async () => {",
            script,
            "})();",
            "const text = '' + (JSON.stringify(result) ?? 'null');",
            "if (text.length > $LONGEST_ANSWER) throw 'The answer is too long';",
            "return text;",
        ).joinToString("\n")
        return guarded(script = body, origin = origin.toString())
    }

    private fun isPlain(letter: Char): Boolean = letter in ' '..'~' && letter != '"' && letter != '\\' && letter != '<'

    private fun escaped(letter: Char): String {
        val code = letter.code.toString(RADIX)
        return "\\u${code.padStart(length = DIGITS, padChar = '0')}"
    }
}
