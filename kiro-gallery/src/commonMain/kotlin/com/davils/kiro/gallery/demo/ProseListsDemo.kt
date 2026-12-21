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
import com.davils.kiro.ui.components.prose.Heading
import com.davils.kiro.ui.components.prose.NumberedList
import com.davils.kiro.ui.components.prose.Paragraph
import com.davils.kiro.ui.components.prose.Prose
import com.davils.kiro.ui.components.prose.Quote
import com.davils.kiro.ui.components.prose.Rule

@Composable
internal fun ProseListsDemo() {
    Prose {
        Heading(text = "Release a version", level = 3)
        NumberedList {
            item("Move the notes of the changelog below the new version.")
            item {
                text("Set the version in ")
                code("gradle.properties")
                text(".")
            }
            item("Tag the commit on the main branch.")
        }
        Quote(text = "A release is a tag without a prefix. Everything else follows from it.")
        Rule()
        Paragraph(text = "The pipeline publishes the artifacts once the tag is pushed.")
    }
}
