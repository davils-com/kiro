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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.davils.kiro.ui.ai.voiceselector.VoiceOption
import com.davils.kiro.ui.ai.voiceselector.VoiceSelector
import com.davils.kiro.ui.components.button.Button
import com.davils.kiro.ui.components.button.ButtonVariant
import com.davils.kiro.ui.components.text.Text

internal val pickerDemoVoices: List<VoiceOption> = listOf(
    VoiceOption(id = "ivy", label = "Ivy", group = "English", attributes = listOf("Calm", "British")),
    VoiceOption(id = "noah", label = "Noah", group = "English", attributes = listOf("Bright", "American")),
    VoiceOption(
        id = "otto",
        label = "Otto",
        group = "German",
        attributes = listOf("Deep"),
        description = "Slow and clear",
    ),
    VoiceOption(id = "lea", label = "Léa", group = "French", attributes = listOf("Warm")),
)

@Composable
internal fun VoiceSelectorDemo() {
    var isOpen by remember { mutableStateOf(false) }
    var chosen by remember { mutableStateOf(pickerDemoVoices.first()) }
    Button(onClick = { isOpen = true }, variant = ButtonVariant.Outline) { Text("Voice: ${chosen.label}") }
    VoiceSelector(
        open = isOpen,
        onOpenChange = { open -> isOpen = open },
        voices = pickerDemoVoices,
        selected = chosen.id,
        onSelect = { voice -> chosen = voice },
    )
}
