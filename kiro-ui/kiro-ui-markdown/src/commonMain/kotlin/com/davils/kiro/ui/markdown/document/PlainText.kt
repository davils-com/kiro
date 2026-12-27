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

/**
 * Returns what a text says without its styles, as a screen reader reads it.
 *
 * @return the texts of the parts one after another; an image says its description and a line break is a space.
 * @since 1.0.0
 */
public fun List<MarkdownInline>.plainText(): String = buildString {
    val open = ArrayDeque(this@plainText)
    while (open.isNotEmpty()) {
        val inline = open.removeFirst()
        append(textOf(inline))
        open.addAll(index = 0, elements = childrenOf(inline))
    }
}

private fun textOf(inline: MarkdownInline): String = when (inline) {
    is MarkdownInline.Text -> inline.text
    is MarkdownInline.Code -> inline.text
    is MarkdownInline.Html -> inline.text
    is MarkdownInline.Image -> inline.description
    is MarkdownInline.Custom -> inline.source
    is MarkdownInline.LineBreak, is MarkdownInline.SoftBreak -> " "
    is MarkdownInline.FootnoteReference -> ""
    is MarkdownInline.Strong, is MarkdownInline.Emphasis -> ""
    is MarkdownInline.Strikethrough, is MarkdownInline.Link -> ""
}

internal fun childrenOf(inline: MarkdownInline): List<MarkdownInline> = when (inline) {
    is MarkdownInline.Strong -> inline.content
    is MarkdownInline.Emphasis -> inline.content
    is MarkdownInline.Strikethrough -> inline.content
    is MarkdownInline.Link -> inline.content
    is MarkdownInline.Text, is MarkdownInline.Code, is MarkdownInline.Html -> emptyList()
    is MarkdownInline.Image, is MarkdownInline.Custom -> emptyList()
    is MarkdownInline.LineBreak, is MarkdownInline.SoftBreak -> emptyList()
    is MarkdownInline.FootnoteReference -> emptyList()
}

internal fun flat(content: List<MarkdownInline>): List<MarkdownInline> = buildList { addFlat(content) }

private fun MutableList<MarkdownInline>.addFlat(content: List<MarkdownInline>) {
    content.forEach { inline ->
        add(inline)
        addFlat(childrenOf(inline))
    }
}
