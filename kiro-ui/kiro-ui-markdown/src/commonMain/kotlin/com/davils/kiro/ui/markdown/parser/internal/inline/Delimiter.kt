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

internal class Delimiter(
    val place: Int,
    val piece: Piece,
    val mark: Char,
    val length: Int,
    val isOpening: Boolean,
    val isClosing: Boolean,
    var previous: Delimiter?,
) {
    var next: Delimiter? = null
    var left: Int = length

    val key: Int get() {
        val thirds: Int = length % THREE
        val rest = length.takeIf { mark == STRIKE } ?: thirds
        val side = SIDE.takeIf { isOpening } ?: 0
        return mark.code * SPREAD + side + rest
    }

    fun opens(closer: Delimiter): Boolean {
        val isSum = (length + closer.length) % THREE == 0 && closer.length % THREE != 0
        val isOdd = isSum && (closer.isOpening || isClosing)
        val isPair = left == closer.left || mark != STRIKE
        return isOpening && mark == closer.mark && isPair && (!isOdd || mark == STRIKE)
    }

    companion object {
        const val STRIKE: Char = '~'
        private const val THREE: Int = 3
        private const val SIDE: Int = 8
        private const val SPREAD: Int = 16
    }
}
