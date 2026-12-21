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
import com.davils.kiro.ui.ai.task.Task
import com.davils.kiro.ui.ai.task.TaskItem

@Composable
internal fun TaskDemo() {
    var isExpanded by remember { mutableStateOf(true) }
    Task(
        title = "Found the login flow",
        items = listOf(
            TaskItem(text = "Searched for \"session\" in the sources"),
            TaskItem(text = "Read", files = listOf("LoginScreen.kt", "SessionStore.kt")),
            TaskItem(text = "The token is refreshed five minutes before it expires"),
        ),
        expanded = isExpanded,
        onExpandedChange = { open -> isExpanded = open },
        modifier = Modifier.width(440.dp),
    )
}
