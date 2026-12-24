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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.markdown.document.withTask
import com.davils.kiro.ui.markdown.view.Markdown
import com.davils.kiro.ui.markdown.view.MarkdownActions

private val report: String = listOf(
    "# Pump station 7",
    "",
    "The **night shift** replaced the seal and ran the pump at `40 %` for an hour. Read the",
    "[maintenance guide](https://example.com/guide) before the next start.[^1]",
    "",
    "> [!WARNING]",
    "> Keep valve B closed until the pressure is below 4 bar.",
    "",
    "- [x] Replace the seal",
    "- [x] Check the pressure",
    "- [ ] Open valve B",
    "",
    "| Sensor | Value | Limit |",
    "|:-------|------:|------:|",
    "| Inlet  |   3.8 |   4.0 |",
    "| Outlet |   3.1 |   4.0 |",
    "",
    "```kotlin",
    "val isSafe = inlet < 4.0 // bar",
    "```",
    "",
    "[^1]: The guide holds for pumps built after 2021.",
).joinToString(separator = "\n")

@Composable
internal fun MarkdownDemo() {
    var text by remember { mutableStateOf(report) }
    val actions = MarkdownActions(
        onLink = { },
        onTask = { item, isChecked -> text = text.withTask(item = item, isChecked = isChecked) },
    )
    Markdown(text = text, modifier = Modifier.width(560.dp), actions = actions)
}
