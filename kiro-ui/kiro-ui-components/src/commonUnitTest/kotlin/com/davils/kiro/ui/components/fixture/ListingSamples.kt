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

package com.davils.kiro.ui.components.fixture

import androidx.compose.ui.graphics.Color
import com.davils.kiro.ui.components.listbox.ListboxSize
import com.davils.kiro.ui.components.listbox.ListboxStyles
import com.davils.kiro.ui.components.minicalendar.MiniCalendarStyles
import com.davils.kiro.ui.components.pinlist.PinListStyles
import com.davils.kiro.ui.components.sortablelist.SortableListStyles
import com.davils.kiro.ui.components.steps.StepsSize
import com.davils.kiro.ui.components.steps.StepsStyles
import com.davils.kiro.ui.core.Theme

internal fun listingSamples(): List<ValueSample> {
    val theme = Theme.light()
    val listbox = ListboxStyles.Default.resolve(theme, ListboxSize.Default)
    val sortable = SortableListStyles.Default.resolve(theme)
    val pins = PinListStyles.Default.resolve(theme)
    val steps = StepsStyles.Default.resolve(theme, StepsSize.Default)
    val days = MiniCalendarStyles.Default.resolve(theme)
    return listOf(
        ValueSample(
            name = "ListboxStyle",
            value = listbox,
            copy = listbox.copy(),
            changed = listbox.copy(emptyText = "Nothing here"),
        ),
        ValueSample(
            name = "SortableListStyle",
            value = sortable,
            copy = sortable.copy(),
            changed = sortable.copy(grabbedColor = Color.Red),
        ),
        ValueSample(
            name = "PinListStyle",
            value = pins,
            copy = pins.copy(),
            changed = pins.copy(pinnedLabel = "Kept"),
        ),
        ValueSample(
            name = "StepsStyle",
            value = steps,
            copy = steps.copy(),
            changed = steps.copy(currentLabel = "Now"),
        ),
        ValueSample(
            name = "MiniCalendarStyle",
            value = days,
            copy = days.copy(),
            changed = days.copy(todayLabel = "This day"),
        ),
    )
}
