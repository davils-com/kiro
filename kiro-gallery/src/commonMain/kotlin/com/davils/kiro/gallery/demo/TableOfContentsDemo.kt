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
import androidx.compose.runtime.remember
import com.davils.kiro.ui.components.tableofcontents.TableOfContents
import com.davils.kiro.ui.components.tableofcontents.TableOfContentsState
import com.davils.kiro.ui.components.text.Text

@Composable
internal fun TableOfContentsDemo() {
    val state = remember { TableOfContentsState(initialActive = "installation") }
    TableOfContents(state = state) {
        entry(key = "introduction") { Text("Introduction") }
        entry(key = "installation") { Text("Installation") }
        entry(key = "gradle", level = 2) { Text("Gradle") }
        entry(key = "maven", level = 2) { Text("Maven") }
        entry(key = "usage") { Text("Usage") }
        entry(key = "theming", level = 2) { Text("Theming") }
        entry(key = "tokens", level = 3) { Text("Tokens") }
        entry(key = "faq") { Text("Questions") }
    }
}
