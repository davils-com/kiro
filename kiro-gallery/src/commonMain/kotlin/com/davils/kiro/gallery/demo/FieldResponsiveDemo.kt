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
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.components.field.Field
import com.davils.kiro.ui.components.field.FieldContent
import com.davils.kiro.ui.components.field.FieldDescription
import com.davils.kiro.ui.components.field.FieldOrientation
import com.davils.kiro.ui.components.field.FieldTitle
import com.davils.kiro.ui.components.input.Input

@Composable
internal fun FieldResponsiveDemo() {
    Column(verticalArrangement = Arrangement.spacedBy(24.dp)) {
        Website(width = 480.dp)
        Website(width = 320.dp)
    }
}

@Composable
private fun Website(width: Dp) {
    var address by remember { mutableStateOf("") }
    Field(modifier = Modifier.width(width), orientation = FieldOrientation.Responsive) {
        FieldContent {
            FieldTitle(text = "Website")
            FieldDescription(text = "Shown on your public profile.")
        }
        Input(
            value = address,
            onValueChange = { typed -> address = typed },
            modifier = Modifier.width(220.dp),
            placeholder = "https://example.com",
        )
    }
}
