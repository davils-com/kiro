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

package com.davils.kiro.ui.effects.motionhighlight

import androidx.compose.ui.node.ModifierNodeElement
import androidx.compose.ui.platform.InspectorInfo

internal class HighlightItemElement(private val tracker: HighlightTracker, private val index: Int) :
    ModifierNodeElement<HighlightItemNode>() {
    override fun create(): HighlightItemNode = HighlightItemNode(tracker = tracker, index = index)

    override fun update(node: HighlightItemNode) {
        node.follow(tracker = tracker, index = index)
    }

    override fun InspectorInfo.inspectableProperties() {
        name = "highlightItem"
        properties["index"] = index
    }

    override fun equals(other: Any?): Boolean =
        other is HighlightItemElement && tracker === other.tracker && index == other.index

    override fun hashCode(): Int = listOf(tracker, index).hashCode()
}
