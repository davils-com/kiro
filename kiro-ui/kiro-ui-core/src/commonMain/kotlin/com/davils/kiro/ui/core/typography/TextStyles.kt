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

package com.davils.kiro.ui.core.typography

import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.unit.TextUnit
import com.davils.kiro.ui.core.Theme
import com.davils.kore.core.annotation.DavilsInternal

/**
 * Builds a text style from the tokens of this theme, whose text is centered in its line.
 *
 * @param size the size of the text.
 * @param weight the weight of the text.
 * @param lineHeight the height of a line, by default the one of [size].
 * @param family the font of the text, by default the sans font of the theme.
 * @return the text style.
 * @since 1.0.0
 */
@DavilsInternal
public fun Theme.textStyleOf(
    size: TextSize,
    weight: FontWeight = FontWeight.Normal,
    lineHeight: TextUnit = size.lineHeight,
    family: FontFamily = typography.families.sans,
): TextStyle = TextStyle(
    fontFamily = family,
    fontSize = size.fontSize,
    lineHeight = lineHeight,
    fontWeight = weight,
    lineHeightStyle = LineHeightStyle(alignment = LineHeightStyle.Alignment.Center, trim = LineHeightStyle.Trim.None),
)
