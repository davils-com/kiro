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

package com.davils.kiro.ui.components.dateinput

import com.davils.kiro.ui.components.input.fieldColorsOf
import com.davils.kiro.ui.components.primitive.colorTransition
import com.davils.kiro.ui.components.primitive.disabledAlpha
import com.davils.kiro.ui.components.primitive.textStyleOf
import com.davils.kiro.ui.components.texts.ComponentTexts
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.spacing.invoke

private const val PADDING_STEPS: Float = 2f
private const val SEGMENT_STEPS: Float = 6f
private const val TABULAR_NUMBERS: String = "tnum"

internal fun defaultDateInputStyle(theme: Theme): DateInputStyle {
    val colors = theme.colors
    val texts = DateTexts(theme.formats)
    val text = theme.textStyleOf(size = theme.typography.scale.sm)
    return DateInputStyle(
        height = theme.sizes.md.height,
        shape = theme.radii.shape(theme.radii.lg),
        colors = fieldColorsOf(theme),
        borderWidth = theme.borders.thin,
        ringWidth = theme.focusRing.width,
        horizontalPadding = theme.spacing(PADDING_STEPS),
        textStyle = text.copy(fontFeatureSettings = TABULAR_NUMBERS),
        separatorColor = colors.content.subtle,
        placeholderColor = colors.content.subtle,
        segmentMinWidth = theme.spacing(SEGMENT_STEPS),
        segmentHeight = theme.spacing(SEGMENT_STEPS),
        segmentPadding = theme.spacing(1f),
        segmentShape = theme.radii.shape(theme.radii.sm),
        focusColor = colors.accent.solid,
        focusContent = colors.accent.onSolid,
        segmentLabel = texts::label,
        segmentPlaceholder = texts::placeholder,
        emptyLabel = ComponentTexts.dateInput.empty.text(theme.formats),
        disabledAlpha = theme.disabledAlpha,
        colorAnimation = theme.colorTransition(),
    )
}
