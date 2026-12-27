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

package com.davils.kiro.ui.ai.openinchat

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.davils.kiro.ui.ai.texts.AiTexts
import com.davils.kiro.ui.components.IconPlacement
import com.davils.kiro.ui.components.button.Button
import com.davils.kiro.ui.components.button.ButtonSize
import com.davils.kiro.ui.components.button.ButtonStyleKey
import com.davils.kiro.ui.components.button.ButtonVariant
import com.davils.kiro.ui.components.dropdownmenu.DropdownMenu
import com.davils.kiro.ui.components.menu.MenuStyleKey
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.icons.lucide.ChevronDown
import com.davils.kiro.ui.icons.lucide.Copy
import com.davils.kiro.ui.icons.lucide.Lucide

/**
 * Offers to open a prompt in another chat: a button that opens a menu of the chats the caller supplies, and, when
 * [onCopy] is set, an entry that copies the prompt.
 *
 * Kiro brings no chat, brand or clipboard of its own: every chat is an [OpenInChatTarget] that opens the prompt
 * itself, and [onCopy] puts it on the clipboard of the application. An open menu keeps the chats it was opened with, so
 * that none moves under the pointer; a chosen chat that is no longer among [targets] is not opened.
 *
 * @param prompt the prompt that a chosen chat receives.
 * @param targets the chats of the menu, in the order they are shown.
 * @param modifier the modifier of the box around the button.
 * @param onCopy called with the prompt when the entry that copies it is chosen, or `null` for no such entry.
 * @param enabled whether the button can open the menu.
 * @param style the look and the texts of the button and the menu.
 * @param trigger the button that opens the menu when it calls the given function, a small outlined button by default.
 * @since 1.0.0
 */
@Composable
public fun OpenInChat(
    prompt: String,
    targets: List<OpenInChatTarget>,
    modifier: Modifier = Modifier,
    onCopy: ((prompt: String) -> Unit)? = null,
    enabled: Boolean = true,
    style: OpenInChatStyle = openInChatStyle(),
    trigger: @Composable (open: () -> Unit) -> Unit = { open ->
        Button(
            onClick = open,
            variant = ButtonVariant.Outline,
            size = ButtonSize.Sm,
            enabled = enabled,
            style = style.trigger,
        ) {
            Text(style.triggerLabel)
            Icon(icon = style.triggerIcon, placement = IconPlacement.Trailing)
        }
    },
) {
    var isOpen by remember { mutableStateOf(false) }
    val offered by rememberUpdatedState(targets)
    val shown = remember(isOpen) { targets.toList() }
    DropdownMenu(
        expanded = isOpen,
        onExpandedChange = { open -> isOpen = open },
        trigger = { trigger { isOpen = true } },
        modifier = modifier,
        style = style.menu,
    ) {
        label(text = style.heading)
        shown.forEach { target ->
            item(
                label = target.label,
                onClick = { currentOf(target = target, targets = offered)?.run { onOpen(prompt) } },
                icon = target.icon,
            )
        }
        onCopy?.let { copy ->
            separator()
            item(label = style.copyLabel, onClick = { copy(prompt) }, icon = style.copyIcon)
        }
    }
}

private fun currentOf(target: OpenInChatTarget, targets: List<OpenInChatTarget>): OpenInChatTarget? =
    target.takeIf { chosen -> chosen in targets } ?: targets.firstOrNull { other -> other.label == target.label }

internal fun defaultOpenInChatStyle(theme: Theme): OpenInChatStyle {
    val buttons = theme.components.resolve(ButtonStyleKey, theme)
    val menus = theme.components.resolve(MenuStyleKey, theme)
    return OpenInChatStyle(
        trigger = buttons.resolve(theme, ButtonVariant.Outline, ButtonSize.Sm),
        triggerIcon = Lucide.ChevronDown,
        menu = menus.resolve(theme),
        copyIcon = Lucide.Copy,
        triggerLabel = AiTexts.openInChat.trigger.text(theme.formats),
        heading = AiTexts.openInChat.heading.text(theme.formats),
        copyLabel = AiTexts.openInChat.copy.text(theme.formats),
    )
}
