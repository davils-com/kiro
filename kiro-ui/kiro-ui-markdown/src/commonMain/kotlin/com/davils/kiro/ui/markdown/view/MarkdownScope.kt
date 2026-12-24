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

package com.davils.kiro.ui.markdown.view

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.ui.Modifier
import com.davils.kiro.ui.markdown.document.MarkdownBlock
import com.davils.kiro.ui.markdown.document.MarkdownDocument
import com.davils.kiro.ui.markdown.document.MarkdownInline

/**
 * What the views of an extension draw with, so that they look like the document around them.
 *
 * @since 1.0.0
 */
@Stable
public interface MarkdownScope {
    /**
     * The document that is shown.
     *
     * @since 1.0.0
     */
    public val document: MarkdownDocument

    /**
     * How the document looks.
     *
     * @since 1.0.0
     */
    public val style: MarkdownStyle

    /**
     * Draws blocks below each other, such as the ones inside a block of an extension.
     *
     * @param blocks the blocks.
     * @param modifier the modifier of the column that holds them.
     * @since 1.0.0
     */
    @Composable
    public fun Blocks(blocks: List<MarkdownBlock>, modifier: Modifier = Modifier)

    /**
     * Draws a text with its styles and links.
     *
     * @param content the parts of the text.
     * @param modifier the modifier of the text.
     * @since 1.0.0
     */
    @Composable
    public fun Inlines(content: List<MarkdownInline>, modifier: Modifier = Modifier)
}
