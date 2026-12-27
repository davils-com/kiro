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

package com.davils.kiro.ui.components.listbox

import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.selection.toggleable
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.CollectionInfo
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.collectionInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import com.davils.kiro.ui.components.field.fieldControl
import com.davils.kiro.ui.components.primitive.interaction.animateColor
import com.davils.kiro.ui.components.primitive.interaction.collectInteractionState
import com.davils.kiro.ui.components.primitive.interaction.focusOutline
import com.davils.kiro.ui.components.primitive.interaction.rememberFocusGate
import com.davils.kiro.ui.components.primitive.item.ItemKey
import com.davils.kiro.ui.components.primitive.item.itemKeysOf
import com.davils.kiro.ui.components.primitive.item.rememberPerItem
import com.davils.kiro.ui.components.primitive.surface.surface
import com.davils.kiro.ui.components.primitive.textfield.disabledAlphaOf
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.core.accessibility.scaledWithText
import com.davils.kiro.ui.core.content.LocalContentColor
import com.davils.kiro.ui.core.content.LocalTextStyle
import com.davils.kiro.ui.core.focus.focusAnchor
import com.davils.kiro.ui.core.layout.naturalWidth
import com.davils.kiro.ui.core.state.pressableCursor
import com.davils.kiro.ui.core.state.resolve
import com.davils.kiro.ui.icons.Icon
import com.davils.kiro.ui.icons.IconStyle
import com.davils.kiro.ui.icons.LocalIconStyle
import kotlinx.coroutines.delay
import kotlin.time.Duration

/**
 * A list of options that stays on the page, of which one or several are chosen.
 *
 * Use it where the options should be seen at once, such as in a settings panel or beside a preview; a select hides
 * them until it is opened. The listbox takes the focus once: the arrow keys move through the options and skip those
 * that are disabled, Home and End go to the first and the last, typed letters go to the option that starts with them,
 * and Space or Enter chooses the option the keyboard is on. With [isMultiple] an option is toggled, Shift with an arrow
 * key chooses the range from where the selection began, and Ctrl or Cmd with A chooses every option. With more than one
 * column the options form a grid, in which the arrow keys left and right move along a row. A listbox that is longer
 * than its place belongs into a scroll area.
 *
 * @param T the type of the values of the options.
 * @param selected the values of the chosen options.
 * @param onSelectedChange called with the new selection when an option is chosen or released.
 * @param modifier the modifier of the listbox.
 * @param isMultiple whether several options can be chosen at once; otherwise choosing one releases the other.
 * @param columns the number of options in a row.
 * @param enabled whether an option can be chosen.
 * @param style the look and the texts of the listbox; `listboxStyle(ListboxSize.Sm)` gives another size.
 * @param content the options, groups and slots, declared in the scope with [ListboxScope.option].
 * @since 1.0.0
 */
@Composable
public fun <T> Listbox(
    selected: Set<T>,
    onSelectedChange: (Set<T>) -> Unit,
    modifier: Modifier = Modifier,
    isMultiple: Boolean = false,
    columns: Int = 1,
    enabled: Boolean = true,
    style: ListboxStyle = listboxStyle(),
    content: ListboxScope<T>.() -> Unit,
) {
    val scope = ListboxScopeImpl<T>().apply(content)
    val model = ListboxModel(
        sections = scope.sections,
        columns = columns.coerceAtLeast(minimumValue = 1),
        isMultiple = isMultiple,
        isEnabled = enabled,
    )
    val places = itemKeysOf(model.options.map { option -> option.value })
    val cursor = remember { ListboxCursor() }
    cursor.bind(keys = places, flags = model.flags)
    val requesters = rememberPerItem(places) { FocusRequester() }
    val keys = ListboxKeys(
        model = model,
        cursor = cursor,
        selected = selected,
        isReversed = LocalLayoutDirection.current == LayoutDirection.Rtl,
        onSelect = onSelectedChange,
    )
    CursorEffects(cursor = cursor, requesters = requesters, reset = style.typeaheadReset)
    val tabbable = model.tabbable(focused = cursor.focused, selected = selected)
    val option: @Composable RowScope.(Int) -> Unit = { index ->
        Option(
            option = model.options[index],
            state = model.stateOf(index = index, selected = selected, tabbable = tabbable),
            style = style,
            modifier = Modifier
                .weight(1f)
                .focusRequester(requesters[index])
                .onFocusChanged { focus -> if (focus.isFocused) cursor.reach(index) },
            indicator = scope.indicator,
            onSelect = {
                cursor.anchor = index
                onSelectedChange(model.selection.chosen(selected = selected, index = index))
            },
        )
    }
    val frame = Modifier
        .naturalWidth()
        .fieldControl()
        .selectableGroup()
        .semantics { collectionInfo = CollectionInfo(rowCount = model.grid.rowCount, columnCount = model.columns) }
        .onFocusChanged { focus -> cursor.isInside = focus.hasFocus }
        .onPreviewKeyEvent(keys::handle)
        .surface(shape = style.shape, color = style.containerColor, border = style.border)
        .padding(style.padding)
    Column(modifier = modifier.then(frame), verticalArrangement = Arrangement.spacedBy(style.gap)) {
        if (model.options.isEmpty()) EmptyOptions(style = style, content = scope.empty)
        model.sections.forEachIndexed { place, section ->
            section.label?.let { label -> GroupLabel(text = label, isFirst = place == 0, style = style) }
            OptionRows(
                section = section,
                places = places,
                columns = model.columns,
                gap = style.gap,
                option = option,
            )
        }
    }
}

