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
package com.davils.kiro.ui.components.docking.part

import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import com.davils.kiro.ui.components.docking.DockScene
import com.davils.kiro.ui.components.docking.group.DockGroupView
import com.davils.kiro.ui.components.docking.layout.DockGroup
import com.davils.kiro.ui.components.docking.layout.DockNode
import com.davils.kiro.ui.components.docking.layout.DockSplit

@Composable
internal fun DockNodeView(node: DockNode, scene: DockScene) {
    when (node) {
        is DockGroup -> key(node.id) { DockGroupView(group = node, scene = scene) }
        is DockSplit -> key(node.id) { DockSplitView(split = node, scene = scene) }
    }
}

@Composable
private fun DockSplitView(split: DockSplit, scene: DockScene) {
    val parts = split.parts.zip(split.sizes) { part, size -> SizedPart(value = part, key = part.id, size = size) }
    SizedParts(
        parts = parts,
        orientation = split.orientation,
        style = scene.style,
        onResize = { sizes -> scene.state.change { layout -> layout.resize(split = split.id, sizes = sizes) } },
    ) { part -> DockNodeView(node = part, scene = scene) }
}
