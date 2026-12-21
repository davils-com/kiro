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
import com.davils.kiro.ui.components.checkbox.Checkbox
import com.davils.kiro.ui.components.field.Field
import com.davils.kiro.ui.components.field.FieldContent
import com.davils.kiro.ui.components.field.FieldError
import com.davils.kiro.ui.components.field.FieldOrientation
import com.davils.kiro.ui.components.field.FieldTitle

@Composable
internal fun CheckboxValidationDemo() {
    var isAccepted by remember { mutableStateOf(false) }
    Field(modifier = Modifier.width(360.dp), orientation = FieldOrientation.Horizontal, isInvalid = !isAccepted) {
        Checkbox(
            checked = isAccepted,
            onCheckedChange = { checked -> isAccepted = checked },
            isInvalid = !isAccepted,
        )
        FieldContent {
            FieldTitle(text = "I accept the terms of service")
            FieldError(messages = listOfNotNull("Accept the terms to continue.".takeIf { !isAccepted }))
        }
    }
}
