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

package com.davils.kiro.ui.core.accessibility.internal

import androidx.compose.ui.node.ModifierNodeElement
import androidx.compose.ui.platform.InspectorInfo

internal data class PaneElement(
    val title: String?,
    val description: String?,
    val isModal: Boolean,
) : ModifierNodeElement<PaneNode>() {
    override fun create(): PaneNode = PaneNode(this)

    override fun update(node: PaneNode) {
        node.follow(this)
    }

    override fun InspectorInfo.inspectableProperties() {
        name = "pane"
        properties["title"] = title
        properties["isModal"] = isModal
    }
}
