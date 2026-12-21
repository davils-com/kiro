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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.components.dateinput.DateInput
import com.davils.kiro.ui.components.field.Field
import com.davils.kiro.ui.components.field.FieldError
import com.davils.kiro.ui.components.field.FieldLabel
import kotlinx.datetime.LocalDate

@Composable
internal fun DateInputStatesDemo() {
    var due by remember { mutableStateOf<LocalDate?>(null) }
    val isMissing = due == null
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Field(isInvalid = isMissing) {
            FieldLabel(text = "Due date")
            DateInput(value = due, onValueChange = { typed -> due = typed }, isInvalid = isMissing)
            FieldError(messages = listOfNotNull("Fill in the whole date.".takeIf { isMissing }))
        }
        Field {
            FieldLabel(text = "Created")
            DateInput(value = LocalDate(year = 2026, month = 12, day = 20), onValueChange = {}, enabled = false)
        }
    }
}
