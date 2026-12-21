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
import com.davils.kiro.ui.components.prose.BulletList
import com.davils.kiro.ui.components.prose.Heading
import com.davils.kiro.ui.components.prose.Paragraph
import com.davils.kiro.ui.components.prose.Prose

@Composable
internal fun ProseDemo() {
    var isOpened by remember { mutableStateOf(false) }
    Prose {
        Heading(text = "Theming")
        Paragraph(text = "A theme holds every value a component shows: its colors, its type, its radii and its motion.")
        Heading(text = "Tokens first", level = 2)
        Paragraph {
            text("A default style derives its lengths from ")
            code("theme.spacing")
            text(" and its colors from a ")
            strong("role")
            text(", never from a literal. The ")
            link(text = "token reference") { isOpened = true }
            text(" lists them all.")
        }
        BulletList {
            item("Surfaces carry the content.")
            item("Fills mark what can be pressed.")
            item { emphasis("Strokes separate.") }
        }
        if (isOpened) Paragraph(text = "The token reference would open now.")
    }
}
