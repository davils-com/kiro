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

@Composable
internal fun SortableListDemo() {
    var shelves by remember { mutableStateOf(listOf("Recently played", "Made for you", "New releases", "Podcasts")) }
    SortableList(
        onMove = { from, to -> shelves = shelves.moved(from = from, to = to) },
        modifier = Modifier.width(320.dp),
    ) {
        shelves.forEach { shelf -> item(key = shelf, label = shelf) { Text(shelf) } }
    }
}
