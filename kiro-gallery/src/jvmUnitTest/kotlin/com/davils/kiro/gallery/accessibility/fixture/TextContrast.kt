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

package com.davils.kiro.gallery.accessibility.fixture

import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PixelMap
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getAllSemanticsNodes
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.text.TextLayoutResult
import java.util.Locale

private const val GLARE: Float = 0.05f

private const val NORMAL: Float = 4.5f

private const val LARGE: Float = 3f

private const val LARGE_FROM: Float = 24f

private const val CLIPPED: Float = 2f

internal class TextContrast(private val pixels: PixelMap) {
    fun weakTextsOf(root: SemanticsNode): List<String> {
        val owner = root.root?.semanticsOwner
        val nodes = owner?.getAllSemanticsNodes(mergingEnabled = false).orEmpty()
        return nodes.filterNot(::isLeftOut).mapNotNull(::weaknessOf)
    }

    private fun isLeftOut(node: SemanticsNode): Boolean {
        val isDisabled = generateSequence(node, SemanticsNode::parent).any { parent ->
            SemanticsProperties.Disabled in parent.config
        }
        val bounds = node.boundsInRoot
        val isClipped = bounds.height + CLIPPED < node.size.height || bounds.width + CLIPPED < node.size.width
        return isDisabled || isClipped || bounds.isEmpty || bounds.bottom > pixels.height || bounds.right > pixels.width
    }

    private fun weaknessOf(node: SemanticsNode): String? {
        val layout = layoutOf(node)?.takeIf { found -> found.layoutInput.text.isNotBlank() } ?: return null
        val text = layout.layoutInput.text.text
        val colors = colorsIn(node.boundsInRoot)
        val back = colors.maxBy { entry -> entry.value }.key
        val contrast = colors.keys.maxOf { front -> contrastOf(front, back) }
        val least = LARGE.takeIf { layout.layoutInput.style.fontSize.value >= LARGE_FROM } ?: NORMAL
        val shown = "%.2f".format(Locale.ROOT, contrast)
        return "\"$text\" has a contrast of $shown".takeIf { contrast < least }
    }

    private fun colorsIn(bounds: Rect): Map<Color, Int> {
        val rows = bounds.top.toInt().coerceAtLeast(0) until bounds.bottom.toInt()
        val columns = bounds.left.toInt().coerceAtLeast(0) until bounds.right.toInt()
        val found = HashMap<Color, Int>()
        rows.forEach { y -> columns.forEach { x -> found.merge(pixels[x, y], 1, Int::plus) } }
        return found
    }
}

private fun layoutOf(node: SemanticsNode): TextLayoutResult? {
    val found = mutableListOf<TextLayoutResult>()
    val read = node.config.getOrNull(SemanticsActions.GetTextLayoutResult)?.action
    val _ = read?.invoke(found)
    return found.firstOrNull()
}

private fun contrastOf(front: Color, back: Color): Float {
    val lights = listOf(front, back).map { color -> color.luminance() + GLARE }
    return lights.max() / lights.min()
}
