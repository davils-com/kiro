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

import androidx.compose.runtime.Composable
import com.davils.kiro.ui.components.scrollarea.ScrollArea
import com.davils.kiro.ui.components.scrollarea.ScrollDirection
import com.davils.kiro.ui.diagram.view.Diagram

private val alarm: String = listOf(
    "flowchart LR",
    "alarm([Alarm]) --> check{Pressure above 4 bar?}",
    "check -- yes --> close[Close valve B]",
    "check -- no --> watch[/Watch for an hour/]",
    "watch -.-> check",
    "subgraph room [Control room]",
    "call[[Call the person on duty]] --> log[(Log)]",
    "end",
    "close --> call",
).joinToString(separator = "\n")

@Composable
internal fun DiagramDemo() {
    ScrollArea(direction = ScrollDirection.Horizontal, label = "What happens after an alarm") { Diagram(alarm) }
}
