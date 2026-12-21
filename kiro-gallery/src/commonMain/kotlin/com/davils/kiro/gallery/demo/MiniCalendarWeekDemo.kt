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
import com.davils.kiro.ui.components.button.Button
import com.davils.kiro.ui.components.button.ButtonSize
import com.davils.kiro.ui.components.button.ButtonVariant
import com.davils.kiro.ui.components.calendar.today
import com.davils.kiro.ui.components.field.Field
import com.davils.kiro.ui.components.field.FieldLabel
import com.davils.kiro.ui.components.minicalendar.MiniCalendar
import com.davils.kiro.ui.components.minicalendar.rememberMiniCalendarState
import com.davils.kiro.ui.components.text.Text
import kotlinx.datetime.DatePeriod
import kotlinx.datetime.LocalDate
import kotlinx.datetime.minus

private const val WEEK: Int = 7

@Composable
internal fun MiniCalendarWeekDemo() {
    val today = today()
    val monday = today - DatePeriod(days = today.dayOfWeek.ordinal)
    val state = rememberMiniCalendarState(initialStart = monday, days = WEEK)
    var day by remember { mutableStateOf<LocalDate?>(null) }
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Field {
            FieldLabel(text = "Stand-up notes")
            MiniCalendar(selected = day, onSelectedChange = { chosen -> day = chosen }, state = state)
        }
        Button(onClick = { state.show(today) }, variant = ButtonVariant.Outline, size = ButtonSize.Sm) {
            Text("This week")
        }
    }
}
