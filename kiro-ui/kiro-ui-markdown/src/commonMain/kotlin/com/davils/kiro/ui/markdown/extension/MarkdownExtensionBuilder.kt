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
import com.davils.kore.core.annotation.DavilsDsl

/**
 * Describes a [MarkdownExtension] for [markdownExtension].
 *
 * @since 1.0.0
 */
@DavilsDsl
public class MarkdownExtensionBuilder internal constructor(private val name: String) {
    private val blocks = mutableListOf<BlockSyntax>()
    private val inlines = mutableListOf<InlineSyntax>()
    private val transforms = mutableListOf<DocumentTransform>()
    private val blockViews = mutableListOf<BlockView>()
    private val inlineViews = mutableListOf<InlineView>()

    /**
     * Reads blocks that Markdown does not know.
     *
     * @param syntax reads the blocks.
     * @since 1.0.0
     */
    public fun block(syntax: BlockSyntax) {
        blocks += syntax
    }

    /**
     * Reads parts of a text that Markdown does not know.
     *
     * @param syntax reads the parts.
     * @since 1.0.0
     */
    public fun inline(syntax: InlineSyntax) {
        inlines += syntax
    }

    /**
     * Changes each document before it is shown.
     *
     * @param change changes a document.
     * @since 1.0.0
     */
    public fun transform(change: DocumentTransform) {
        transforms += change
    }

    /**
     * Draws blocks, the ones of this extension as well as those of Markdown, such as code of one language.
     *
     * @param view draws the blocks it knows.
     * @since 1.0.0
     */
    public fun showBlock(view: BlockView) {
        blockViews += view
    }

    /**
     * Draws parts of a text, the ones of this extension as well as those of Markdown, such as a link to a person.
     *
     * @param view draws the parts it knows.
     * @since 1.0.0
     */
    public fun showInline(view: InlineView) {
        inlineViews += view
    }

    internal fun build(): MarkdownExtension = MarkdownExtension(
        name = name,
        blocks = blocks.toList(),
        inlines = inlines.toList(),
        transforms = transforms.toList(),
        blockViews = blockViews.toList(),
        inlineViews = inlineViews.toList(),
    )
}

/**
 * Describes what an application adds to Markdown.
 *
 * Make an extension once and keep it, such as in a top-level value: two extensions are the same only when they are the
 * same object, and a new one reads the text again.
 *
 * @param name the name of the extension, for its description.
 * @param describe names its syntax, its changes and its views.
 * @return the extension.
 * @since 1.0.0
 */
public fun markdownExtension(name: String, describe: MarkdownExtensionBuilder.() -> Unit): MarkdownExtension {
    val builder = MarkdownExtensionBuilder(name)
    builder.describe()
    return builder.build()
}
