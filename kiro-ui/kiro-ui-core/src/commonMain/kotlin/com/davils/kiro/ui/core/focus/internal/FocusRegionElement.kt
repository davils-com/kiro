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

package com.davils.kiro.ui.core.focus.internal

import androidx.compose.ui.node.ModifierNodeElement
import androidx.compose.ui.platform.InspectorInfo
import com.davils.kiro.ui.core.focus.FocusRegions
import com.davils.kiro.ui.core.focus.FocusScopeState

internal class FocusRegionElement(private val regions: FocusRegions, private val state: FocusScopeState) :
    ModifierNodeElement<FocusRegionNode>() {
    override fun create(): FocusRegionNode = FocusRegionNode(regions = regions, state = state)

    override fun update(node: FocusRegionNode) {
        node.update(regions = regions, state = state)
    }

    override fun InspectorInfo.inspectableProperties() {
        name = "focusRegion"
        properties["state"] = state
    }

    override fun equals(other: Any?): Boolean =
        other is FocusRegionElement && other.regions === regions && other.state === state

    override fun hashCode(): Int = listOf(regions, state).hashCode()
}
