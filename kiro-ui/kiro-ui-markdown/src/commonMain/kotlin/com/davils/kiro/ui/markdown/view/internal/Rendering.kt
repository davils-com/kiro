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

package com.davils.kiro.ui.markdown.view.internal

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import com.davils.kiro.ui.markdown.document.MarkdownBlock
import com.davils.kiro.ui.markdown.document.MarkdownDocument
import com.davils.kiro.ui.markdown.document.MarkdownInline
import com.davils.kiro.ui.markdown.extension.InlineDrawing
import com.davils.kiro.ui.markdown.internal.NameMap
import com.davils.kiro.ui.markdown.view.ImageSource
import com.davils.kiro.ui.markdown.view.MarkdownScope
import com.davils.kiro.ui.markdown.view.MarkdownState
import com.davils.kiro.ui.markdown.view.MarkdownStyle
import com.davils.kore.core.failure.isolated

@Stable
internal class Rendering(
    private val state: MarkdownState,
    override val style: MarkdownStyle,
    val images: ImageSource,
    val onTask: TaskChange?,
    private val follow: (String) -> (() -> Unit)?,
) : MarkdownScope {
    val anchors: Anchors get() = state.anchors

    override val document: MarkdownDocument get() = state.document

    private val extensions = state.parser.extensions
    private val blockViews = extensions.flatMap { extension -> extension.blockViews }
    private val inlineViews = extensions.flatMap { extension -> extension.inlineViews }
    private val entries by derivedStateOf { document.outline.groupBy { entry -> entry.heading.range.start } }

    val numbers: NameMap<Int> by derivedStateOf {
        NameMap<Int>().apply {
            document.footnotes.forEachIndexed { index, note -> set(name = note.label, value = index + 1) }
        }
    }

    fun viewOf(block: MarkdownBlock): (@Composable MarkdownScope.() -> Unit)? =
        blockViews.firstNotNullOfOrNull { view -> isolated { view.viewOf(block) }.getOrNull() }

    fun viewOf(inline: MarkdownInline): (@Composable MarkdownScope.() -> InlineDrawing)? =
        inlineViews.firstNotNullOfOrNull { view -> isolated { view.viewOf(inline) }.getOrNull() }

    fun idOf(heading: MarkdownBlock.Heading): String? {
        val near = entries[heading.range.start].orEmpty()
        val entry = near.firstOrNull { entry -> entry.heading === heading }
        return (entry ?: near.firstOrNull { other -> other.heading == heading })?.id
    }

    fun clickOf(destination: String): (() -> Unit)? = follow(destination)

    @Composable
    override fun Blocks(blocks: List<MarkdownBlock>, modifier: Modifier) {
        BlockColumn(rendering = this, blocks = blocks, gap = style.prose.blockGap, modifier = modifier)
    }

    @Composable
    override fun Inlines(content: List<MarkdownInline>, modifier: Modifier) {
        InlineText(rendering = this, content = content, modifier = modifier)
    }
}
