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
import com.davils.kiro.gallery.theme
import com.davils.kiro.ui.components.field.Field
import com.davils.kiro.ui.components.field.FieldLabel
import com.davils.kiro.ui.components.input.Input
import com.davils.kiro.ui.components.input.InputOptions
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.core.content.LocalTextStyle
import com.davils.kiro.ui.icons.Icon
import com.davils.kiro.ui.icons.IconStyle
import com.davils.kiro.ui.icons.lucide.Check
import com.davils.kiro.ui.icons.lucide.Lucide
import com.davils.kiro.ui.icons.lucide.X

private const val MIN_LENGTH: Int = 12

@Composable
internal fun FieldErrorsDemo() {
    var password by remember { mutableStateOf("kiro") }
    val rules = listOf(
        "At least $MIN_LENGTH characters" to (password.length >= MIN_LENGTH),
        "A digit" to password.any(Char::isDigit),
        "An uppercase letter" to password.any(Char::isUpperCase),
    )
    val isInvalid = rules.any { [_, isMet] -> !isMet }
    Field(modifier = Modifier.width(320.dp), isInvalid = isInvalid) {
        FieldLabel(text = "New password")
        Input(
            value = password,
            onValueChange = { typed -> password = typed },
            isInvalid = isInvalid,
            options = InputOptions(isSecure = true),
        )
        rules.forEach { [text, isMet] -> Rule(text = text, isMet = isMet) }
    }
}

@Composable
private fun Rule(text: String, isMet: Boolean) {
    val status = theme.colors.status
    val size = theme.typography.scale.sm.fontSize
    val color = status.success.content.takeIf { isMet } ?: status.critical.content
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
        Icon(
            icon = Lucide.Check.takeIf { isMet } ?: Lucide.X,
            contentDescription = "Met".takeIf { isMet } ?: "Not met",
            style = IconStyle(size = 16.dp, color = color),
        )
        Text(text = text, style = LocalTextStyle.current.copy(fontSize = size), color = color)
    }
}
