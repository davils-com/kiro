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
import com.davils.kiro.ui.components.card.Card
import com.davils.kiro.ui.components.card.CardContent
import com.davils.kiro.ui.components.card.CardDescription
import com.davils.kiro.ui.components.card.CardFooter
import com.davils.kiro.ui.components.card.CardHeader
import com.davils.kiro.ui.components.card.CardTitle
import com.davils.kiro.ui.components.field.Field
import com.davils.kiro.ui.components.field.FieldLabel
import com.davils.kiro.ui.components.input.Input
import com.davils.kiro.ui.components.tabs.Tabs
import com.davils.kiro.ui.components.text.Text

@Composable
internal fun TabsFormDemo() {
    var tab by remember { mutableStateOf("account") }
    var name by remember { mutableStateOf("Ada Lovelace") }
    var email by remember { mutableStateOf("ada@example.com") }
    Tabs(selected = tab, onSelectedChange = { chosen -> tab = chosen }, modifier = Modifier.width(400.dp)) {
        tab(
            value = "account",
            content = { SettingCard(title = "Account", label = "Name", value = name) { typed -> name = typed } },
        ) { Text("Account") }
        tab(
            value = "contact",
            content = { SettingCard(title = "Contact", label = "Email", value = email) { typed -> email = typed } },
        ) { Text("Contact") }
    }
}

@Composable
private fun SettingCard(title: String, label: String, value: String, onValueChange: (String) -> Unit) {
    Card {
        CardHeader {
            CardTitle(text = title)
            CardDescription(text = "Make changes here. Click save when you are done.")
        }
        CardContent {
            Field {
                FieldLabel(text = label)
                Input(value = value, onValueChange = onValueChange)
            }
        }
        CardFooter { Button(onClick = {}) { Text("Save changes") } }
    }
}
