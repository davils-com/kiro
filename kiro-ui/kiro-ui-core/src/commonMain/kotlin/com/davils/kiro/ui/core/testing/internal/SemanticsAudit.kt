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

package com.davils.kiro.ui.core.testing.internal

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.node.RootForTest
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsConfiguration
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.SemanticsPropertyKey
import androidx.compose.ui.semantics.getAllSemanticsNodes
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.core.testing.AccessibilityFinding
import com.davils.kiro.ui.core.testing.AccessibilityRule

private const val ROUNDING: Float = 1f

private const val UNEVEN: Float = 0.2f

private val scrolling: List<SemanticsPropertyKey<*>> =
    listOf(SemanticsProperties.VerticalScrollAxisRange, SemanticsProperties.HorizontalScrollAxisRange)

internal class SemanticsAudit(private val root: RootForTest) {
    private val merged: List<SemanticsNode> = shown(isMerged = true)
    private val parts: List<SemanticsNode> = shown(isMerged = false)
    private val targets: List<SemanticsNode> = merged.filter { node -> node.isTarget() }
    private val smallest: Float = with(root.density) { SMALLEST.toPx() }

    fun findings(): List<AccessibilityFinding> {
        val broken = listOf(
            AccessibilityRule.NamedControl to targets.filter { node -> !node.isField() && !node.isNamed() },
            AccessibilityRule.KnownRole to targets.filter { node -> !node.isField() && !node.hasRole() },
            AccessibilityRule.LabelledField to targets.filter { node -> node.isField() && !node.isDescribed() },
            AccessibilityRule.TitledDialog to parts.filter { node -> node.isUntitledDialog() },
            AccessibilityRule.LargeTarget to targets.filter(::isCramped) + collapsed(),
            AccessibilityRule.UncutText to parts.filter { node -> node.isCut() },
        )
        return broken.flatMap { [rule, nodes] -> nodes.map { node -> findingOf(rule, node) } }
    }

    private fun shown(isMerged: Boolean): List<SemanticsNode> =
        present(isMerged).filterNot { node -> node.boundsInRoot.isEmpty }

    private fun present(isMerged: Boolean): List<SemanticsNode> {
        val nodes = root.semanticsOwner.getAllSemanticsNodes(mergingEnabled = isMerged)
        return nodes.filterNot { node -> node.isHidden() }
    }

    private fun collapsed(): List<SemanticsNode> =
        present(isMerged = true).filter { node -> node.isTarget() && node.isCollapsed() }

    private fun isCramped(node: SemanticsNode): Boolean {
        val bounds = node.boundsInRoot
        val isLarge = minOf(a = bounds.width, b = bounds.height) + ROUNDING >= smallest
        val isScrolledAway = node.isScrolled() && minOf(a = node.size.width, b = node.size.height) >= smallest
        if (isLarge || isScrolledAway) return false
        val space = spaceAround(bounds)
        return targets.any { other -> other.id != node.id && isNear(space = space, other = other) }
    }

    private fun isNear(space: Rect, other: SemanticsNode): Boolean {
        val bounds = other.boundsInRoot
        val isAround = bounds.contains(space.topLeft) && bounds.contains(space.bottomRight - Offset(1f, 1f))
        val isSmall = minOf(a = bounds.width, b = bounds.height) < smallest
        val reach = spaceAround(bounds).takeIf { isSmall } ?: bounds
        return !isAround && reach.deflate(ROUNDING).overlaps(space)
    }

    private fun spaceAround(bounds: Rect): Rect = Rect(center = bounds.center, radius = smallest / 2)

    private companion object {
        val SMALLEST = 24.dp
    }
}

private fun findingOf(rule: AccessibilityRule, node: SemanticsNode): AccessibilityFinding =
    AccessibilityFinding(rule = rule, element = node.named(), bounds = node.boundsInRoot)

private fun SemanticsNode.named(): String {
    val role = config.getOrNull(SemanticsProperties.Role)
    val parts = listOfNotNull(
        role?.let { found -> "$found" },
        config.getOrNull(SemanticsProperties.TestTag)?.let { tag -> "#$tag" },
        nameOf(config)?.let { name -> "\"$name\"" },
    )
    return parts.joinToString(separator = " ").ifEmpty { "an element" }
}

private fun nameOf(config: SemanticsConfiguration): String? {
    val described = config.getOrNull(SemanticsProperties.ContentDescription)
    val texts = config.getOrNull(SemanticsProperties.Text).orEmpty()
    val names = described ?: texts.map { text -> text.text }
    return names.joinToString(separator = " ").ifBlank { null }
}

private fun SemanticsNode.isNamed(): Boolean = nameOf(config) != null

private fun SemanticsNode.isDescribed(): Boolean {
    val described = config.getOrNull(SemanticsProperties.ContentDescription)
    return described.orEmpty().any(String::isNotBlank)
}

private fun SemanticsNode.isField(): Boolean =
    SemanticsActions.SetText in config || SemanticsProperties.EditableText in config

private fun SemanticsNode.hasRole(): Boolean =
    SemanticsProperties.Role in config || SemanticsProperties.ProgressBarRangeInfo in config

private fun SemanticsNode.isTarget(): Boolean {
    val actions = listOf(SemanticsActions.OnClick, SemanticsActions.SetText, SemanticsActions.SetProgress)
    return actions.any { action -> action in config } && SemanticsProperties.Disabled !in config
}

private fun SemanticsNode.isCollapsed(): Boolean = size.width == 0 || size.height == 0

private fun SemanticsNode.isHidden(): Boolean {
    val ancestors = generateSequence(this, SemanticsNode::parent)
    return ancestors.any { node -> SemanticsProperties.HideFromAccessibility in node.config }
}

private fun SemanticsNode.isUntitledDialog(): Boolean {
    val isDialog = SemanticsProperties.IsDialog in config
    return isDialog && !isDescribed() && config.getOrNull(SemanticsProperties.PaneTitle).isNullOrBlank()
}

private fun SemanticsNode.isCut(): Boolean {
    val isPlaceholder = generateSequence(parent, SemanticsNode::parent).any { node -> node.isField() }
    val layout = layout()?.takeUnless { isPlaceholder } ?: return false
    val isOverflowing = layout.didOverflowHeight && layout.isLosingText() && !isField()
    val isLow = layout.size.height > size.height + ROUNDING || isOverflowing
    val isCovered = !isScrolled() && boundsInRoot.height + ROUNDING < size.height
    return isLow || isCovered
}

private fun SemanticsNode.isScrolled(): Boolean {
    val ancestors = generateSequence(this, SemanticsNode::parent)
    return ancestors.any { node -> scrolling.any { key -> key in node.config } }
}

private fun TextLayoutResult.isLosingText(): Boolean {
    val line = multiParagraph.height / lineCount.coerceAtLeast(1)
    return multiParagraph.didExceedMaxLines || multiParagraph.height - size.height > line * UNEVEN
}

private fun SemanticsNode.layout(): TextLayoutResult? {
    val found = mutableListOf<TextLayoutResult>()
    val _ = config.getOrNull(SemanticsActions.GetTextLayoutResult)?.action?.invoke(found)
    return found.firstOrNull()
}
