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
import com.davils.kiro.ui.ai.reasoning.Reasoning
import com.davils.kiro.ui.components.text.Text
import kotlin.time.Duration.Companion.seconds

@Composable
internal fun ReasoningDoneDemo() {
    var isExpanded by remember { mutableStateOf(false) }
    Column(modifier = Modifier.width(440.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Reasoning(
            text = "Both indexes cover the query, but the composite one avoids the sort. " +
                "The table is written rarely, so the extra index costs little.",
            isStreaming = false,
            expanded = isExpanded,
            onExpandedChange = { open -> isExpanded = open },
            duration = 12.seconds,
        )
        Text("Create the composite index on (customer_id, created_at) and drop the single one.")
    }
}
