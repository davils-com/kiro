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

package com.davils.kiro.application.addon.shortcut.dispatch.internal

import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.snapshots.SnapshotStateList
import com.davils.kiro.application.addon.shortcut.action.ShortcutAction
import com.davils.kiro.application.addon.shortcut.action.ShortcutContext
import com.davils.kiro.ui.core.focus.FocusScopeState

internal class ShortcutLevel(
    val context: ShortcutContext?,
    val parent: ShortcutLevel?,
    val layer: Any,
    val focus: FocusScopeState,
) {
    private val handlers: SnapshotStateList<LevelHandler> = mutableStateListOf()
    private val children: SnapshotStateList<ShortcutLevel> = mutableStateListOf()

    val isHost: Boolean get() = parent == null

    val isLayerRoot: Boolean get() = parent?.layer !== layer

    val path: List<ShortcutLevel>
        get() {
            val levels = generateSequence(this) { level -> level.parent }
            return levels.toList()
        }

    val host: ShortcutLevel get() = path.last()

    val layerPath: List<ShortcutLevel> get() = path.filter { level -> level.layer === layer }

    fun open() {
        parent?.let { outer -> outer.children += this }
    }

    fun close() {
        parent?.let { outer -> outer.children -= this }
    }

    fun add(handler: LevelHandler) {
        handlers += handler
    }

    fun remove(handler: LevelHandler) {
        handlers -= handler
    }

    fun handlerOf(action: ShortcutAction): LevelHandler? =
        handlers.lastOrNull { handler -> handler.action.id == action.id && handler.isActive }

    fun focused(): ShortcutLevel {
        val inner = children.lastOrNull { child -> child.focus.hasFocus } ?: return this
        return inner.focused()
    }

    override fun toString(): String = "ShortcutLevel(${context?.id.orEmpty()}, handlers=${handlers.size})"
}
