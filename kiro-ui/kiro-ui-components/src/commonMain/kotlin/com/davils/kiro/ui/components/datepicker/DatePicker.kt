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
import kotlinx.datetime.LocalDate

/**
 * Shows a button with the chosen date that opens a calendar in a popover to choose a date.
 *
 * Choosing a day in the calendar reports it and closes the popover; choosing the chosen day again clears the date. The
 * button is as wide as the style says, or as [modifier] makes it. It shows the date formatted by the formatter of
 * [options], or [placeholder] while no date is chosen.
 *
 * @param date the chosen date, or `null` while no date is chosen.
 * @param onDateChange called with the date chosen in the calendar, or with `null` when the date is cleared.
 * @param modifier the modifier of the button.
 * @param placeholder the text the button shows while no date is chosen.
 * @param enabled whether the date can be chosen.
 * @param isInvalid whether the button shows the invalid state.
 * @param options the options of the calendar, such as its formatter and the first day of the week.
 * @param style the style of the date picker.
 * @since 1.0.0
 */
@Composable
public fun DatePicker(
    date: LocalDate?,
    onDateChange: (LocalDate?) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = ComponentTexts.datePicker.placeholder.text(),
    enabled: Boolean = true,
    isInvalid: Boolean = false,
    options: CalendarOptions = CalendarOptions(),
    style: DatePickerStyle = datePickerStyle(),
) {
    val formatter = options.settled().formatter
    var isOpen by remember { mutableStateOf(false) }
    PickerFrame(
        text = date?.let(formatter::date),
        placeholder = placeholder,
        isOpen = isOpen,
        onOpenChange = { isWanted -> isOpen = isWanted },
        modifier = modifier,
        state = PickerState(isEnabled = enabled, isInvalid = isInvalid),
        style = style,
    ) {
        Calendar(
            selection = CalendarSelection.Single(date),
            onSelectionChange = { selection ->
                onDateChange(selection.date)
                isOpen = false
            },
            options = options,
            style = style.calendar,
        )
    }
}
