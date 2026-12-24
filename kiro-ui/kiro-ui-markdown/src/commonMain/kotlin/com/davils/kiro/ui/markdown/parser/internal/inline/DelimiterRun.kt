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

package com.davils.kiro.ui.markdown.parser.internal.inline

internal class DelimiterRun(val mark: Char, val length: Int, val isOpening: Boolean, val isClosing: Boolean) {
    companion object {
        private const val LONGEST_STRIKE: Int = 2

        fun at(text: String, start: Int): DelimiterRun {
            val mark = text[start]
            var end = start
            while (end < text.length && text[end] == mark) end += 1
            val before = text.getOrNull(start - 1) ?: '\n'
            val behind = text.getOrNull(end) ?: '\n'
            val isLeft = isFlanking(near = behind, far = before)
            val isRight = isFlanking(near = before, far = behind)
            val isWord = mark == '_'
            val length = end - start
            val isValid = mark != Delimiter.STRIKE || length <= LONGEST_STRIKE
            return DelimiterRun(
                mark = mark,
                length = length,
                isOpening = isValid && isLeft && (!isWord || !isRight || isPunctuation(before)),
                isClosing = isValid && isRight && (!isWord || !isLeft || isPunctuation(behind)),
            )
        }

        private fun isFlanking(near: Char, far: Char): Boolean {
            val isOutside = far.isWhitespace() || isPunctuation(far)
            return !near.isWhitespace() && (!isPunctuation(near) || isOutside)
        }
    }
}
