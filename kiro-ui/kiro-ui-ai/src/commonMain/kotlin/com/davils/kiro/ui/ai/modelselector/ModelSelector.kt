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

package com.davils.kiro.ui.ai.modelselector

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.davils.kiro.ui.ai.picker.PickerDefaults
import com.davils.kiro.ui.ai.picker.PickerDialog
import com.davils.kiro.ui.ai.picker.PickerEntry
import com.davils.kiro.ui.ai.picker.PickerLook
import com.davils.kiro.ui.ai.texts.AiTexts
import com.davils.kiro.ui.components.IconPlacement
import com.davils.kiro.ui.components.button.Button
import com.davils.kiro.ui.components.button.ButtonSize
import com.davils.kiro.ui.components.button.ButtonStyleKey
import com.davils.kiro.ui.components.button.ButtonVariant
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.accessibility.scaledWithText
import com.davils.kiro.ui.icons.lucide.ChevronDown
import com.davils.kiro.ui.icons.lucide.Lucide

/**
 * Shows a dialog that lists the models the caller offers, grouped and searchable, and reports the one picked.
 *
 * The search field holds the focus: typing filters the list by name, group and keywords, the arrow keys move the
 * highlight, which a screen reader says, Enter picks the highlighted model and Escape closes the dialog. Picking a
 * model closes the dialog too.
 *
 * @param open whether the dialog is shown.
 * @param onOpenChange called with `false` when the dialog wants to close.
 * @param models the models to offer, listed in this order under their groups.
 * @param selected the [ModelOption.id] of the chosen model, which is marked, or `null` for none.
 * @param onSelect called with the model that was picked.
 * @param modifier the modifier of the dialog.
 * @param style the look and the texts of the selector.
 * @param logo shows the logo of a model in a square at the start of its row, or `null` for no logos.
 * @since 1.0.0
 */
@Composable
public fun ModelSelector(
    open: Boolean,
    onOpenChange: (Boolean) -> Unit,
    models: List<ModelOption>,
    selected: String?,
    onSelect: (ModelOption) -> Unit,
    modifier: Modifier = Modifier,
    style: ModelSelectorStyle = modelSelectorStyle(),
    logo: (@Composable (ModelOption) -> Unit)? = null,
) {
    val byId = models.associateBy { model -> model.id }
    val entries = models.map { model ->
        PickerEntry(key = model.id, label = model.label, group = model.group, terms = model.keywords)
    }
    PickerDialog(
        open = open,
        onOpenChange = onOpenChange,
        entries = entries,
        selected = selected,
        onSelect = { key -> onSelect(byId.getValue(key)) },
        modifier = modifier,
        look = lookOf(style),
    ) { key ->
        val model = byId.getValue(key)
        logo?.let { draw ->
            Box(modifier = Modifier.size(style.logoSize.scaledWithText()), contentAlignment = Alignment.Center) {
                draw(model)
            }
        }
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.Center) {
            Text(text = model.label, style = style.textStyle, color = style.textColor)
            model.description?.let { line ->
                Text(text = line, style = style.descriptionStyle, color = style.descriptionColor)
            }
        }
    }
}

/**
 * A button that shows the chosen model and opens a [ModelSelector], such as in the toolbar of a prompt input.
 *
 * @param onClick called when the button is pressed, usually to open the selector.
 * @param selected the chosen model, or `null` to show the title of the selector instead.
 * @param modifier the modifier of the button.
 * @param enabled whether the button can be pressed.
 * @param style the look and the texts of the selector.
 * @since 1.0.0
 */
@Composable
public fun ModelSelectorTrigger(
    onClick: () -> Unit,
    selected: ModelOption?,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    style: ModelSelectorStyle = modelSelectorStyle(),
) {
    Button(
        onClick = onClick,
        modifier = modifier,
        variant = ButtonVariant.Ghost,
        size = ButtonSize.Sm,
        enabled = enabled,
        style = style.trigger,
    ) {
        Text(selected?.label ?: style.title)
        Icon(style.triggerIcon, IconPlacement.Trailing)
    }
}

internal fun lookOf(style: ModelSelectorStyle): PickerLook = PickerLook(
    dialog = style.dialog,
    search = style.search,
    listMaxHeight = style.listMaxHeight,
    listGap = style.listGap,
    headingStyle = style.headingStyle,
    headingColor = style.headingColor,
    headingPadding = style.headingPadding,
    rowShape = style.rowShape,
    rowHeight = style.rowHeight,
    rowPadding = style.rowPadding,
    rowGap = style.rowGap,
    rowHighlight = style.rowHighlight,
    checkIcon = style.checkIcon,
    checkColor = style.checkColor,
    iconSize = style.iconSize,
    focusRing = style.focusRing,
    emptyStyle = style.emptyStyle,
    emptyColor = style.emptyColor,
    title = style.title,
    placeholder = style.placeholder,
    emptyText = style.emptyText,
    results = style.results,
)

internal fun defaultModelSelectorStyle(theme: Theme): ModelSelectorStyle {
    val parts = PickerDefaults(theme)
    val formats = theme.formats
    return ModelSelectorStyle(
        dialog = parts.dialog,
        search = parts.search,
        listMaxHeight = parts.listMaxHeight,
        listGap = parts.listGap,
        headingStyle = parts.headingStyle,
        headingColor = parts.headingColor,
        headingPadding = parts.headingPadding,
        rowShape = parts.rowShape,
        rowHeight = parts.rowHeight,
        rowPadding = parts.rowPadding,
        rowGap = parts.rowGap,
        rowHighlight = parts.rowHighlight,
        textStyle = parts.textStyle,
        textColor = parts.textColor,
        descriptionStyle = parts.descriptionStyle,
        descriptionColor = parts.descriptionColor,
        checkIcon = parts.checkIcon,
        checkColor = parts.checkColor,
        iconSize = parts.iconSize,
        focusRing = parts.focusRing,
        emptyStyle = parts.emptyStyle,
        emptyColor = parts.emptyColor,
        title = AiTexts.modelSelector.title.text(formats),
        placeholder = AiTexts.modelSelector.placeholder.text(formats),
        emptyText = AiTexts.modelSelector.empty.text(formats),
        results = ModelResults(formats),
        logoSize = theme.sizes.md.icon,
        trigger = theme.components.resolve(ButtonStyleKey, theme).resolve(theme, ButtonVariant.Ghost, ButtonSize.Sm),
        triggerIcon = Lucide.ChevronDown,
    )
}
