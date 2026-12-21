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

package com.davils.kiro.ui.ai.subagent

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import com.davils.kiro.ui.ai.RunState
import com.davils.kiro.ui.ai.disclosure.Disclosure
import com.davils.kiro.ui.ai.disclosure.RunStateLook
import com.davils.kiro.ui.ai.disclosure.StateMark
import com.davils.kiro.ui.ai.disclosure.announcedOnChange
import com.davils.kiro.ui.ai.disclosure.defaultDisclosureStyle
import com.davils.kiro.ui.ai.disclosure.startRule
import com.davils.kiro.ui.components.badge.Badge
import com.davils.kiro.ui.components.badge.BadgeStyles
import com.davils.kiro.ui.components.badge.BadgeVariant
import com.davils.kiro.ui.components.primitive.surface.surface
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.accessibility.scaledWithText
import com.davils.kiro.ui.core.spacing.invoke
import com.davils.kiro.ui.core.style.Border
import com.davils.kiro.ui.icons.Icon
import com.davils.kiro.ui.icons.IconStyle
import com.davils.kiro.ui.icons.lucide.Bot
import com.davils.kiro.ui.icons.lucide.Lucide

/**
 * Shows the work an assistant handed to a subagent in a card that folds: a header with the name and the task of the
 * subagent and a badge of its state and, while expanded, the work of the subagent behind a line, such as its tool
 * calls and its reasoning.
 *
 * The badge is said to a screen reader when the state changes.
 *
 * @param name the name of the subagent.
 * @param task what the subagent was asked to do, below its name, or an empty text for none.
 * @param state the state of the work.
 * @param expanded whether the work is shown.
 * @param onExpandedChange called with the new value when the header asks to show or hide the work.
 * @param modifier the modifier of the card, which fills the width of its parent.
 * @param style the look and the texts of the subagent, by default those of its [state].
 * @param content the work of the subagent, one part below the other.
 * @since 1.0.0
 */
@Composable
public fun Subagent(
    name: String,
    task: String,
    state: RunState,
    expanded: Boolean,
    onExpandedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    style: SubagentStyle = subagentStyle(state),
    content: @Composable ColumnScope.() -> Unit,
) {
    val icon = IconStyle(size = style.iconSize.scaledWithText())
    Disclosure(
        expanded = expanded,
        onExpandedChange = onExpandedChange,
        style = style.disclosure,
        modifier = modifier.then(
            Modifier
                .surface(shape = style.shape, color = style.container, border = style.border)
                .padding(horizontal = style.padding, vertical = style.padding / 2),
        ),
        header = {
            Icon(icon = style.icon, contentDescription = null, style = icon)
            Column(modifier = Modifier.weight(1f)) {
                Text(text = name, style = style.nameStyle)
                if (task.isNotEmpty()) Text(text = task, style = style.taskStyle, color = style.taskColor)
            }
            Badge(modifier = Modifier.announcedOnChange(style.stateLabel), style = style.stateBadge) {
                val color = style.stateColor
                StateMark(icon = style.stateIcon, color = color, size = style.iconSize, spin = style.stateSpin)
                Text(text = style.stateLabel)
            }
        },
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = style.indent, bottom = style.padding / 2)
                .startRule(style.line)
                .padding(start = style.linePadding),
            verticalArrangement = Arrangement.spacedBy(style.workGap),
            content = content,
        )
    }
}

internal fun defaultSubagentStyle(theme: Theme, state: RunState): SubagentStyle {
    val size = theme.sizes.sm
    val scale = theme.typography.scale
    val sans = theme.typography.families.sans
    val look = RunStateLook.of(theme = theme, state = state)
    val body = TextStyle(fontFamily = sans, fontSize = scale.sm.fontSize, lineHeight = scale.sm.lineHeight)
    val line = theme.borders.thin
    return SubagentStyle(
        disclosure = defaultDisclosureStyle(theme),
        container = theme.colors.surface.raised,
        border = Border(width = line, color = theme.colors.stroke.hairline),
        shape = theme.radii.shape(theme.radii.md),
        padding = theme.spacing(steps = 3f),
        icon = Lucide.Bot,
        iconSize = size.icon,
        nameStyle = body.copy(fontWeight = FontWeight.Medium),
        taskStyle = TextStyle(fontFamily = sans, fontSize = scale.xs.fontSize, lineHeight = scale.xs.lineHeight),
        taskColor = theme.colors.content.subtle,
        stateLabel = look.label,
        stateIcon = look.icon,
        stateColor = look.color,
        stateSpin = look.spin,
        stateBadge = BadgeStyles.Default.resolve(theme, BadgeVariant.Outline),
        line = Border(width = line, color = theme.colors.stroke.default),
        indent = (size.icon - line) / 2,
        linePadding = size.icon / 2 + size.gap,
        workGap = theme.spacing(steps = 2f),
    )
}
