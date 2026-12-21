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
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.components.accordion.Accordion
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.icons.Icon
import com.davils.kiro.ui.icons.IconGraphic
import com.davils.kiro.ui.icons.lucide.Bell
import com.davils.kiro.ui.icons.lucide.Lucide
import com.davils.kiro.ui.icons.lucide.ShieldCheck
import com.davils.kiro.ui.icons.lucide.User

@Composable
internal fun AccordionIconsDemo() {
    var expanded by remember { mutableStateOf(setOf("profile")) }
    Accordion(
        expanded = expanded,
        onExpandedChange = { values -> expanded = values },
        modifier = Modifier.width(360.dp),
    ) {
        item(value = "profile", trigger = { Heading(icon = Lucide.User, title = "Profile") }) {
            Text("Your name and your avatar are visible to your team.")
        }
        item(value = "security", trigger = { Heading(icon = Lucide.ShieldCheck, title = "Security") }) {
            Text("Two-factor authentication is enabled for this account.")
        }
        item(value = "notifications", trigger = { Heading(icon = Lucide.Bell, title = "Notifications") }) {
            Text("You receive a summary every Monday.")
        }
    }
}

@Composable
private fun Heading(icon: IconGraphic, title: String) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
        Icon(icon = icon, contentDescription = null)
        Text(title)
    }
}
