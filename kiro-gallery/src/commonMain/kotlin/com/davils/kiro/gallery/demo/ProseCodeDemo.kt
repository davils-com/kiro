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
import com.davils.kiro.ui.components.prose.Code
import com.davils.kiro.ui.components.prose.Heading
import com.davils.kiro.ui.components.prose.Paragraph
import com.davils.kiro.ui.components.prose.Prose

private val sample: String = listOf(
    "Button(",
    "    onClick = save,",
    "    style = buttonStyle().copy(shape = CircleShape),",
    ") { Text(\"Save\") }",
).joinToString(separator = "\n")

@Composable
internal fun ProseCodeDemo() {
    Prose {
        Heading(text = "Change a style", level = 4)
        Paragraph {
            text("Every component takes a ")
            code("style")
            text(" whose default comes from the theme. Copy it to change one value:")
        }
        Code(code = sample)
    }
}
