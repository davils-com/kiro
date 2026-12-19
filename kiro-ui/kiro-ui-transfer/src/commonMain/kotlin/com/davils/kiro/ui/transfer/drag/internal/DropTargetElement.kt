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

package com.davils.kiro.ui.transfer.drag.internal

import androidx.compose.ui.node.ModifierNodeElement
import androidx.compose.ui.platform.InspectorInfo

internal data class DropTargetElement(private val spec: DropSpec) : ModifierNodeElement<DropTargetNode>() {
    override fun create(): DropTargetNode = DropTargetNode(spec)

    override fun update(node: DropTargetNode) {
        node.follow(spec)
    }

    override fun InspectorInfo.inspectableProperties() {
        name = "dropTarget"
        properties["accepts"] = spec.filter
        properties["isEnabled"] = spec.isEnabled
    }
}
