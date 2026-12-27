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

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.RowScope
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection

@Composable
internal fun TreeList(
    nodes: List<TreeNode>,
    state: TreeState,
    look: TreeLook,
    handler: TreeHandler,
    focus: TreeFocus,
    modifier: Modifier,
    item: @Composable RowScope.(row: TreeRow) -> Unit,
) {
    val rows by remember(nodes, state) { derivedStateOf { TreeRows(nodes = nodes, expanded = state.expanded) } }
    val stop = rows.tabStop(focused = focus.focused, selected = state.selected)
    val isRtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    val keys = TreeKeyHandler(rows = rows, state = state, focus = focus, handler = handler, isRtl = isRtl)
    SideEffect { focus.settle() }
    Column(modifier = modifier) {
        rows.rows.forEach { row ->
            key(row.id) {
                val actions = TreeItemActions(
                    requester = focus.requesters.requesterOf(row.id),
                    canFocus = { focus.canFocus(id = row.id, stop = stop) },
                    onFocused = { focus.focused = row.id },
                    onKey = { event -> keys.handle(event = event, row = row) },
                    onClick = {
                        focus.move(row.id)
                        handler.click(row)
                    },
                    onToggle = { state.toggle(row.id) },
                )
                TreeItem(
                    row = row,
                    look = look,
                    isSelected = handler.isSelected(row),
                    stateText = handler.stateOf(row),
                    toggleState = handler.toggleStateOf(row),
                    actions = actions,
                ) { item(row) }
                if (row.isLoading) TreeLoading(row = row, look = look)
            }
        }
    }
}
