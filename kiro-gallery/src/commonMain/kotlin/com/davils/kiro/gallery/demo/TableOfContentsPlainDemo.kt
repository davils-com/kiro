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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.unit.dp
import com.davils.kiro.gallery.theme
import com.davils.kiro.ui.components.tableofcontents.TableOfContents
import com.davils.kiro.ui.components.tableofcontents.TableOfContentsState
import com.davils.kiro.ui.components.text.Text

private val steps: List<String> = listOf("Account", "Workspace", "Members", "Billing", "Review")

@Composable
internal fun TableOfContentsPlainDemo() {
    val state = remember { TableOfContentsState(initialActive = "Account") }
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        TableOfContents(state = state, title = "Setup") {
            steps.forEach { step -> entry(key = step) { Text(step) } }
        }
        Text("Shown: ${state.active.orEmpty()}", color = theme.colors.content.subtle)
    }
}
