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
import com.davils.kiro.ui.components.button.Button
import com.davils.kiro.ui.components.button.ButtonVariant
import com.davils.kiro.ui.components.card.Card
import com.davils.kiro.ui.components.card.CardContent
import com.davils.kiro.ui.components.card.CardDescription
import com.davils.kiro.ui.components.card.CardFooter
import com.davils.kiro.ui.components.card.CardHeader
import com.davils.kiro.ui.components.card.CardTitle
import com.davils.kiro.ui.components.field.Field
import com.davils.kiro.ui.components.field.FieldGroup
import com.davils.kiro.ui.components.field.FieldLabel
import com.davils.kiro.ui.components.input.Input
import com.davils.kiro.ui.components.input.InputOptions
import com.davils.kiro.ui.components.text.Text

@Composable
internal fun CardFormDemo() {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    Card(modifier = Modifier.width(360.dp)) {
        CardHeader {
            CardTitle(text = "Sign in")
            CardDescription(text = "Enter your email and password to open your account.")
        }
        CardContent {
            FieldGroup {
                Field {
                    FieldLabel(text = "Email")
                    Input(value = email, onValueChange = { typed -> email = typed }, placeholder = "ada@example.com")
                }
                Field {
                    FieldLabel(text = "Password")
                    Input(
                        value = password,
                        onValueChange = { typed -> password = typed },
                        options = InputOptions(isSecure = true),
                    )
                }
            }
        }
        CardFooter {
            Button(onClick = {}, modifier = Modifier.weight(1f), variant = ButtonVariant.Outline) { Text("Cancel") }
            Button(onClick = {}, modifier = Modifier.weight(1f)) { Text("Sign in") }
        }
    }
}
