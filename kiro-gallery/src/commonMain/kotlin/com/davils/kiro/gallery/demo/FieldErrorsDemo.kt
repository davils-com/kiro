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
import com.davils.kiro.ui.components.field.FieldError
import com.davils.kiro.ui.components.field.FieldLabel
import com.davils.kiro.ui.components.input.Input
import com.davils.kiro.ui.components.input.InputOptions

private const val MIN_LENGTH: Int = 12

@Composable
internal fun FieldErrorsDemo() {
    var password by remember { mutableStateOf("kiro") }
    val problems = listOfNotNull(
        "Use at least $MIN_LENGTH characters.".takeIf { password.length < MIN_LENGTH },
        "Add a digit.".takeIf { password.none(Char::isDigit) },
        "Add an uppercase letter.".takeIf { password.none(Char::isUpperCase) },
    )
    Field(modifier = Modifier.width(320.dp), isInvalid = problems.isNotEmpty()) {
        FieldLabel(text = "New password")
        Input(
            value = password,
            onValueChange = { typed -> password = typed },
            isInvalid = problems.isNotEmpty(),
            options = InputOptions(isSecure = true),
        )
        FieldError(messages = problems)
    }
}
