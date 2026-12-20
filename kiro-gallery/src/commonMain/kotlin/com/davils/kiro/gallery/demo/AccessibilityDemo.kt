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
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import com.davils.kiro.gallery.theme
import com.davils.kiro.ui.components.card.Card
import com.davils.kiro.ui.components.card.CardContent
import com.davils.kiro.ui.components.card.CardHeader
import com.davils.kiro.ui.components.card.CardTitle
import com.davils.kiro.ui.components.field.Field
import com.davils.kiro.ui.components.field.FieldError
import com.davils.kiro.ui.components.field.FieldLabel
import com.davils.kiro.ui.components.field.LabelledControl
import com.davils.kiro.ui.components.input.Input
import com.davils.kiro.ui.components.select.Select
import com.davils.kiro.ui.components.switch.Switch
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.ThemeProvider

private val scales: List<Float> = listOf(1f, 1.5f, 2f)

@Composable
internal fun AccessibilityDemo() {
    var isStrong by remember { mutableStateOf(true) }
    var scale by remember { mutableStateOf(scales.first()) }
    val shown = Theme.highContrast(isDark = theme.isDark).takeIf { isStrong } ?: theme
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        LabelledControl(label = "Strong contrast") {
            Switch(checked = isStrong, onCheckedChange = { strong -> isStrong = strong })
        }
        Field {
            FieldLabel(text = "Size of the texts")
            Select(selected = scale, onSelectedChange = { chosen -> scale = chosen }) {
                scales.forEach { value -> option(value = value, label = "$value") }
            }
        }
        ThemeProvider(theme = shown) {
            val density = LocalDensity.current
            val scaled = Density(density = density.density, fontScale = density.fontScale * scale)
            CompositionLocalProvider(LocalDensity provides scaled) { Registration() }
        }
    }
}

@Composable
private fun Registration() {
    var email by remember { mutableStateOf("ada") }
    val isInvalid = "@" !in email
    Card(modifier = Modifier.width(420.dp)) {
        CardHeader { CardTitle(text = "Registration") }
        CardContent {
            Field(isInvalid = isInvalid, isRequired = true) {
                FieldLabel(text = "E-mail")
                Input(value = email, onValueChange = { typed -> email = typed }, isInvalid = isInvalid)
                if (isInvalid) FieldError(messages = listOf("An address needs an @."))
            }
        }
    }
}
