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
import com.davils.kiro.ui.components.calendar.today
import com.davils.kiro.ui.components.field.Field
import com.davils.kiro.ui.components.field.FieldDescription
import com.davils.kiro.ui.components.field.FieldLabel
import com.davils.kiro.ui.components.minicalendar.MiniCalendar
import kotlinx.datetime.DatePeriod
import kotlinx.datetime.LocalDate
import kotlinx.datetime.plus

private const val FIRST_DAY: Int = 2
private const val LAST_DAY: Int = 8

@Composable
internal fun MiniCalendarLimitsDemo() {
    val today = today()
    val first = today + DatePeriod(days = FIRST_DAY)
    var day by remember { mutableStateOf<LocalDate?>(first) }
    Field {
        FieldLabel(text = "Delivery day")
        MiniCalendar(
            selected = day,
            onSelectedChange = { chosen -> day = chosen },
            min = first,
            max = today + DatePeriod(days = LAST_DAY),
        )
        FieldDescription(text = "We deliver two to eight days after the order.")
    }
}
