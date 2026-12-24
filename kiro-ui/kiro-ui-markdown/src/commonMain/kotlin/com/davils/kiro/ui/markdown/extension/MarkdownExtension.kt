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

import com.davils.kiro.ui.markdown.document.DocumentTransform

/**
 * What an application adds to Markdown: syntax of its own, changes to the document and views for its blocks and texts.
 * Make one with [markdownExtension].
 *
 * @property name the name of the extension, for its description.
 * @property blocks reads its blocks.
 * @property inlines reads its parts of a text.
 * @property transforms changes the document.
 * @property blockViews draws blocks.
 * @property inlineViews draws parts of a text.
 * @since 1.0.0
 */
public class MarkdownExtension internal constructor(
    public val name: String,
    internal val blocks: List<BlockSyntax>,
    internal val inlines: List<InlineSyntax>,
    internal val transforms: List<DocumentTransform>,
    internal val blockViews: List<BlockView>,
    internal val inlineViews: List<InlineView>,
) {
    override fun toString(): String = "MarkdownExtension(name=$name)"
}
