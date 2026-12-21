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
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.davils.kiro.gallery.theme
import com.davils.kiro.ui.components.label.Label
import com.davils.kiro.ui.components.tableofcontents.TableOfContents
import com.davils.kiro.ui.components.tableofcontents.rememberTableOfContentsScroll
import com.davils.kiro.ui.components.tableofcontents.rememberTableOfContentsState
import com.davils.kiro.ui.components.tableofcontents.tableOfContentsSection
import com.davils.kiro.ui.components.text.Text

private val chapters: Map<String, String> = mapOf(
    "Getting started" to "Add the dependency, wrap your app in a theme and place the first component.",
    "Tokens" to "Colors, spacing, radii and motion are tokens of the theme. A component never holds a literal.",
    "Styles" to "Every component reads its look from a style. Copy the style to change one value of it.",
    "Accessibility" to "Every control has a name and a role, shows the focus and can be used with the keyboard.",
    "Releases" to "Versions follow semantic versioning. The changelog lists what every release adds and breaks.",
)

@Composable
internal fun TableOfContentsPageDemo() {
    val page = rememberScrollState()
    val state = rememberTableOfContentsState<String>(scroll = rememberTableOfContentsScroll(state = page))
    Row(horizontalArrangement = Arrangement.spacedBy(32.dp)) {
        Column(modifier = Modifier.width(360.dp).height(280.dp).verticalScroll(page)) {
            chapters.forEach { (title, text) ->
                Label(text = title, modifier = Modifier.tableOfContentsSection(state = state, key = title))
                Text(text, modifier = Modifier.padding(top = 8.dp, bottom = 96.dp), color = theme.colors.content.subtle)
            }
        }
        TableOfContents(state = state) {
            chapters.keys.forEach { title -> entry(key = title) { Text(title) } }
        }
    }
}
