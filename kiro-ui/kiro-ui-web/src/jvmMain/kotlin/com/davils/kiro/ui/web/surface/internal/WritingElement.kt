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

package com.davils.kiro.ui.web.surface.internal

import androidx.compose.ui.node.ModifierNodeElement
import androidx.compose.ui.platform.InspectorInfo
import com.davils.kiro.platform.web.view.PaintedView

internal class WritingElement(private val view: PaintedView, private val isWriting: Boolean) :
    ModifierNodeElement<WritingNode>() {
    override fun create(): WritingNode = WritingNode(view = view, isWriting = isWriting)

    override fun update(node: WritingNode) {
        node.follow(view = view, isWriting = isWriting)
    }

    override fun InspectorInfo.inspectableProperties() {
        name = "writing"
    }

    override fun equals(other: Any?): Boolean =
        other is WritingElement && view == other.view && isWriting == other.isWriting

    override fun hashCode(): Int = listOf(view, isWriting).hashCode()
}
