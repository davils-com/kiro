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

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.text.InlineTextContent
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.isSpecified
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.text.Placeholder
import androidx.compose.ui.text.PlaceholderVerticalAlign
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.em
import com.davils.kiro.ui.components.primitive.linkedtext.LinkedText
import com.davils.kiro.ui.core.content.LocalContentColor
import com.davils.kiro.ui.core.content.LocalTextStyle
import com.davils.kiro.ui.markdown.document.MarkdownInline
import com.davils.kiro.ui.markdown.document.flat
import com.davils.kiro.ui.markdown.extension.InlineDrawing
import com.davils.kiro.ui.markdown.texts.MarkdownTexts
import com.davils.kiro.ui.markdown.theme

private const val IMAGE_HEIGHT: Float = 1.2f
private const val WIDEST: Float = 20f

@Composable
internal fun InlineText(rendering: Rendering, content: List<MarkdownInline>, modifier: Modifier = Modifier) {
    val drawings = drawingsOf(rendering = rendering, content = content)
    val formats = theme.formats
    val numbers = rendering.numbers
    val writer = remember(rendering, content, drawings, numbers, formats) {
        InlineWriter(rendering = rendering, drawings = drawings, numbers = numbers) { number ->
            MarkdownTexts.footnote.reference(number.toLong()).text(formats)
        }.apply { write(content) }
    }
    val textStyle = LocalTextStyle.current
    val style = textStyle.copy(color = LocalContentColor.current)
    val shape = rendering.style.prose.linkShape
    val pieces = remember(writer) { inlinePiecesOf(writer) }
    val boxes = remember(writer) { writer.boxes }
    pieces.singleOrNull()?.let { piece ->
        PieceText(piece = piece, style = style, linkShape = shape, boxes = boxes, modifier = modifier)
        return
    }
    Column(modifier = modifier) {
        pieces.forEach { piece -> PieceText(piece = piece, style = style, linkShape = shape, boxes = boxes) }
    }
}

@Composable
private fun PieceText(
    piece: InlinePiece,
    style: TextStyle,
    linkShape: Shape,
    boxes: Map<String, InlineTextContent>,
    modifier: Modifier = Modifier,
) {
    LinkedText(
        text = piece.text,
        links = piece.links,
        style = style,
        linkShape = linkShape,
        modifier = modifier,
        inlineContent = boxes,
    )
}

@Composable
private fun drawingsOf(rendering: Rendering, content: List<MarkdownInline>): Map<Int, InlineDrawing> {
    val drawn = remember(rendering, content) {
        val parts = flat(content)
        parts.mapIndexedNotNull { place, inline -> partOf(rendering = rendering, inline = inline, place = place) }
    }
    val found = mutableMapOf<Int, InlineDrawing>()
    drawn.forEach { part ->
        key(part.place) {
            val drawing = part.view?.invoke(rendering) ?: part.image?.let { shown -> imageDrawing(rendering, shown) }
            if (drawing != null) found[part.place] = drawing
        }
    }
    return found
}

private fun partOf(rendering: Rendering, inline: MarkdownInline, place: Int): DrawnPart? {
    val view = rendering.viewOf(inline)
    val image = (inline as? MarkdownInline.Image)?.takeIf { view == null }
    return DrawnPart(place = place, image = image, view = view).takeIf { view != null || image != null }
}

@Composable
private fun imageDrawing(rendering: Rendering, image: MarkdownInline.Image): InlineDrawing? {
    val painter = rendering.images.imageOf(image)
    val ratio = painter?.ratio
    if (painter == null || ratio == null) return null
    return remember(painter, image) {
        val placeholder = Placeholder(
            width = (IMAGE_HEIGHT * ratio).coerceAtMost(WIDEST).em,
            height = IMAGE_HEIGHT.em,
            placeholderVerticalAlign = PlaceholderVerticalAlign.TextCenter,
        )
        InlineDrawing.Box(placeholder = placeholder, description = image.description) {
            Image(painter = painter, contentDescription = null, modifier = Modifier.fillMaxSize())
        }
    }
}

internal val Painter.ratio: Float?
    get() {
        val size = intrinsicSize.takeIf { size -> size.isSpecified && !size.isEmpty() }
        return size?.let { known -> known.width / known.height }
    }
