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
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.components.checkbox.Checkbox
import com.davils.kiro.ui.components.field.Field
import com.davils.kiro.ui.components.field.FieldDescription
import com.davils.kiro.ui.components.field.FieldGroup
import com.davils.kiro.ui.components.field.FieldLabel
import com.davils.kiro.ui.components.field.LabelledControl
import com.davils.kiro.ui.components.input.Input
import com.davils.kiro.ui.components.inputgroup.InputGroup
import com.davils.kiro.ui.components.inputgroup.InputGroupText
import com.davils.kiro.ui.components.text.Text

@Composable
internal fun FieldDisabledDemo() {
    FieldGroup(modifier = Modifier.width(420.dp)) {
        Field(isDisabled = true) {
            FieldLabel(text = "Tenant")
            Input(value = "davils", onValueChange = {}, enabled = false)
            FieldDescription(text = "Only an administrator can change the tenant.")
        }
        Field(isDisabled = true) {
            FieldLabel(text = "Domain")
            InputGroup(enabled = false) {
                addon { InputGroupText { Text("https://") } }
                input(value = "davils.com", onValueChange = {}, placeholder = "Domain")
            }
        }
        LabelledControl(label = "Require a second factor", isDisabled = true) {
            Checkbox(checked = true, onCheckedChange = {}, enabled = false)
        }
    }
}
