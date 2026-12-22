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
import com.davils.kiro.ui.components.autocomplete.AutocompleteOptions
import com.davils.kiro.ui.components.autocomplete.AutocompleteStyles
import com.davils.kiro.ui.components.combobox.ComboboxOptions
import com.davils.kiro.ui.components.copyfield.CopyButtonStyles
import com.davils.kiro.ui.components.copyfield.CopyFieldStyles
import com.davils.kiro.ui.components.dateinput.DateGranularity
import com.davils.kiro.ui.components.dateinput.DateInputStyles
import com.davils.kiro.ui.components.dateinput.DateTimeInputOptions
import com.davils.kiro.ui.components.editable.EditableOptions
import com.davils.kiro.ui.components.editable.EditableSize
import com.davils.kiro.ui.components.editable.EditableStyles
import com.davils.kiro.ui.components.tagsinput.TagsInputOptions
import com.davils.kiro.ui.components.tagsinput.TagsInputStyles
import com.davils.kiro.ui.core.Theme

internal fun textEntrySamples(): List<ValueSample> {
    val theme = Theme.light()
    val copyButton = CopyButtonStyles.Default.resolve(theme)
    val copyField = CopyFieldStyles.Default.resolve(theme)
    val editable = EditableStyles.Default.resolve(theme, EditableSize.Default)
    val editing = EditableOptions()
    val tags = TagsInputStyles.Default.resolve(theme)
    val tagging = TagsInputOptions()
    val samples = listOf(
        ValueSample(
            name = "CopyButtonStyle",
            value = copyButton,
            copy = copyButton.copy(),
            changed = copyButton.copy(copiedLabel = "Done"),
        ),
        ValueSample(
            name = "CopyFieldStyle",
            value = copyField,
            copy = copyField.copy(),
            changed = copyField.copy(labelColor = Color.Red),
        ),
        ValueSample(
            name = "EditableStyle",
            value = editable,
            copy = editable.copy(),
            changed = editable.copy(editLabel = "Rename"),
        ),
        ValueSample(
            name = "EditableOptions",
            value = editing,
            copy = editing.copy(),
            changed = editing.copy(hasControls = true),
        ),
        ValueSample(
            name = "TagsInputStyle",
            value = tags,
            copy = tags.copy(),
            changed = tags.copy(clearLabel = "Reset"),
        ),
        ValueSample(
            name = "TagsInputTagStyle",
            value = tags.tag,
            copy = tags.tag.copy(),
            changed = tags.tag.copy(container = Color.Red),
        ),
        ValueSample(
            name = "TagsInputOptions",
            value = tagging,
            copy = tagging.copy(),
            changed = tagging.copy(max = 2),
        ),
    )
    return samples + suggestionAndDateSamples(theme)
}

private fun suggestionAndDateSamples(theme: Theme): List<ValueSample> {
    val autocomplete = AutocompleteStyles.Default.resolve(theme)
    val suggesting = AutocompleteOptions()
    val combobox = ComboboxOptions()
    val date = DateInputStyles.Default.resolve(theme)
    val moments = DateTimeInputOptions()
    return listOf(
        ValueSample(
            name = "AutocompleteStyle",
            value = autocomplete,
            copy = autocomplete.copy(),
            changed = autocomplete.copy(clearLabel = "Empty"),
        ),
        ValueSample(
            name = "AutocompleteOptions",
            value = suggesting,
            copy = suggesting.copy(),
            changed = suggesting.copy(isClearable = true),
        ),
        ValueSample(
            name = "ComboboxOptions",
            value = combobox,
            copy = combobox.copy(),
            changed = combobox.copy(isInvalid = true),
        ),
        ValueSample(
            name = "DateInputStyle",
            value = date,
            copy = date.copy(),
            changed = date.copy(emptyLabel = "Nothing"),
        ),
        ValueSample(
            name = "DateTimeInputOptions",
            value = moments,
            copy = moments.copy(),
            changed = moments.copy(granularity = DateGranularity.Hour),
        ),
    )
}
