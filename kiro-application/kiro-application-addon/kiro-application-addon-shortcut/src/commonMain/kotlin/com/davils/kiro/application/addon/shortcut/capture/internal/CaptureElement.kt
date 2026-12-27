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

package com.davils.kiro.application.addon.shortcut.capture.internal

import androidx.compose.ui.node.ModifierNodeElement
import androidx.compose.ui.platform.InspectorInfo
import com.davils.kiro.application.addon.shortcut.capture.ShortcutCapture
import com.davils.kiro.application.addon.shortcut.key.KeyPlatform

internal class CaptureElement(private val capture: ShortcutCapture, private val platform: KeyPlatform) :
    ModifierNodeElement<CaptureNode>() {
    override fun create(): CaptureNode = CaptureNode(capture = capture, platform = platform)

    override fun update(node: CaptureNode) {
        node.follow(capture = capture, platform = platform)
    }

    override fun InspectorInfo.inspectableProperties() {
        name = "shortcutCapture"
    }

    override fun equals(other: Any?): Boolean =
        other is CaptureElement && other.capture === capture && other.platform == platform

    override fun hashCode(): Int = listOf(capture, platform).hashCode()
}
