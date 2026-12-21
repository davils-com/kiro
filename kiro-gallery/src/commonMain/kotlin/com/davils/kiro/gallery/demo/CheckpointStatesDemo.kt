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
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.ai.checkpoint.Checkpoint
import com.davils.kiro.ui.icons.Icon
import com.davils.kiro.ui.icons.lucide.GitBranch
import com.davils.kiro.ui.icons.lucide.Lucide

@Composable
internal fun CheckpointStatesDemo() {
    Column(modifier = Modifier.width(480.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Checkpoint(onRestore = {}, label = "Today, 09:12")
        Checkpoint(onRestore = {}, label = "Branch main, 08:40") {
            Icon(icon = Lucide.GitBranch, contentDescription = null)
        }
        Checkpoint(onRestore = {}, label = "Files were changed outside the chat", enabled = false)
    }
}
