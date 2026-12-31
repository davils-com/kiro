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

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.davils.kiro.application.addon.navigation.input.NavigationInput
import com.davils.kiro.application.addon.navigation.widget.MenuBar
import com.davils.kiro.gallery.demo.mail.EditorMenu
import com.davils.kiro.gallery.demo.mail.MailDesk
import com.davils.kiro.ui.components.field.Field
import com.davils.kiro.ui.components.field.FieldLabel
import com.davils.kiro.ui.components.input.Input

@Composable
internal fun NavigationMenuStatesDemo() {
    MailDesk { router, window ->
        val menu = remember(window) { router.menuOf(window = window, key = EditorMenu) }
        var text by remember { mutableStateOf("Select a word and open Edit") }
        NavigationInput(pages = window.pages, menus = listOfNotNull(menu)) {
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                menu?.let { found -> MenuBar(menu = found) }
                Field {
                    FieldLabel(text = "Draft")
                    Input(value = text, onValueChange = { typed -> text = typed }, modifier = Modifier.fillMaxWidth())
                }
            }
        }
    }
}
