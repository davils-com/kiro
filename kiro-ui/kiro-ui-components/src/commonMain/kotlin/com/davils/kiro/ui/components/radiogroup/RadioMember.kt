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
import androidx.compose.foundation.selection.selectable
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.semantics.Role
import com.davils.kiro.ui.components.field.fieldControl
import com.davils.kiro.ui.core.focus.focusAnchor
import com.davils.kiro.ui.core.state.pressableCursor

internal class RadioMember(
    private val item: RadioItem,
    private val registry: RadioRegistry,
    private val selected: Any?,
    val isEnabled: Boolean,
) {
    val isSelected: Boolean = selected == item.value

    val select: () -> Unit = { registry.choose(item) }

    @Composable
    fun control(source: MutableInteractionSource): Modifier = Modifier
        .then(RadioItemElement(item))
        .focusRequester(item.requester)
        .onFocusChanged { focus -> item.isFocused = focus.isFocused }
        .focusProperties { canFocus = registry.isStop(item = item, selected = selected) }
        .pressableCursor(enabled = isEnabled)
        .fieldControl { if (isEnabled) select() }
        .focusAnchor()
        .selectable(
            selected = isSelected,
            interactionSource = source,
            indication = null,
            enabled = isEnabled,
            role = Role.RadioButton,
            onClick = select,
        )
}

@Composable
internal fun <T> RadioGroupState<T>.memberOf(value: T, enabled: Boolean): RadioMember {
    val item = remember(value) { RadioItem(value) }
    item.isEnabled = enabled && isEnabled
    item.onSelect = { onSelect(value) }
    return RadioMember(item = item, registry = registry, selected = selected, isEnabled = item.isEnabled)
}
