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

package com.davils.kiro.ui.code.highlight.internal

import com.davils.kiro.ui.code.highlight.LineState

private const val SEPARATOR: Char = ':'

internal class OpenRegion(val index: Int, val depth: Int) {
    fun toState(): LineState = LineState("$index$SEPARATOR$depth")

    companion object {
        fun of(state: LineState, grammar: Grammar): OpenRegion? {
            val index = state.value.substringBefore(SEPARATOR).toIntOrNull()
            val depth = state.value.substringAfter(delimiter = SEPARATOR, missingDelimiterValue = "").toIntOrNull()
            val isKnown = index in grammar.regions.indices && depth != null && depth > 0
            if (index == null || depth == null || !isKnown) return null
            return OpenRegion(index = index, depth = depth)
        }
    }
}
