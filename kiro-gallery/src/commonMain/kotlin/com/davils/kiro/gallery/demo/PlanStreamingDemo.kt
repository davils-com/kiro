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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.ai.plan.Plan
import com.davils.kiro.ui.ai.plan.PlanOutline
import com.davils.kiro.ui.components.button.Button
import com.davils.kiro.ui.components.button.ButtonVariant
import com.davils.kiro.ui.components.text.Text
import kotlinx.coroutines.delay

private const val STEP_MILLIS: Long = 700L
private val migrationSteps: List<String> = listOf(
    "Export the tables of the old database",
    "Create the schema in the new cluster",
    "Copy the data in batches of 10 000 rows",
    "Switch the connection string and watch the error rate",
)

@Composable
internal fun PlanStreamingDemo() {
    var shown by remember { mutableIntStateOf(migrationSteps.size) }
    var drafts by remember { mutableIntStateOf(0) }
    var isExpanded by remember { mutableStateOf(true) }
    LaunchedEffect(drafts) {
        if (drafts > 0) {
            shown = 0
            while (shown < migrationSteps.size) {
                delay(STEP_MILLIS)
                shown += 1
            }
        }
    }
    val isStreaming = shown < migrationSteps.size
    Column(modifier = Modifier.width(460.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Button(onClick = { drafts += 1 }, variant = ButtonVariant.Outline, enabled = !isStreaming) {
            Text("Draft again")
        }
        Plan(
            plan = PlanOutline(title = "Migrate to the new cluster", steps = migrationSteps.take(shown)),
            expanded = isExpanded,
            onExpandedChange = { open -> isExpanded = open },
            isStreaming = isStreaming,
        )
    }
}
