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
import com.davils.kiro.ui.components.dateinput.DateTimeInput
import com.davils.kiro.ui.components.field.Field
import com.davils.kiro.ui.components.field.FieldLabel
import kotlinx.datetime.LocalDateTime

private val kickoff: LocalDateTime = LocalDateTime(year = 2027, month = 1, day = 11, hour = 9, minute = 30)

@Composable
internal fun DateInputWithTimeDemo() {
    var start by remember { mutableStateOf<LocalDateTime?>(kickoff) }
    Field {
        FieldLabel(text = "Meeting starts")
        DateTimeInput(value = start, onValueChange = { typed -> start = typed })
    }
}
