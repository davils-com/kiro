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

package com.davils.kiro.ui.ai.messagebranch

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.LayoutDirection
import com.davils.kiro.ui.ai.conversation.conversationText
import com.davils.kiro.ui.ai.conversation.rememberSaying
import com.davils.kiro.ui.ai.texts.AiTexts
import com.davils.kiro.ui.components.IconPlacement
import com.davils.kiro.ui.components.button.Button
import com.davils.kiro.ui.components.button.ButtonSize
import com.davils.kiro.ui.components.button.ButtonStyleKey
import com.davils.kiro.ui.components.button.ButtonVariant
import com.davils.kiro.ui.components.message.MessageAlign
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.icons.IconGraphic
import com.davils.kiro.ui.icons.lucide.ChevronLeft
import com.davils.kiro.ui.icons.lucide.ChevronRight
import com.davils.kiro.ui.icons.lucide.Lucide

/**
 * Shows one of several versions of a message, such as the answers an assistant gave when it was asked again, with a
 * [MessageBranchSelector] below it that steps through them.
 *
 * The selector is hidden while there is only one version.
 *
 * @param count the number of versions.
 * @param selected the index of the shown version, counted from zero; a value outside the versions is clamped.
 * @param onSelectedChange called with the index of the version the selector steps to.
 * @param modifier the modifier of the column.
 * @param align the side of the message, which the selector is aligned to.
 * @param style the look and the texts of the selector.
 * @param content shows the version of the given index.
 * @since 1.0.0
 */
@Composable
public fun MessageBranch(
    count: Int,
    selected: Int,
    onSelectedChange: (Int) -> Unit,
    modifier: Modifier = Modifier,
    align: MessageAlign = MessageAlign.Start,
    style: MessageBranchStyle = messageBranchStyle(),
    content: @Composable (index: Int) -> Unit,
) {
    val cursor = BranchCursor(count = count, selected = selected)
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(style.contentGap),
        horizontalAlignment = Alignment.End.takeIf { align == MessageAlign.End } ?: Alignment.Start,
    ) {
        content(cursor.selected)
        MessageBranchSelector(
            count = count,
            selected = cursor.selected,
            onSelectedChange = onSelectedChange,
            style = style,
        )
    }
}

/**
 * Shows the buttons that step to the previous and the next version of a message, with the position of the shown one
 * between them, such as "2 of 3". It shows nothing while there is only one version.
 *
 * A button at the first or the last version is disabled. A step is said to a screen reader, which hears the position
 * through [MessageBranchStyle.spoken].
 *
 * @param count the number of versions.
 * @param selected the index of the shown version, counted from zero; a value outside the versions is clamped.
 * @param onSelectedChange called with the index of the version a button steps to.
 * @param modifier the modifier of the row.
 * @param style the look and the texts of the selector.
 * @since 1.0.0
 */
@Composable
public fun MessageBranchSelector(
    count: Int,
    selected: Int,
    onSelectedChange: (Int) -> Unit,
    modifier: Modifier = Modifier,
    style: MessageBranchStyle = messageBranchStyle(),
) {
    val cursor = BranchCursor(count = count, selected = selected)
    if (!cursor.isShown) return
    val say = rememberSaying()
    val isRtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    val step = { index: Int ->
        onSelectedChange(index)
        say(style.spoken(index + 1, count))
    }
    val spoken = style.spoken(cursor.selected + 1, count)
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(style.gap),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        StepButton(
            icon = style.nextIcon.takeIf { isRtl } ?: style.previousIcon,
            label = style.previousLabel,
            enabled = cursor.hasPrevious,
            style = style,
        ) { step(cursor.previous()) }
        Text(
            text = style.position(cursor.selected + 1, count),
            modifier = Modifier.semantics { contentDescription = spoken },
            style = style.textStyle,
            color = style.textColor,
        )
        StepButton(
            icon = style.previousIcon.takeIf { isRtl } ?: style.nextIcon,
            label = style.nextLabel,
            enabled = cursor.hasNext,
            style = style,
        ) { step(cursor.next()) }
    }
}

@Composable
private fun StepButton(
    icon: IconGraphic,
    label: String,
    enabled: Boolean,
    style: MessageBranchStyle,
    onClick: () -> Unit,
) {
    Button(
        onClick = onClick,
        modifier = Modifier.semantics { contentDescription = label },
        variant = ButtonVariant.Ghost,
        size = ButtonSize.IconXs,
        enabled = enabled,
        style = style.button,
    ) {
        Icon(icon = icon, placement = IconPlacement.Inline)
    }
}

internal fun defaultMessageBranchStyle(theme: Theme): MessageBranchStyle {
    val buttons = theme.components.resolve(ButtonStyleKey, theme)
    val texts = BranchTexts(theme.formats)
    return MessageBranchStyle(
        button = buttons.resolve(theme, ButtonVariant.Ghost, ButtonSize.IconXs),
        previousIcon = Lucide.ChevronLeft,
        nextIcon = Lucide.ChevronRight,
        gap = theme.sizes.xs.gap,
        contentGap = theme.sizes.sm.gap,
        textStyle = theme.conversationText(size = theme.typography.scale.xs),
        textColor = theme.colors.content.subtle,
        previousLabel = AiTexts.messageBranch.previous.text(theme.formats),
        nextLabel = AiTexts.messageBranch.next.text(theme.formats),
        position = texts::position,
        spoken = texts::spoken,
    )
}
