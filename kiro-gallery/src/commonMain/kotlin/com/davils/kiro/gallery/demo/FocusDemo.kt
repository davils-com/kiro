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
import androidx.compose.foundation.layout.Row
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.components.button.Button
import com.davils.kiro.ui.components.button.ButtonVariant
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.core.focus.focusScope
import com.davils.kiro.ui.core.focus.rememberFocusScopeState
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.seconds

@Composable
internal fun FocusDemo() {
    val steps = rememberFocusScopeState()
    val scope = rememberCoroutineScope()
    var isSaving by remember { mutableStateOf(false) }
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(
            modifier = Modifier.focusScope(steps),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            listOf("One", "Two", "Three").forEach { step ->
                Button(onClick = {}, variant = ButtonVariant.Outline) { Text(step) }
            }
            Button(
                onClick = {
                    isSaving = true
                    val _ = scope.launch {
                        delay(2.seconds)
                        isSaving = false
                    }
                },
                enabled = !isSaving,
            ) { Text("Save") }
        }
        Button(onClick = { val _ = steps.requestFocus() }) { Text("Back to the last step") }
        Text("The row has the focus: ${steps.hasFocus}")
    }
}
