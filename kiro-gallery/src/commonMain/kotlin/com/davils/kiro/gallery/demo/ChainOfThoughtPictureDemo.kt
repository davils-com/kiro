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

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.ai.chainofthought.ChainOfThought
import com.davils.kiro.ui.ai.chainofthought.ThoughtStep
import com.davils.kiro.ui.core.Theme

private val latencies: List<Float> = listOf(0.4f, 1f, 0.5f, 0.45f, 0.55f, 0.3f, 0.35f)

@Composable
internal fun ChainOfThoughtPictureDemo() {
    var isExpanded by remember { mutableStateOf(true) }
    val colors = Theme.current.colors
    ChainOfThought(
        steps = listOf(
            ThoughtStep(label = "Loaded the latency of the last week"),
            ThoughtStep(label = "Plotted the 95th percentile per day", description = "Tuesday stands out"),
        ),
        expanded = isExpanded,
        onExpandedChange = { open -> isExpanded = open },
        modifier = Modifier.width(460.dp),
        picture = { index ->
            if (index == 1) {
                Row(
                    modifier = Modifier
                        .height(72.dp)
                        .background(colors.fill.soft, RoundedCornerShape(8.dp))
                        .padding(8.dp)
                        .semantics { contentDescription = "Bars of the latency per day, highest on Tuesday" },
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.Bottom,
                ) {
                    latencies.forEach { share ->
                        Box(modifier = Modifier.width(16.dp).fillMaxHeight(share).background(colors.accent.solid))
                    }
                }
            }
        },
    )
}
