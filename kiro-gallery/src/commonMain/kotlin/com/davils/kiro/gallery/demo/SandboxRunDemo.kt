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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.code.console.ConsoleLevel
import com.davils.kiro.ui.code.console.ConsoleLine
import com.davils.kiro.ui.code.sandbox.SandboxStatus
import com.davils.kiro.ui.code.sandboxrun.SandboxRun
import kotlinx.coroutines.delay
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds

private const val STEP_MILLIS: Int = 400

private val script = listOf(
    ConsoleLine(text = "Compiling Main.kt"),
    ConsoleLine(text = "Parameter 'args' is never used", level = ConsoleLevel.Warn),
    ConsoleLine(text = "Hello from the sandbox"),
    ConsoleLine(text = "Sum of 1..100 = 5050"),
)

@Composable
internal fun SandboxRunDemo() {
    var status by remember { mutableStateOf(SandboxStatus.Pending) }
    var taken by remember { mutableStateOf<Duration?>(null) }
    val lines = remember { mutableStateListOf<ConsoleLine>() }
    LaunchedEffect(status) {
        if (status == SandboxStatus.Running) {
            lines.clear()
            script.forEachIndexed { index, line ->
                delay(STEP_MILLIS.milliseconds)
                lines.add(line)
                taken = (STEP_MILLIS * (index + 1)).milliseconds
            }
            status = SandboxStatus.Completed
        }
    }
    SandboxRun(
        status = status,
        lines = lines,
        modifier = Modifier.width(520.dp),
        onRun = { status = SandboxStatus.Running },
        onStop = { status = SandboxStatus.Failed },
        duration = taken,
        exitCode = 0.takeIf { status == SandboxStatus.Completed },
    )
}
