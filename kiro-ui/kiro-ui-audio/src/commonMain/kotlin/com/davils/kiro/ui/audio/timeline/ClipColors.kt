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

package com.davils.kiro.ui.audio.timeline

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance

private const val GLARE: Float = 0.05f

internal fun AudioClipStyle.tintOf(clip: Clip): Color = tints[clip.tint.mod(tints.size)]

internal fun AudioClipStyle.nameOf(clip: Clip): Color {
    val tint = tintOf(clip).luminance() + GLARE
    val isDarkClearer = tint / (darkName.luminance() + GLARE) > (lightName.luminance() + GLARE) / tint
    return darkName.takeIf { isDarkClearer } ?: lightName
}
