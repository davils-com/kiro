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

package com.davils.kiro.ui.components.radiogroup

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.LayoutDirection
import com.davils.kiro.ui.components.Orientation
import com.davils.kiro.ui.components.field.FieldState
import com.davils.kiro.ui.components.field.LocalField
import com.davils.kiro.ui.components.field.fieldControl
import com.davils.kiro.ui.components.field.isWrongInField
import com.davils.kiro.ui.components.primitive.checkColors
import com.davils.kiro.ui.components.primitive.checkedColors
import com.davils.kiro.ui.components.primitive.colorTransition
import com.davils.kiro.ui.components.primitive.disabledAlpha
import com.davils.kiro.ui.components.primitive.interaction.Target
import com.davils.kiro.ui.components.primitive.interaction.animate
import com.davils.kiro.ui.components.primitive.interaction.collectInteractionState
import com.davils.kiro.ui.components.primitive.interaction.pressableCursor
import com.davils.kiro.ui.components.primitive.roving.rovingKeys
import com.davils.kiro.ui.components.primitive.surface.surface
import com.davils.kiro.ui.components.primitive.textfield.disabledAlphaOf
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.accessibility.scaledWithText
import com.davils.kiro.ui.core.focus.focusAnchor
import com.davils.kiro.ui.core.spacing.invoke
import com.davils.kiro.ui.core.style.Border
import com.davils.kiro.ui.core.style.StateColors

/**
 * A group of radio items, of which at most one is selected; [content] adds the items with [RadioGroupItem].
 *
 * The group is one tab stop: the selected item, or the first one while none is selected, takes the focus, and the arrow
 * keys of the [orientation] move the focus to the next enabled item and select it.
 *
 * @param T the type of the values of the items.
 * @param selected the value of the selected item, or `null` while none is selected.
 * @param onSelectedChange called with the value of the item the user selects.
 * @param modifier the modifier of the row or column of the items.
 * @param enabled whether the items can be selected.
 * @param isInvalid whether the selection is invalid, which the items show in their invalid colors.
 * @param orientation whether the items are laid out in a column or in a row.
 * @param style the style of the group; its [RadioStyle.groupGap] spaces the items.
 * @param content adds the items of the group.
 * @since 1.0.0
 */
@Composable
public fun <T> RadioGroup(
    selected: T?,
    onSelectedChange: (T) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    isInvalid: Boolean = false,
    orientation: Orientation = Orientation.Vertical,
    style: RadioStyle = radioStyle(),
    content: @Composable RadioGroupScope<T>.() -> Unit,
) {
    val registry = remember { RadioRegistry<T>() }
    val group = RadioGroupState(
        selected = selected,
        onSelect = onSelectedChange,
        isEnabled = enabled,
        isInvalid = isWrongInField(isInvalid),
        registry = registry,
    )
    val keys = Modifier.rovingKeys(
        orientation = orientation,
        isReversed = LocalLayoutDirection.current == LayoutDirection.Rtl,
        isEnabled = { registry.enabled.toList() },
        current = { registry.values.indexOf(registry.focused ?: selected) },
        onTarget = { index ->
            val value = registry.values[index]
            registry.requested = value
            onSelectedChange(value)
        },
    )
    val arranged = Arrangement.spacedBy(style.groupGap)
    val named = modifier.fieldControl(isInvalid = isInvalid)
    val grouped = named.selectableGroup().then(keys)
    val unbound: @Composable () -> Unit = {
        CompositionLocalProvider(LocalField provides FieldState()) { group.content() }
    }
    when (orientation) {
        Orientation.Vertical -> {
            Column(modifier = grouped, verticalArrangement = arranged) { unbound() }
        }

        Orientation.Horizontal -> {
            Row(
                modifier = grouped,
                horizontalArrangement = arranged,
                verticalAlignment = Alignment.CenterVertically,
            ) { unbound() }
        }
    }
}

/**
 * One radio item of a [RadioGroup]: a circle that shows a dot while its value is the selected one.
 *
 * @param T the type of the values of the group.
 * @param value the value this item stands for.
 * @param modifier the modifier of the circle.
 * @param enabled whether the item can be selected; it cannot while the group is disabled.
 * @param style the style of the item.
 * @since 1.0.0
 */
@Composable
public fun <T> RadioGroupScope<T>.RadioGroupItem(
    value: T,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    style: RadioStyle = radioStyle(),
) {
    val group = this as RadioGroupState<T>
    val registry = group.registry
    val source = remember { MutableInteractionSource() }
    val requester = remember { FocusRequester() }
    val isChecked = group.selected == value
    val isEnabled = enabled && group.isEnabled
    DisposableEffect(value, isEnabled) {
        registry.register(value = value, isEnabled = isEnabled)
        onDispose { registry.unregister(value) }
    }
    LaunchedEffect(registry.requested == value) { if (registry.requested == value) requester.requestFocus() }
    val isFallback = group.selected == null && registry.values.firstOrNull() == value
    val isTabbable = isChecked || isFallback
    val state = source.collectInteractionState(isDisabled = !isEnabled, isInvalid = group.isInvalid)
    val colors = paletteOf(isChecked = isChecked, style = style).animate(
        state = state,
        animation = style.colorAnimation,
    )
    val surface = Modifier.surface(
        shape = CircleShape,
        color = colors.container,
        border = Border(width = style.borderWidth, color = colors.border),
        ring = Border(width = style.ringWidth, color = colors.ring),
    )
    Box(
        modifier = modifier.then(
            Modifier
                .alpha(disabledAlphaOf(isDisabled = !isEnabled, alpha = style.disabledAlpha))
                .size(style.size.scaledWithText())
                .then(surface)
                .focusRequester(requester)
                .onFocusChanged { focus -> if (focus.isFocused) registry.focused = value }
                .focusProperties { canFocus = isTabbable }
                .pressableCursor(enabled = isEnabled)
                .fieldControl { if (isEnabled) group.onSelect(value) }
                .focusAnchor()
                .selectable(
                    selected = isChecked,
                    interactionSource = source,
                    indication = null,
                    enabled = isEnabled,
                    role = Role.RadioButton,
                    onClick = { group.onSelect(value) },
                ),
        ),
        contentAlignment = Alignment.Center,
    ) {
        val size = style.size.scaledWithText()
        Target(drawn = DpSize(width = size, height = size), enabled = isEnabled) { group.onSelect(value) }
        if (isChecked) {
            val dot = Modifier.size(style.dotSize.scaledWithText())
            Box(modifier = dot.surface(shape = CircleShape, color = colors.content))
        }
    }
}

internal fun defaultRadioStyle(theme: Theme): RadioStyle = RadioStyle(
    size = theme.spacing(steps = 4f),
    dotSize = theme.spacing(steps = 2f),
    groupGap = theme.spacing(steps = 2f),
    colors = theme.checkColors(),
    checkedColors = theme.checkedColors(),
    borderWidth = theme.borders.thin,
    ringWidth = theme.focusRing.width,
    disabledAlpha = theme.disabledAlpha,
    colorAnimation = theme.colorTransition(),
)

private fun paletteOf(isChecked: Boolean, style: RadioStyle): StateColors {
    if (isChecked) return style.checkedColors
    return style.colors
}
