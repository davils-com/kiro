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

package com.davils.kiro.ui.markdown.view.internal

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.BaselineShift
import androidx.compose.ui.unit.em
import com.davils.kiro.ui.components.checkbox.CheckboxStyleKey
import com.davils.kiro.ui.components.prose.ProseStyleKey
import com.davils.kiro.ui.components.table.TableStyleKey
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.color.StatusColor
import com.davils.kiro.ui.core.spacing.invoke
import com.davils.kiro.ui.core.typography.TextSize
import com.davils.kiro.ui.core.typography.textStyleOf
import com.davils.kiro.ui.icons.IconGraphic
import com.davils.kiro.ui.icons.lucide.Info
import com.davils.kiro.ui.icons.lucide.Lightbulb
import com.davils.kiro.ui.icons.lucide.Lucide
import com.davils.kiro.ui.icons.lucide.MessageSquareExclamationPoint
import com.davils.kiro.ui.icons.lucide.OctagonExclamationPoint
import com.davils.kiro.ui.icons.lucide.TriangleExclamationPoint
import com.davils.kiro.ui.icons.lucide.Undo2
import com.davils.kiro.ui.markdown.document.CalloutKind
import com.davils.kiro.ui.markdown.texts.MarkdownTexts
import com.davils.kiro.ui.markdown.view.CalloutStyle
import com.davils.kiro.ui.markdown.view.MarkdownStyle

private const val CELL_WIDTH_STEPS: Float = 96f
private const val REFERENCE_SIZE: Float = 0.75f

internal fun defaultMarkdownStyle(theme: Theme): MarkdownStyle {
    val scale = theme.typography.scale
    val prose = theme.components.resolve(ProseStyleKey, theme).resolve(theme)
    return MarkdownStyle(
        prose = prose,
        heading5Style = smallHeadingOf(theme = theme, size = scale.base),
        heading6Style = smallHeadingOf(theme = theme, size = scale.sm),
        table = theme.components.resolve(TableStyleKey, theme).resolve(theme),
        cellMaxWidth = theme.spacing(CELL_WIDTH_STEPS),
        checkbox = theme.components.resolve(CheckboxStyleKey, theme).resolve(theme),
        callouts = calloutsOf(theme),
        calloutShape = theme.radii.shape(theme.radii.lg),
        calloutPadding = theme.spacing(steps = 4f),
        calloutGap = theme.spacing(steps = 2f),
        calloutTitleStyle = theme.textStyleOf(size = scale.base, weight = FontWeight.SemiBold),
        imageShape = theme.radii.shape(theme.radii.md),
        imageGap = theme.spacing(steps = 2f),
        sourceStyle = theme.textStyleOf(size = scale.sm, family = theme.typography.families.mono),
        sourceColor = theme.colors.content.subtle,
        footnoteTitleStyle = theme.textStyleOf(size = scale.sm, weight = FontWeight.SemiBold),
        footnoteStyle = theme.textStyleOf(size = scale.sm),
        footnoteBackIcon = Lucide.Undo2,
        referenceStyle = SpanStyle(
            color = prose.linkColor,
            fontSize = REFERENCE_SIZE.em,
            baselineShift = BaselineShift.Superscript,
        ),
        label = MarkdownTexts.document.label.text(theme.formats),
    )
}

private fun smallHeadingOf(theme: Theme, size: TextSize): TextStyle = theme.textStyleOf(
    size = size,
    weight = FontWeight.SemiBold,
    lineHeight = theme.typography.leading.tight,
    family = theme.typography.families.heading,
)

private fun calloutsOf(theme: Theme): Map<CalloutKind, CalloutStyle> {
    val accent = theme.colors.accent
    val status = theme.colors.status
    return mapOf(
        CalloutKind.Note to calloutOf(icon = Lucide.Info, status = status.info),
        CalloutKind.Tip to calloutOf(icon = Lucide.Lightbulb, status = status.success),
        CalloutKind.Important to
            calloutOf(icon = Lucide.MessageSquareExclamationPoint, color = accent.content, background = accent.soft),
        CalloutKind.Warning to calloutOf(icon = Lucide.TriangleExclamationPoint, status = status.warning),
        CalloutKind.Caution to calloutOf(icon = Lucide.OctagonExclamationPoint, status = status.critical),
    )
}

private fun calloutOf(icon: IconGraphic, status: StatusColor): CalloutStyle =
    calloutOf(icon = icon, color = status.content, background = status.soft)

private fun calloutOf(icon: IconGraphic, color: Color, background: Color): CalloutStyle =
    CalloutStyle(icon = icon, color = color, background = background)
