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

package com.davils.kiro.ui.terminal.writing.internal

import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.node.ModifierNodeElement
import androidx.compose.ui.platform.InspectorInfo
import com.davils.kiro.ui.terminal.view.TerminalViewState

internal data class Writing(
    val state: TerminalViewState,
    val isActive: Boolean,
    val onText: (String) -> Unit,
    val caret: () -> Rect?,
) : ModifierNodeElement<WritingNode>() {
    override fun create(): WritingNode = WritingNode(this)

    override fun update(node: WritingNode) {
        node.follow(this)
    }

    override fun InspectorInfo.inspectableProperties() {
        name = "writing"
    }
}
