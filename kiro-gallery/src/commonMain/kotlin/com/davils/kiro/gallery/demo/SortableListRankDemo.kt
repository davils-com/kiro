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

package com.davils.kiro.gallery.demo

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.components.sortablelist.SortableList
import com.davils.kiro.ui.components.sortablelist.moved
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.icons.Icon
import com.davils.kiro.ui.icons.lucide.ArrowUpDown
import com.davils.kiro.ui.icons.lucide.Lucide

@Composable
internal fun SortableListRankDemo() {
    var goals by remember { mutableStateOf(listOf("Faster search", "Offline mode", "Shared boards", "Dark charts")) }
    SortableList(
        onMove = { from, to -> goals = goals.moved(from = from, to = to) },
        modifier = Modifier.width(320.dp),
        handle = { Icon(icon = Lucide.ArrowUpDown, contentDescription = null) },
    ) {
        goals.forEachIndexed { index, goal ->
            item(key = goal, label = goal, enabled = goal != "Dark charts") {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(text = "${index + 1}.", color = Theme.current.colors.content.subtle)
                    Text(goal)
                }
            }
        }
    }
}