@Composable
private fun CursorEffects(cursor: ListboxCursor, requesters: List<FocusRequester>, reset: Duration) {
    val requested = cursor.requested
    LaunchedEffect(requested) {
        requested?.let { index -> requesters.getOrNull(index)?.requestFocus() }
        cursor.requested = null
    }
    LaunchedEffect(key1 = cursor.typed, key2 = reset) {
        if (cursor.typed.isNotEmpty()) {
            delay(reset)
            cursor.typed = ""
        }
    }
}

@Composable
private fun <T> OptionRows(
    section: ListboxSection<T>,
    places: List<ItemKey>,
    columns: Int,
    gap: Dp,
    option: @Composable RowScope.(Int) -> Unit,
) {
    section.options.indices.chunked(columns).forEach { cells ->
        key(places[section.start + cells.first()]) {
            Row(horizontalArrangement = Arrangement.spacedBy(gap)) {
                cells.forEach { cell ->
                    val index = section.start + cell
                    key(places[index]) { option(index) }
                }
                repeat(columns - cells.size) { Spacer(modifier = Modifier.weight(1f)) }
            }
        }
    }
}

@Composable
private fun EmptyOptions(style: ListboxStyle, content: (@Composable () -> Unit)?) {
    val box = Modifier
        .heightIn(min = style.optionHeight.scaledWithText())
        .padding(horizontal = style.optionPadding, vertical = style.optionVerticalPadding)
    Box(modifier = box, contentAlignment = Alignment.CenterStart) {
        content?.invoke() ?: Text(text = style.emptyText, style = style.emptyStyle, color = style.emptyColor)
    }
}

@Composable
private fun GroupLabel(text: String, isFirst: Boolean, style: ListboxStyle) {
    val above = style.groupGap.takeUnless { isFirst } ?: style.optionVerticalPadding
    Text(
        text = text,
        modifier = Modifier.padding(start = style.optionPadding, end = style.optionPadding, top = above),
        style = style.groupLabelStyle,
        color = style.groupLabelColor,
    )
}

@Composable
private fun <T> Option(
    option: ListboxOption<T>,
    state: ListboxOptionState,
    style: ListboxStyle,
    modifier: Modifier,
    indicator: (@Composable () -> Unit)?,
    onSelect: () -> Unit,
) {
    val gate = rememberFocusGate()
    val source = remember { MutableInteractionSource() }
    val interaction = source.collectInteractionState(isDisabled = !state.isEnabled, isSelected = state.isSelected)
    val container by animateColor(
        targetValue = style.optionColor.resolve(interaction),
        animationSpec = style.colorAnimation,
    )
    val content by animateColor(
        targetValue = style.contentColor.resolve(interaction),
        animationSpec = style.colorAnimation,
    )
    val outline = Modifier.focusOutline(
        source = source,
        shape = style.optionShape,
        color = style.outline.color,
        width = style.outline.width,
    )
    val look = Modifier
        .alpha(disabledAlphaOf(isDisabled = !state.isEnabled, alpha = style.disabledAlpha))
        .heightIn(min = style.optionHeight.scaledWithText())
        .surface(shape = style.optionShape, color = container)
        .then(outline)
        .then(gate.item(state.isTabbable && state.isEnabled))
        .hoverable(interactionSource = source, enabled = state.isEnabled)
        .pressableCursor(enabled = state.isEnabled)
        .focusAnchor()
        .then(choosingOf(state = state, source = source, onSelect = gate.first(onSelect)))
        .padding(horizontal = style.optionPadding, vertical = style.optionVerticalPadding)
    Row(
        modifier = modifier.then(look),
        horizontalArrangement = Arrangement.spacedBy(style.contentGap),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        CompositionLocalProvider(
            LocalContentColor provides content,
            LocalTextStyle provides style.textStyle,
            LocalIconStyle provides IconStyle(size = style.iconSize),
        ) {
            option.icon?.let { icon -> Icon(icon = icon, contentDescription = null) }
            Column(modifier = Modifier.weight(1f)) {
                Text(text = option.label)
                option.description?.let { description ->
                    Text(text = description, style = style.descriptionStyle, color = style.descriptionColor)
                }
            }
            option.shortcut?.let { shortcut ->
                Text(text = shortcut, style = style.shortcutStyle, color = style.shortcutColor)
            }
            Box(modifier = Modifier.size(style.iconSize.scaledWithText()), contentAlignment = Alignment.Center) {
                if (state.isSelected) indicator?.invoke() ?: Indicator(style = style)
            }
        }
    }
}

@Composable
private fun Indicator(style: ListboxStyle) {
    Icon(
        icon = style.indicatorIcon,
        contentDescription = null,
        style = IconStyle(size = style.iconSize, color = style.indicatorColor),
    )
}

private fun choosingOf(state: ListboxOptionState, source: MutableInteractionSource, onSelect: () -> Unit): Modifier {
    if (state.isMultiple) {
        return Modifier.toggleable(
            value = state.isSelected,
            interactionSource = source,
            indication = null,
            enabled = state.isEnabled,
            role = Role.Checkbox,
            onValueChange = { onSelect() },
        )
    }
    return Modifier.selectable(
        selected = state.isSelected,
        interactionSource = source,
        indication = null,
        enabled = state.isEnabled,
        role = Role.RadioButton,
        onClick = onSelect,
    )
}
