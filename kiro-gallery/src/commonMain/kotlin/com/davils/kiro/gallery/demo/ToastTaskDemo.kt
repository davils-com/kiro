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
import androidx.compose.runtime.rememberCoroutineScope
import com.davils.kiro.ui.components.button.Button
import com.davils.kiro.ui.components.button.ButtonVariant
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.components.toast.Toaster
import com.davils.kiro.ui.components.toast.ToasterState
import com.davils.kiro.ui.components.toast.rememberToaster
import com.davils.kiro.ui.components.toast.task
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.milliseconds

private const val STEPS: Int = 8
private const val STEP_MILLIS: Int = 300

@Composable
internal fun ToastTaskDemo() {
    val toaster = rememberToaster()
    val scope = rememberCoroutineScope()
    Button(onClick = { scope.launch { export(toaster) } }, variant = ButtonVariant.Outline) { Text("Export report") }
    Toaster(toaster = toaster)
}

private suspend fun export(toaster: ToasterState) {
    val _ = toaster.task(
        loading = "Exporting report",
        success = { file: String -> "Exported $file" },
        error = { "Export failed" },
    ) { report ->
        repeat(STEPS) { step ->
            delay(STEP_MILLIS.milliseconds)
            report((step + 1f) / STEPS)
        }
        "report.pdf"
    }
}
