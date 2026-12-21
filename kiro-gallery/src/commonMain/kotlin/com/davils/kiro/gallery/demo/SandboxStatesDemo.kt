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
import com.davils.kiro.ui.code.sandbox.Sandbox
import com.davils.kiro.ui.code.sandbox.SandboxStatus
import com.davils.kiro.ui.code.sandbox.rememberSandboxState

@Composable
internal fun SandboxStatesDemo() {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        SandboxStatus.entries.forEach { status ->
            Sandbox(
                title = "${status.name}.kt",
                status = status,
                code = "fun main() = println(\"${status.name}\")",
                modifier = Modifier.width(520.dp),
                state = rememberSandboxState(isInitiallyExpanded = false),
            )
        }
    }
}
