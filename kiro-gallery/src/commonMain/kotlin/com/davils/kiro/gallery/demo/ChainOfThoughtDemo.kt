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
import com.davils.kiro.ui.ai.chainofthought.ChainOfThought
import com.davils.kiro.ui.ai.chainofthought.StepState
import com.davils.kiro.ui.ai.chainofthought.ThoughtStep
import com.davils.kiro.ui.icons.lucide.Lucide
import com.davils.kiro.ui.icons.lucide.Search

@Composable
internal fun ChainOfThoughtDemo() {
    var isExpanded by remember { mutableStateOf(true) }
    ChainOfThought(
        steps = listOf(
            ThoughtStep(
                label = "Searched for Postgres connection pooling",
                results = listOf("postgresql.org", "pgbouncer.org", "wiki.postgresql.org"),
                icon = Lucide.Search,
            ),
            ThoughtStep(
                label = "Compared transaction and session pooling",
                description = "Transaction pooling breaks prepared statements in older drivers",
            ),
            ThoughtStep(label = "Checking the driver version in the project", state = StepState.Active),
            ThoughtStep(label = "Recommend a pool size", state = StepState.Pending),
        ),
        expanded = isExpanded,
        onExpandedChange = { open -> isExpanded = open },
        modifier = Modifier.width(460.dp),
    )
}
