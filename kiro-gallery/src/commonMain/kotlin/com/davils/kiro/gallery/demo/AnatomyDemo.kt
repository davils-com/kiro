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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.components.anatomy.Anatomy
import com.davils.kiro.ui.components.anatomy.AnatomyPart
import com.davils.kiro.ui.components.anatomy.anatomyPart
import com.davils.kiro.ui.components.field.Field
import com.davils.kiro.ui.components.field.FieldDescription
import com.davils.kiro.ui.components.field.FieldLabel
import com.davils.kiro.ui.components.input.Input

private val parts: List<AnatomyPart> = listOf(
    AnatomyPart(key = "label", label = "Label"),
    AnatomyPart(key = "control", label = "Control"),
    AnatomyPart(key = "description", label = "Description"),
)

@Composable
internal fun AnatomyDemo() {
    var email by remember { mutableStateOf("") }
    Anatomy(parts = parts) {
        Field(modifier = Modifier.width(280.dp)) {
            FieldLabel(text = "Email", modifier = Modifier.anatomyPart(key = "label", anchor = Alignment.CenterEnd))
            Input(
                value = email,
                onValueChange = { typed -> email = typed },
                modifier = Modifier.anatomyPart(key = "control", anchor = Alignment.CenterEnd),
                placeholder = "ada@example.com",
            )
            FieldDescription(
                text = "We only use it to send your receipts.",
                modifier = Modifier.anatomyPart(key = "description", anchor = Alignment.CenterEnd),
            )
        }
    }
}
