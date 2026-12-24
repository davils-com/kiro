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

package com.davils.kiro.ui.markdown.document

import androidx.compose.runtime.Immutable

/**
 * Where a part of a document stands in the text it was read from.
 *
 * @property start the index of its first character.
 * @property end the index after its last character.
 * @throws IllegalArgumentException if the range starts before the text or ends before it starts.
 * @since 1.0.0
 */
@Immutable
public class SourceRange(public val start: Int, public val end: Int) {
    init {
        require(start in 0..end) { "A range needs a start between 0 and its end." }
    }

    override fun equals(other: Any?): Boolean = other is SourceRange && start == other.start && end == other.end

    override fun hashCode(): Int = listOf(start, end).hashCode()

    override fun toString(): String = "SourceRange(start=$start, end=$end)"
}
