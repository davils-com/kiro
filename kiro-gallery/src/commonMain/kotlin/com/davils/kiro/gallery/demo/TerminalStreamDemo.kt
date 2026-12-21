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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.code.terminal.Terminal
import kotlinx.coroutines.delay

private const val STEP_MILLIS: Long = 600L

private val deployment = listOf(
    "Pulling image registry.example.com/shop:2.4.1",
    "Starting 3 replicas",
    "\u001B[32mreplica-1 ready\u001B[0m",
    "\u001B[32mreplica-2 ready\u001B[0m",
    "\u001B[32mreplica-3 ready\u001B[0m",
    "Switching traffic to 2.4.1",
    "\u001B[1mDeployed in 41s\u001B[0m",
)

@Composable
internal fun TerminalStreamDemo() {
    val lines = remember { mutableStateListOf("$ deploy shop --version 2.4.1") }
    LaunchedEffect(Unit) {
        deployment.forEach { line ->
            delay(STEP_MILLIS)
            lines.add(line)
        }
    }
    Terminal(
        lines = lines,
        modifier = Modifier.width(560.dp),
        title = "Deployment",
        isStreaming = lines.size <= deployment.size,
    )
}
