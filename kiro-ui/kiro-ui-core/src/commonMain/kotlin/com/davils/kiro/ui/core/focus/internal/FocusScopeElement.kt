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
import com.davils.kiro.ui.core.focus.FocusScopeState

internal class FocusScopeElement(
    private val state: FocusScopeState,
    private val isEnabled: Boolean,
    private val isEntered: Boolean,
) : ModifierNodeElement<FocusScopeNode>() {
    override fun create(): FocusScopeNode = FocusScopeNode(state = state, isEnabled = isEnabled, isEntered = isEntered)

    override fun update(node: FocusScopeNode) {
        node.update(state = state, isEnabled = isEnabled)
    }

    override fun InspectorInfo.inspectableProperties() {
        name = "focusScope"
        properties["state"] = state
        properties["isEnabled"] = isEnabled
        properties["isEntered"] = isEntered
    }

    override fun equals(other: Any?): Boolean = other is FocusScopeElement &&
        other.state === state &&
        other.isEnabled == isEnabled &&
        other.isEntered == isEntered

    override fun hashCode(): Int = listOf(state, isEnabled, isEntered).hashCode()
}
