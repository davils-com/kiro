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
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.components.field.Field
import com.davils.kiro.ui.components.field.FieldError
import com.davils.kiro.ui.components.field.FieldLabel
import com.davils.kiro.ui.components.nativeselect.NativeSelect

@Composable
internal fun NativeSelectStatesDemo() {
    var country by remember { mutableStateOf<String?>(null) }
    val isMissing = country == null
    Column(modifier = Modifier.width(280.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Field(isInvalid = isMissing) {
            FieldLabel(text = "Country")
            NativeSelect(
                selected = country,
                onSelectedChange = { chosen -> country = chosen },
                placeholder = "Select a country",
                isInvalid = isMissing,
            ) {
                option(value = "de", label = "Germany")
                option(value = "at", label = "Austria")
            }
            FieldError(messages = listOfNotNull("Choose a country to continue.".takeIf { isMissing }))
        }
        Field {
            FieldLabel(text = "Currency")
            NativeSelect(selected = "eur", onSelectedChange = {}, enabled = false) {
                option(value = "eur", label = "Euro")
            }
        }
    }
}
