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
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.code.console.ConsoleLevel
import com.davils.kiro.ui.code.console.ConsoleLine
import com.davils.kiro.ui.code.sandbox.SandboxStatus
import com.davils.kiro.ui.code.sandboxrun.SandboxRun
import kotlin.time.Duration.Companion.milliseconds

@Composable
internal fun SandboxRunFailedDemo() {
    SandboxRun(
        status = SandboxStatus.Failed,
        lines = listOf(
            ConsoleLine(text = "Reading orders.csv"),
            ConsoleLine(text = "Row 14 has no price, skipped", level = ConsoleLevel.Warn),
            ConsoleLine(text = "Row 27: 'twelve' is not a number", level = ConsoleLevel.Error),
        ),
        modifier = Modifier.width(520.dp),
        onRun = {},
        duration = 842.milliseconds,
        exitCode = 1,
    )
}
