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
import com.davils.kiro.ui.components.field.Field
import com.davils.kiro.ui.components.field.FieldDescription
import com.davils.kiro.ui.components.field.FieldLabel
import com.davils.kiro.ui.components.inputgroup.InputGroup
import com.davils.kiro.ui.components.inputgroup.InputGroupAlign
import com.davils.kiro.ui.components.inputgroup.InputGroupText
import com.davils.kiro.ui.components.text.Text

@Composable
internal fun InputGroupLabelDemo() {
    var amount by remember { mutableStateOf("") }
    Field(modifier = Modifier.width(280.dp)) {
        FieldLabel(text = "Monthly budget")
        InputGroup {
            addon { InputGroupText { Text("EUR") } }
            input(value = amount, onValueChange = { typed -> amount = typed.filter(Char::isDigit) }, placeholder = "0")
            addon(align = InputGroupAlign.InlineEnd) { InputGroupText { Text("per month") } }
        }
        FieldDescription(text = "We warn you when you reach 80 % of it.")
    }
}
