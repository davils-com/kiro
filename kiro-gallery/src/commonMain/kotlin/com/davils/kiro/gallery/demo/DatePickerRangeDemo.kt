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
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.components.calendar.CalendarOptions
import com.davils.kiro.ui.components.calendar.CalendarSelection
import com.davils.kiro.ui.components.datepicker.DatePicker
import com.davils.kiro.ui.components.datepicker.DateRangePicker
import com.davils.kiro.ui.components.field.Field
import com.davils.kiro.ui.components.field.FieldLabel
import kotlinx.datetime.LocalDate

@Composable
internal fun DatePickerRangeDemo() {
    var stay by remember { mutableStateOf(CalendarSelection.Range(start = null, end = null)) }
    var checkIn by remember { mutableStateOf<LocalDate?>(null) }
    var checkOut by remember { mutableStateOf<LocalDate?>(null) }
    val arrival = checkIn
    Column(verticalArrangement = Arrangement.spacedBy(24.dp)) {
        Field(modifier = Modifier.width(320.dp)) {
            FieldLabel(text = "Stay")
            DateRangePicker(
                range = stay,
                onRangeChange = { chosen -> stay = chosen },
                modifier = Modifier.fillMaxWidth(),
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            Field(modifier = Modifier.width(240.dp)) {
                FieldLabel(text = "Check-in")
                DatePicker(date = checkIn, onDateChange = { chosen -> checkIn = chosen })
            }
            Field(modifier = Modifier.width(240.dp)) {
                FieldLabel(text = "Check-out")
                DatePicker(
                    date = checkOut,
                    onDateChange = { chosen -> checkOut = chosen },
                    options = CalendarOptions(isDisabled = { date -> arrival != null && date <= arrival }),
                )
            }
        }
    }
}
