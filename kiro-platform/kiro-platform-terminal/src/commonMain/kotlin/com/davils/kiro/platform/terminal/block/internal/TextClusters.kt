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

package com.davils.kiro.platform.terminal.block.internal

import com.davils.kiro.platform.terminal.unicode.internal.CharacterTable
import com.davils.kiro.platform.terminal.unicode.internal.appendCode
import com.davils.kiro.platform.terminal.unicode.internal.codeAt
import com.davils.kiro.platform.terminal.unicode.internal.forEachCode

internal class TextClusters(private val isAmbiguousWide: Boolean) {
    fun of(text: String): List<Pair<String, Int>> {
        val found = mutableListOf<StringBuilder>()
        var last = 0
        var regions = 0
        text.forEachCode { _, code ->
            val isJoined = found.isNotEmpty() &&
                CharacterTable.isJoined(last = last, next = code, hasOpenRegion = regions == 1)
            val isShown = CharacterTable.kindOf(code) != CharacterTable.ZERO
            if (isJoined) found.last().appendCode(code)
            if (!isJoined && isShown) found += StringBuilder().appendCode(code)
            regions = (regions.takeIf { isJoined } ?: 0) + (1.takeIf { CharacterTable.isRegion(code) } ?: 0)
            last = code
        }
        return found.map { cluster -> cluster.toString() to widthOf(cluster) }
    }

    private fun widthOf(cluster: CharSequence): Int {
        val kind = CharacterTable.kindOf(cluster.codeAt(0))
        val isWidened = kind == CharacterTable.AMBIGUOUS && isAmbiguousWide
        val isEmoji = CharacterTable.EMOJI_LOOK.toChar() in cluster
        val isWide = kind == CharacterTable.WIDE || isWidened || isEmoji
        return 2.takeIf { isWide } ?: 1
    }
}
