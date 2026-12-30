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
package com.davils.kiro.ui.components.docking.fixture

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.components.docking.DockArea
import com.davils.kiro.ui.components.docking.DockItem
import com.davils.kiro.ui.components.docking.DockState
import com.davils.kiro.ui.components.docking.layout.DockLayout
import com.davils.kiro.ui.components.docking.rememberDockState
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.icons.lucide.Box
import com.davils.kiro.ui.icons.lucide.Lucide

internal const val EMPTY: String = "Nothing open"

internal class DockHost(initial: DockLayout, private val isDetachable: Boolean = true) {
    var layout: DockLayout by mutableStateOf(initial)
    var lingering: Set<Int> by mutableStateOf(emptySet())
    val asked: MutableList<String> = mutableListOf()
    var state: DockState? = null
        private set

    var item: @Composable (view: String) -> DockItem = { view ->
        DockItem(title = view, icon = Lucide.Box) { Counter(view) }
    }

    @Composable
    fun Main(modifier: Modifier = Modifier) {
        val found = rememberDockState(
            onChange = { change -> layout = change(layout) },
            isDetachable = isDetachable,
            onClose = { views ->
                asked += views
                layout = views.fold(layout) { rest, view -> rest.close(view) }
            },
        )
        state = found
        Row(modifier = modifier.fillMaxSize()) {
            Box(modifier = Modifier.weight(1f)) {
                DockArea(layout = layout, state = found, empty = { Text(EMPTY) }, item = item)
            }
            val open = layout.windows.map { window -> window.id }
            (open + (lingering - open.toSet())).forEach { window ->
                key(window) {
                    Box(modifier = Modifier.width(300.dp)) {
                        DockArea(layout = layout, state = found, window = window, item = item)
                    }
                }
            }
        }
    }

    @Composable
    fun Small(width: Int, height: Int) {
        Main(modifier = Modifier.size(width = width.dp, height = height.dp))
    }
}
