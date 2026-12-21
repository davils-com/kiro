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

package com.davils.kiro.ui.components.toggletooltip

import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import com.davils.kiro.ui.components.IconPlacement
import com.davils.kiro.ui.components.InlineScope
import com.davils.kiro.ui.components.button.Button
import com.davils.kiro.ui.components.button.ButtonSize
import com.davils.kiro.ui.components.button.ButtonStyleKey
import com.davils.kiro.ui.components.button.ButtonVariant
import com.davils.kiro.ui.components.primitive.interaction.expandable
import com.davils.kiro.ui.components.primitive.overlay.OverlayPopup
import com.davils.kiro.ui.components.primitive.overlay.Placement
import com.davils.kiro.ui.components.primitive.overlay.Side
import com.davils.kiro.ui.components.primitive.overlay.panel
import com.davils.kiro.ui.components.primitive.overlay.popoverPanel
import com.davils.kiro.ui.components.primitive.textStyleOf
import com.davils.kiro.ui.components.texts.ComponentTexts
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.accessibility.pane
import com.davils.kiro.ui.core.accessibility.scaledWithText
import com.davils.kiro.ui.core.content.LocalContentColor
import com.davils.kiro.ui.core.content.LocalTextStyle
import com.davils.kiro.ui.core.focus.focusScope
import com.davils.kiro.ui.core.focus.rememberFocusScopeState
import com.davils.kiro.ui.core.spacing.invoke
import com.davils.kiro.ui.icons.lucide.Info
import com.davils.kiro.ui.icons.lucide.Lucide

private const val PADDING_STEPS: Float = 3f
private const val WIDTH_STEPS: Float = 72f
private const val GAP_STEPS: Float = 2f

/**
 * A button that opens a note beside it when it is clicked, and closes it when it is clicked again.
 *
 * Unlike a tooltip the note does not follow the pointer: it opens on a click or on Enter or Space and stays until the
 * button is pressed again, the Escape key is pressed or something outside of it is clicked, so that it can hold a link
 * or a button. The note takes the focus when it opens and does not keep it: the Tab key leaves the note after its last
 * element, which closes it, and the button has the focus again once the note closed. The button says its [label] and
 * whether the note is open.
 *
 * @param modifier the modifier of the box around the button.
 * @param state whether the note is open, remembered by default.
 * @param placement the side of the button the note opens on and its alignment along that side.
 * @param style the look and the texts of the toggle tooltip.
 * @param label the spoken name of the button and the title of the note, which says what the note is about.
 * @param trigger the content of the button, by default the icon of the style.
 * @param content the content of the note, laid out in a column.
 * @since 1.0.0
 */
@Composable
public fun ToggleTooltip(
    modifier: Modifier = Modifier,
    state: ToggleTooltipState = rememberToggleTooltipState(),
    placement: Placement = Placement(side = Side.Top),
    style: ToggleTooltipStyle = toggleTooltipStyle(),
    label: String = style.label,
    trigger: @Composable InlineScope.() -> Unit = { Icon(icon = style.icon, placement = IconPlacement.Inline) },
    content: @Composable ColumnScope.() -> Unit,
) {
    val named = Modifier.semantics { contentDescription = label }
    Box(modifier = modifier) {
        Button(
            onClick = state::toggle,
            modifier = named.expandable(isExpanded = state.isOpen) { isOpen -> state.isOpen = isOpen },
            style = style.trigger,
            content = trigger,
        )
        OverlayPopup(isOpen = state.isOpen, placement = placement, isFocusable = true, onDismiss = state::close) {
            Note(title = label, style = style, onLeave = state::close, content = content)
        }
    }
}

@Composable
private fun Note(
    title: String,
    style: ToggleTooltipStyle,
    onLeave: () -> Unit,
    content: @Composable ColumnScope.() -> Unit,
) {
    CompositionLocalProvider(LocalContentColor provides style.panel.content, LocalTextStyle provides style.textStyle) {
        Column {
            FocusEdge(onReached = onLeave)
            Column(
                modifier = Modifier
                    .widthIn(max = style.maxWidth.scaledWithText())
                    .pane(title = title)
                    .panel(style.panel)
                    .focusScope(state = rememberFocusScopeState(), isEntered = true),
                verticalArrangement = Arrangement.spacedBy(style.gap),
                content = content,
            )
            FocusEdge(onReached = onLeave)
        }
    }
}

@Composable
private fun FocusEdge(onReached: () -> Unit) {
    Box(modifier = Modifier.onFocusChanged { focus -> if (focus.isFocused) onReached() }.focusable())
}

internal fun defaultToggleTooltipStyle(theme: Theme): ToggleTooltipStyle {
    val buttons = theme.components.resolve(ButtonStyleKey, theme)
    return ToggleTooltipStyle(
        panel = theme.popoverPanel(padding = theme.spacing(PADDING_STEPS)),
        maxWidth = theme.spacing(WIDTH_STEPS),
        gap = theme.spacing(GAP_STEPS),
        textStyle = theme.textStyleOf(size = theme.typography.scale.sm),
        trigger = buttons.resolve(theme, ButtonVariant.Ghost, ButtonSize.IconSm),
        icon = Lucide.Info,
        label = ComponentTexts.toggleTooltip.trigger.text(theme.formats),
    )
}
