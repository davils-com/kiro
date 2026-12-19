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

package com.davils.kiro.translation.compiler.message

internal object MessageReader {
    fun read(text: String): MessageReading {
        val cursor = MessageCursor(text)
        val parsed = parsed(cursor)
        val problems = parsed?.let(DataModel::problemsOf) ?: listOfNotNull(cursor.problem)
        return MessageReading(message = parsed, problems = problems)
    }

    private fun parsed(cursor: MessageCursor): ParsedMessage? = try {
        MessageParser(cursor).parse()
    } catch (_: MessageException) {
        null
    }
}
