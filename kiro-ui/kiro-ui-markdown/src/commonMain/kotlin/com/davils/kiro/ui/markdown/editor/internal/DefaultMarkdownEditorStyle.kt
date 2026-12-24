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

package com.davils.kiro.ui.markdown.editor.internal

import androidx.compose.foundation.layout.PaddingValues
import com.davils.kiro.ui.code.codeeditor.CodeEditorStyleKey
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.spacing.invoke
import com.davils.kiro.ui.core.style.Border
import com.davils.kiro.ui.core.typography.textStyleOf
import com.davils.kiro.ui.markdown.editor.MarkdownEditorStyle
import com.davils.kiro.ui.markdown.view.MarkdownStyleKey

private const val HEIGHT_STEPS: Float = 112f
private const val SPLIT_STEPS: Float = 160f

internal fun defaultMarkdownEditorStyle(theme: Theme): MarkdownEditorStyle {
    val editor = theme.components.resolve(CodeEditorStyleKey, theme).resolve(theme)
    val height = theme.spacing(HEIGHT_STEPS)
    return MarkdownEditorStyle(
        editor = editor.copy(minHeight = height, maxHeight = height),
        preview = theme.components.resolve(MarkdownStyleKey, theme).resolve(theme),
        previewShape = editor.block.shape,
        previewBackground = theme.colors.surface.raised,
        previewBorder = Border(width = theme.borders.thin, color = theme.colors.stroke.default),
        previewPadding = PaddingValues(theme.spacing(steps = 4f)),
        emptyStyle = theme.textStyleOf(size = theme.typography.scale.sm),
        emptyColor = theme.colors.content.subtle,
        height = height,
        splitWidth = theme.spacing(SPLIT_STEPS),
        gap = theme.spacing(steps = 2f),
        toolbarGap = theme.spacing(steps = 1f),
    )
}
