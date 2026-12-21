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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.components.command.Command
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.icons.lucide.Globe
import com.davils.kiro.ui.icons.lucide.Lucide
import com.davils.kiro.ui.icons.lucide.Palette

private val appearances: List<String> = listOf("Light", "Dark", "System")
private val languages: List<String> = listOf("English", "German", "French")

@Composable
internal fun CommandPagesDemo() {
    var appearance by remember { mutableStateOf("System") }
    var language by remember { mutableStateOf("English") }
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Command(modifier = Modifier.width(400.dp)) {
            group(heading = "Preferences") {
                page(label = "Change theme", icon = Lucide.Palette, keywords = appearances) {
                    group { appearances.forEach { name -> item(label = name, onSelect = { appearance = name }) } }
                }
                page(label = "Change language", icon = Lucide.Globe, keywords = languages) {
                    group { languages.forEach { name -> item(label = name, onSelect = { language = name }) } }
                }
            }
        }
        Text("$appearance theme, $language")
    }
}
