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

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.davils.kiro.ui.components.dateinput.DateInput
import com.davils.kiro.ui.components.field.Field
import com.davils.kiro.ui.components.field.FieldDescription
import com.davils.kiro.ui.components.field.FieldLabel
import kotlinx.datetime.LocalDate

private val firstDay: LocalDate = LocalDate(year = 2027, month = 3, day = 1)
private val lastDay: LocalDate = LocalDate(year = 2027, month = 3, day = 31)

@Composable
internal fun DateInputLimitsDemo() {
    var day by remember { mutableStateOf<LocalDate?>(LocalDate(year = 2027, month = 3, day = 15)) }
    Field {
        FieldLabel(text = "Day off in March")
        DateInput(value = day, onValueChange = { typed -> day = typed }, min = firstDay, max = lastDay)
        FieldDescription(text = "A day outside of March 2027 is not taken.")
    }
}
