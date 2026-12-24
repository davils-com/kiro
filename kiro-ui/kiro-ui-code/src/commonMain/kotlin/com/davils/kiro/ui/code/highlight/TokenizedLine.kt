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

package com.davils.kiro.ui.code.highlight

import com.davils.kore.core.collection.immutableList

/**
 * The parts of a line of code and what the line leaves open.
 *
 * @param tokens the parts, in the order of the line; what lies between them is plain.
 * @property state what the next line continues.
 * @since 1.0.0
 */
public class TokenizedLine(tokens: List<CodeToken>, public val state: LineState = LineState.Start) {
    /**
     * The parts, in the order of the line.
     *
     * @since 1.0.0
     */
    public val tokens: List<CodeToken> = tokens.immutableList()

    override fun equals(other: Any?): Boolean = other is TokenizedLine && tokens == other.tokens && state == other.state

    override fun hashCode(): Int = listOf(tokens, state).hashCode()

    override fun toString(): String = "TokenizedLine(tokens=$tokens, state=${state.value})"
}
