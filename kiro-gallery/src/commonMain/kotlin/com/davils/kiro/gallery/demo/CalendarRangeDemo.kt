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
import com.davils.kiro.gallery.theme
import com.davils.kiro.ui.components.calendar.Calendar
import com.davils.kiro.ui.components.calendar.CalendarSelection
import com.davils.kiro.ui.components.calendar.today
import com.davils.kiro.ui.components.text.Text
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.daysUntil
import kotlinx.datetime.plus

@Composable
internal fun CalendarRangeDemo() {
    val arrival = today()
    val departure = arrival.plus(value = 4, unit = DateTimeUnit.DAY)
    var stay by remember { mutableStateOf(CalendarSelection.Range(start = arrival, end = departure)) }
    val nights = stay.end?.let { end -> stay.start?.daysUntil(end) }
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Calendar(selection = stay, onSelectionChange = { chosen -> stay = chosen })
        Text(nights?.let { count -> "$count nights" } ?: "Choose the last day.", color = theme.colors.content.subtle)
    }
}
