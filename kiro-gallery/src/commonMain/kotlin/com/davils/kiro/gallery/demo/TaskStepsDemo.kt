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
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.ai.task.Task
import com.davils.kiro.ui.ai.task.TaskItem
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.icons.Icon
import com.davils.kiro.ui.icons.lucide.FileText
import com.davils.kiro.ui.icons.lucide.Lucide
import com.davils.kiro.ui.icons.lucide.Search

@Composable
internal fun TaskStepsDemo() {
    var isSearchOpen by remember { mutableStateOf(true) }
    var isLockOpen by remember { mutableStateOf(false) }
    Column(modifier = Modifier.width(440.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("Why does the nightly build fail?")
        Task(
            title = "Searched the pipeline logs",
            items = listOf(
                TaskItem(text = "Scanned the last seven runs"),
                TaskItem(text = "The failure starts with", files = listOf("ci/nightly.yml")),
            ),
            expanded = isSearchOpen,
            onExpandedChange = { open -> isSearchOpen = open },
            icon = { Icon(icon = Lucide.Search, contentDescription = null) },
        )
        Task(
            title = "Compared the dependency lock",
            items = listOf(TaskItem(text = "One version changed", files = listOf("gradle.lockfile"))),
            expanded = isLockOpen,
            onExpandedChange = { open -> isLockOpen = open },
            icon = { Icon(icon = Lucide.FileText, contentDescription = null) },
        )
    }
}
