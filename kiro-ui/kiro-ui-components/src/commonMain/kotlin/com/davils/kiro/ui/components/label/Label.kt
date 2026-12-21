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

package com.davils.kiro.ui.components.label

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.text.font.FontWeight
import com.davils.kiro.ui.components.primitive.disabledAlpha
import com.davils.kiro.ui.components.primitive.layout.lineBox
import com.davils.kiro.ui.components.primitive.textStyleOf
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.accessibility.linesScaledWithText
import com.davils.kiro.ui.core.spacing.invoke

/**
 * Shows a label on a single line, such as the name of a form control.
 *
 * @param text the text of the label.
 * @param modifier the modifier of the label.
 * @param isDisabled whether the control of the label is disabled, which draws the label with the disabled alpha of
 * its style.
 * @param style the style of the label.
 * @since 1.0.0
 */
@Composable
public fun Label(
    text: String,
    modifier: Modifier = Modifier,
    isDisabled: Boolean = false,
    style: LabelStyle = labelStyle(),
) {
    val alpha = alphaOf(isDisabled = isDisabled, style = style)
    Text(
        text = text,
        modifier = modifier.alpha(alpha).lineBox(style.textStyle),
        style = style.textStyle,
        maxLines = 1.linesScaledWithText(),
    )
}

internal fun defaultLabelStyle(theme: Theme): LabelStyle = LabelStyle(
    textStyle = theme.textStyleOf(
        size = theme.typography.scale.sm,
        weight = FontWeight.Medium,
        lineHeight = theme.typography.leading.none,
    ),
    disabledAlpha = theme.disabledAlpha,
    gap = theme.spacing(steps = 2f),
)

private fun alphaOf(isDisabled: Boolean, style: LabelStyle): Float {
    if (!isDisabled) return 1f
    return style.disabledAlpha
}
