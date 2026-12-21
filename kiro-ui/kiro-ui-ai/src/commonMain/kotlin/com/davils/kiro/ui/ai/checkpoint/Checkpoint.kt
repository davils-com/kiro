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

package com.davils.kiro.ui.ai.checkpoint

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.davils.kiro.ui.ai.conversation.conversationText
import com.davils.kiro.ui.ai.texts.AiTexts
import com.davils.kiro.ui.components.button.Button
import com.davils.kiro.ui.components.button.ButtonSize
import com.davils.kiro.ui.components.button.ButtonStyleKey
import com.davils.kiro.ui.components.button.ButtonVariant
import com.davils.kiro.ui.components.separator.Separator
import com.davils.kiro.ui.components.separator.SeparatorStyleKey
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.components.tooltip.Tooltip
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.content.LocalContentColor
import com.davils.kiro.ui.icons.Icon
import com.davils.kiro.ui.icons.IconStyle
import com.davils.kiro.ui.icons.lucide.Bookmark
import com.davils.kiro.ui.icons.lucide.Lucide

/**
 * Marks a point in a conversation that can be returned to, such as the state before an assistant changed files: an
 * icon, a button that restores the point with a tooltip that says what it does, an optional label and a line that
 * fills the rest of the row.
 *
 * @param onRestore called when the button is pressed.
 * @param modifier the modifier of the row, which fills the available width.
 * @param label a text beside the button, such as the time the point was saved, or `null` for none.
 * @param enabled whether the button can be pressed.
 * @param style the look and the texts of the checkpoint.
 * @param icon the icon at the start, the icon of the style by default.
 * @since 1.0.0
 */
@Composable
public fun Checkpoint(
    onRestore: () -> Unit,
    modifier: Modifier = Modifier,
    label: String? = null,
    enabled: Boolean = true,
    style: CheckpointStyle = checkpointStyle(),
    icon: @Composable () -> Unit = {
        Icon(icon = style.icon, contentDescription = null, style = IconStyle(size = style.iconSize))
    },
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(style.gap),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        CompositionLocalProvider(LocalContentColor provides style.iconColor, content = icon)
        Tooltip(tooltip = { Text(style.hint) }, label = style.hint) {
            Button(
                onClick = onRestore,
                variant = ButtonVariant.Ghost,
                size = ButtonSize.Xs,
                enabled = enabled,
                style = style.button,
            ) {
                Text(style.restoreLabel)
            }
        }
        label?.let { text -> Text(text = text, style = style.textStyle, color = style.textColor) }
        Separator(modifier = Modifier.weight(1f), style = style.separator)
    }
}

internal fun defaultCheckpointStyle(theme: Theme): CheckpointStyle {
    val buttons = theme.components.resolve(ButtonStyleKey, theme)
    val separators = theme.components.resolve(SeparatorStyleKey, theme)
    return CheckpointStyle(
        icon = Lucide.Bookmark,
        iconSize = theme.sizes.xs.icon,
        iconColor = theme.colors.content.subtle,
        button = buttons.resolve(theme, ButtonVariant.Ghost, ButtonSize.Xs),
        separator = separators.resolve(theme),
        gap = theme.sizes.xs.gap,
        textStyle = theme.conversationText(size = theme.typography.scale.xs),
        textColor = theme.colors.content.subtle,
        restoreLabel = AiTexts.checkpoint.restore.text(theme.formats),
        hint = AiTexts.checkpoint.hint.text(theme.formats),
    )
}
