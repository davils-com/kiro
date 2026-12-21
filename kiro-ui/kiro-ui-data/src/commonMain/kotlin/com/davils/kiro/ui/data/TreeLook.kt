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

package com.davils.kiro.ui.data

import androidx.compose.animation.core.AnimationSpec
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import com.davils.kiro.ui.core.style.Border
import com.davils.kiro.ui.core.style.StateColors
import com.davils.kiro.ui.icons.IconGraphic

@Immutable
internal class TreeLook(
    val rowHeight: Dp,
    val indent: Dp,
    val padding: Dp,
    val gap: Dp,
    val shape: Shape,
    val colors: StateColors,
    val selectedColors: StateColors,
    val colorAnimation: AnimationSpec<Color>,
    val textStyle: TextStyle,
    val guide: Border,
    val chevron: IconGraphic,
    val chevronSize: Dp,
    val chevronColor: Color,
    val chevronTurn: Float,
    val chevronAnimation: AnimationSpec<Float>,
    val loadingColor: Color,
    val texts: TreeTexts,
)
