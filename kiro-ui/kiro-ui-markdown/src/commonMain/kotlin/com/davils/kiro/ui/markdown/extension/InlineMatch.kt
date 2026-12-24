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

package com.davils.kiro.ui.markdown.extension

import com.davils.kiro.ui.markdown.document.MarkdownInline

/**
 * What an [InlineSyntax] read.
 *
 * @property inline the part of the text.
 * @property end the index after its last character.
 * @since 1.0.0
 */
public class InlineMatch(public val inline: MarkdownInline, public val end: Int) {
    override fun equals(other: Any?): Boolean = other is InlineMatch && inline == other.inline && end == other.end

    override fun hashCode(): Int = listOf(inline, end).hashCode()

    override fun toString(): String = "InlineMatch(inline=$inline, end=$end)"
}
