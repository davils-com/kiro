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
import com.davils.kore.core.collection.immutableList

/**
 * A footnote that a document refers to.
 *
 * @property label the label, as [MarkdownInline.FootnoteReference] names it.
 * @param blocks the blocks of the footnote.
 * @property range where the footnote stands in the source.
 * @since 1.0.0
 */
@Immutable
public class Footnote(public val label: String, blocks: List<MarkdownBlock>, public val range: SourceRange) {
    /**
     * The blocks of the footnote.
     *
     * @since 1.0.0
     */
    public val blocks: List<MarkdownBlock> = blocks.immutableList()

    override fun equals(other: Any?): Boolean = other is Footnote && (this === other || values() == other.values())

    override fun hashCode(): Int = values().hashCode()

    override fun toString(): String = "Footnote(label=$label, blocks=$blocks)"

    private fun values(): List<Any?> = listOf(label, blocks, range)
}
