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
import com.davils.kiro.ui.components.field.FieldContent
import com.davils.kiro.ui.components.field.FieldDescription
import com.davils.kiro.ui.components.field.FieldGroup
import com.davils.kiro.ui.components.field.FieldOrientation
import com.davils.kiro.ui.components.field.FieldSeparator
import com.davils.kiro.ui.components.field.FieldTitle
import com.davils.kiro.ui.components.switch.Switch

@Composable
internal fun SwitchSettingsDemo() {
    FieldGroup(modifier = Modifier.width(420.dp)) {
        Setting(title = "Mentions", description = "Notify me when someone mentions me.", isInitiallyOn = true)
        FieldSeparator()
        Setting(title = "Weekly digest", description = "Send a summary every Monday morning.", isInitiallyOn = true)
        FieldSeparator()
        Setting(title = "Product news", description = "Tell me about new features.", isInitiallyOn = false)
    }
}

@Composable
private fun Setting(title: String, description: String, isInitiallyOn: Boolean) {
    var isOn by remember { mutableStateOf(isInitiallyOn) }
    Field(orientation = FieldOrientation.Horizontal) {
        FieldContent {
            FieldTitle(text = title)
            FieldDescription(text = description)
        }
        Switch(checked = isOn, onCheckedChange = { checked -> isOn = checked })
    }
}
