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

package com.davils.kiro.ui.components.field

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.davils.kiro.ui.components.label.Label
import com.davils.kiro.ui.components.label.LabelStyle
import com.davils.kiro.ui.components.label.labelStyle

/**
 * A small control with its label beside it, such as a checkbox, a switch or an item of a radio group.
 *
 * A screen reader says the label as the name of the control, and a click on the label uses the control. For a field
 * with a description or an error take a [Field].
 *
 * @param label the label of the control.
 * @param modifier the modifier of the row.
 * @param isDisabled whether the label is faded; the control itself is disabled through its own parameter.
 * @param style the style of the label; its [LabelStyle.gap] spaces the control and the label.
 * @param control the control, in front of the label.
 * @since 1.0.0
 */
@Composable
public fun LabelledControl(
    label: String,
    modifier: Modifier = Modifier,
    isDisabled: Boolean = false,
    style: LabelStyle = labelStyle(),
    control: @Composable () -> Unit,
) {
    val bond = remember { FieldBond() }
    bond.label = label
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(style.gap),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        CompositionLocalProvider(
            LocalField provides FieldState(isDisabled = isDisabled, bond = bond),
            content = control,
        )
        Label(text = label, modifier = Modifier.activating(bond), isDisabled = isDisabled, style = style)
    }
}
