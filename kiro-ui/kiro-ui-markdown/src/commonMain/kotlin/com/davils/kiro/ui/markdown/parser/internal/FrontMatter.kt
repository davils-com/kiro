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

package com.davils.kiro.ui.markdown.parser.internal

private const val MARK: String = "---"
private const val LONGEST: Int = 20_000

internal class FrontMatter(val text: String?, val end: Int, val isPending: Boolean) {
    companion object {
        fun unread(isPossible: Boolean): FrontMatter = FrontMatter(text = null, end = 0, isPending = isPossible)

        fun of(source: CharSequence): FrontMatter {
            val start = source.take(LONGEST).toString()
            val cut = 1.takeIf { source.length > LONGEST } ?: 0
            val lines = start.lines().dropLast(cut)
            val isOpen = lines.firstOrNull()?.trimEnd() == MARK
            val close = lines.drop(1).indexOfFirst { line -> line.trimEnd() == MARK || line.trimEnd() == "..." }
            if (!isOpen || close < 0) return unread(isPendingIn(start))
            val head = lines.take(close + 2)
            val text = head.drop(1).dropLast(1)
            return FrontMatter(
                text = text.joinToString("\n"),
                end = endOf(source, head.size),
                isPending = head.size == lines.size,
            )
        }

        private fun isPendingIn(start: String): Boolean {
            val first = start.lineSequence().first()
            return start.length < LONGEST && (MARK.startsWith(start) || first.trimEnd() == MARK)
        }

        private fun endOf(source: CharSequence, count: Int): Int {
            var end = 0
            repeat(count) {
                while (end < source.length && source[end] != '\n' && source[end] != '\r') end += 1
                end += 2.takeIf { source.startsWith(prefix = "\r\n", startIndex = end) } ?: 1
            }
            return end.coerceAtMost(source.length)
        }
    }
}
