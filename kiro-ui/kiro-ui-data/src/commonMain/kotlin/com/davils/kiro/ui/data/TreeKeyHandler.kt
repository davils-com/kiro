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

package com.davils.kiro.ui.data

import androidx.compose.ui.input.key.KeyEvent
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.type

internal class TreeKeyHandler(
    private val rows: TreeRows,
    private val state: TreeState,
    private val focus: TreeFocus,
    private val handler: TreeHandler,
    private val isRtl: Boolean,
) {
    fun handle(event: KeyEvent, row: TreeRow): Boolean {
        val isActive = event.type == KeyEventType.KeyDown && !handler.isEditing(row)
        val key = treeKeyOf(event = event, isRtl = isRtl)?.takeIf { isActive }
        val command = key?.let { found -> rows.command(key = found, id = row.id) }
        val char = typedOf(event)?.takeIf { isActive && command == null }
        val target = char?.let { typed -> rows.typeahead(id = row.id, char = typed) }
        target?.let(focus::move)
        return command?.let(::run) ?: (target != null)
    }

    private fun run(command: TreeCommand): Boolean {
        when (command) {
            is TreeCommand.Focus -> {
                focus.move(command.id)
            }

            is TreeCommand.Expand -> {
                state.expanded += command.id
            }

            is TreeCommand.Collapse -> {
                state.expanded -= command.id
            }

            is TreeCommand.Activate, is TreeCommand.Toggle, is TreeCommand.Rename, is TreeCommand.All -> {
                return handler.run(command = command, rows = rows)
            }
        }
        return true
    }
}
