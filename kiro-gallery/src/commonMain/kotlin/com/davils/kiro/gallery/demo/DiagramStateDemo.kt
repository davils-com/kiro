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
import com.davils.kiro.ui.diagram.view.Diagram

private val pump: String = listOf(
    "stateDiagram-v2",
    "[*] --> Idle",
    "Idle --> Running : start",
    "state Running {",
    "[*] --> Warm",
    "Warm --> Hot : after 5 minutes",
    "}",
    "Running --> Idle : stop",
    "Running --> Broken : seal leaks",
    "Broken --> [*]",
    "note right of Broken : Call the workshop",
).joinToString(separator = "\n")

@Composable
internal fun DiagramStateDemo() {
    Diagram(pump)
}
