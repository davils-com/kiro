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

package com.davils.kiro.ui.media.device

import androidx.compose.runtime.Immutable
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import com.davils.kiro.ui.core.style.Border

@Immutable
internal class PhoneLook(
    val width: Dp,
    val aspectRatio: Float,
    val bodyColor: Color,
    val bodyBorder: Border,
    val bezel: Float,
    val cornerRadius: Float,
    val screenColor: Color,
    val screenBorder: Border,
    val cutoutColor: Color,
    val cutout: Size,
    val cutoutTop: Float,
    val buttonColor: Color,
    val buttonDepth: Float,
    val buttons: List<PhoneButton>,
)
