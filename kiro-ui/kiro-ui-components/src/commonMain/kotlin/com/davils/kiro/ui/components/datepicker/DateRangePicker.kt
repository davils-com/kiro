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

package com.davils.kiro.ui.components.datepicker

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.davils.kiro.ui.components.calendar.Calendar
import com.davils.kiro.ui.components.calendar.CalendarOptions
import com.davils.kiro.ui.components.calendar.CalendarSelection
import com.davils.kiro.ui.components.calendar.settled
import com.davils.kiro.ui.components.texts.ComponentTexts
import com.davils.kiro.ui.core.translation.text

/**
 * Shows a button with the chosen range of dates that opens a calendar in a popover to choose its first and last day.
 *
 * The first click in the calendar chooses a day, the second one completes the range and closes the popover. A click
 * into a complete range changes it and leaves the popover open. The button shows both days formatted by the formatter
 * of [options], only the first one while the range is open, or [placeholder] while no day is chosen.
 *
 * @param range the chosen range, whose days are `null` until they are chosen.
 * @param onRangeChange called with the range after each click in the calendar.
 * @param modifier the modifier of the button.
 * @param placeholder the text the button shows while no day is chosen.
 * @param enabled whether the range can be chosen.
 * @param isInvalid whether the button shows the invalid state.
 * @param options the options of the calendar, such as its formatter and the first day of the week.
 * @param style the style of the date picker.
 * @since 1.0.0
 */
@Composable
public fun DateRangePicker(
    range: CalendarSelection.Range,
    onRangeChange: (CalendarSelection.Range) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = ComponentTexts.datePicker.rangePlaceholder.text(),
    enabled: Boolean = true,
    isInvalid: Boolean = false,
    options: CalendarOptions = CalendarOptions(),
    style: DatePickerStyle = datePickerStyle(),
) {
    val formatter = options.settled().formatter
    var isOpen by remember { mutableStateOf(false) }
    val start = range.start?.let(formatter::date)
    val end = range.end?.let(formatter::date)
    PickerFrame(
        text = rangeText(start = start, end = end),
        placeholder = placeholder,
        isOpen = isOpen,
        onOpenChange = { isWanted -> isOpen = isWanted },
        modifier = modifier,
        state = PickerState(isEnabled = enabled, isInvalid = isInvalid),
        style = style,
    ) {
        Calendar(
            selection = range,
            onSelectionChange = { chosen ->
                onRangeChange(chosen)
                if (range.end == null && chosen.end != null) isOpen = false
            },
            options = options,
            style = style.calendar,
        )
    }
}

@Composable
private fun rangeText(start: String?, end: String?): String? {
    if (start == null || end == null) return start
    return ComponentTexts.datePicker.range(start = start, end = end).text()
}
