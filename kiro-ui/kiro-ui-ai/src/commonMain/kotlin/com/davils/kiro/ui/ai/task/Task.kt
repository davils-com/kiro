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

package com.davils.kiro.ui.ai.task

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import com.davils.kiro.ui.ai.disclosure.Disclosure
import com.davils.kiro.ui.ai.disclosure.defaultDisclosureStyle
import com.davils.kiro.ui.ai.disclosure.startRule
import com.davils.kiro.ui.components.IconPlacement
import com.davils.kiro.ui.components.badge.Badge
import com.davils.kiro.ui.components.badge.BadgeStyles
import com.davils.kiro.ui.components.badge.BadgeVariant
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.accessibility.scaledWithText
import com.davils.kiro.ui.core.spacing.invoke
import com.davils.kiro.ui.core.style.Border
import com.davils.kiro.ui.icons.Icon
import com.davils.kiro.ui.icons.IconStyle
import com.davils.kiro.ui.icons.lucide.File
import com.davils.kiro.ui.icons.lucide.ListTodo
import com.davils.kiro.ui.icons.lucide.Lucide

/**
 * Shows a task of an assistant: a header with an icon and a title and, while expanded, its items along a line, each
 * followed by badges for the files it names.
 *
 * @param title the title of the task, such as what the assistant looked for.
 * @param items the items of the task, in their order.
 * @param expanded whether the items are shown.
 * @param onExpandedChange called with the new value when the header asks to show or hide the items.
 * @param modifier the modifier of the task, which fills the width of its parent.
 * @param style the look of the task.
 * @param icon the icon at the start of the header, by default the icon of [style].
 * @since 1.0.0
 */
@Composable
public fun Task(
    title: String,
    items: List<TaskItem>,
    expanded: Boolean,
    onExpandedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    style: TaskStyle = taskStyle(),
    icon: @Composable () -> Unit = {
        Icon(icon = style.icon, contentDescription = null, style = IconStyle(size = style.iconSize.scaledWithText()))
    },
) {
    Disclosure(
        expanded = expanded,
        onExpandedChange = onExpandedChange,
        style = style.disclosure,
        modifier = modifier,
        header = {
            icon()
            Text(text = title, modifier = Modifier.weight(1f), style = style.titleStyle)
        },
    ) {
        Column(
            modifier = Modifier
                .padding(start = style.indent)
                .startRule(style.line)
                .padding(start = style.linePadding),
            verticalArrangement = Arrangement.spacedBy(style.itemGap),
        ) {
            items.forEach { item -> TaskLine(item = item, style = style) }
        }
    }
}

@Composable
private fun TaskLine(item: TaskItem, style: TaskStyle) {
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(style.fileGap),
        verticalArrangement = Arrangement.spacedBy(style.fileGap),
        itemVerticalAlignment = Alignment.CenterVertically,
    ) {
        Text(text = item.text, style = style.itemStyle, color = style.itemColor)
        item.files.forEach { file ->
            Badge(style = style.fileBadge) {
                Icon(icon = style.fileIcon, placement = IconPlacement.Leading)
                Text(text = file)
            }
        }
    }
}

internal fun defaultTaskStyle(theme: Theme): TaskStyle {
    val size = theme.sizes.sm
    val scale = theme.typography.scale
    val sans = theme.typography.families.sans
    return TaskStyle(
        disclosure = defaultDisclosureStyle(theme),
        icon = Lucide.ListTodo,
        iconSize = size.icon,
        titleStyle = TextStyle(
            fontFamily = sans,
            fontSize = scale.sm.fontSize,
            lineHeight = scale.sm.lineHeight,
            fontWeight = FontWeight.Medium,
        ),
        itemStyle = TextStyle(fontFamily = sans, fontSize = scale.sm.fontSize, lineHeight = scale.sm.lineHeight),
        itemColor = theme.colors.content.subtle,
        itemGap = theme.spacing(steps = 2f),
        fileIcon = Lucide.File,
        fileBadge = BadgeStyles.Default.resolve(theme, BadgeVariant.Outline),
        fileGap = theme.spacing(steps = 1.5f),
        indent = (size.icon - theme.borders.thin) / 2,
        line = Border(width = theme.borders.thin, color = theme.colors.stroke.default),
        linePadding = size.icon / 2 + size.gap,
    )
}
