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

package com.davils.kiro.gallery.page

import androidx.compose.ui.graphics.Color
import com.davils.kiro.ui.core.Theme

internal data class CodePalette(
    val comment: Color,
    val text: Color,
    val annotation: Color,
    val number: Color,
    val keyword: Color,
    val type: Color,
) {
    val literals: List<Color> get() = listOf(comment, text, annotation, number)
}

internal fun codePaletteOf(theme: Theme): CodePalette {
    val colors = theme.colors
    val status = colors.status
    return CodePalette(
        comment = colors.content.subtle,
        text = status.success.content,
        annotation = status.warning.content,
        number = status.warning.content,
        keyword = colors.accent.content,
        type = status.info.content,
    )
}
