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

import androidx.compose.ui.input.key.KeyEvent
import androidx.compose.ui.node.ModifierNodeElement
import androidx.compose.ui.platform.InspectorInfo

internal class OwnKeyElement(private val onKey: (KeyEvent) -> Boolean) : ModifierNodeElement<OwnKeyNode>() {
    override fun create(): OwnKeyNode = OwnKeyNode(onKey)

    override fun update(node: OwnKeyNode) {
        node.update(onKey)
    }

    override fun InspectorInfo.inspectableProperties() {
        name = "onOwnKeyEvent"
    }

    override fun equals(other: Any?): Boolean = other is OwnKeyElement && other.onKey === onKey

    override fun hashCode(): Int = onKey.hashCode()
}
