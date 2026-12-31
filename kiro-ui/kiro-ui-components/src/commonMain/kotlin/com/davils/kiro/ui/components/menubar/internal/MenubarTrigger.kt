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

package com.davils.kiro.ui.components.menubar.internal

import androidx.compose.foundation.clickable
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.takeOrElse
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import com.davils.kiro.ui.components.menubar.MenubarStyle
import com.davils.kiro.ui.components.primitive.interaction.expandable
import com.davils.kiro.ui.components.primitive.surface.surface
import com.davils.kiro.ui.components.primitive.textfield.disabledAlphaOf
import com.davils.kiro.ui.core.content.LocalContentColor
import com.davils.kiro.ui.core.focus.collectIsFocusVisibleAsState
import com.davils.kiro.ui.core.focus.focusAnchor
import com.davils.kiro.ui.core.layout.boundedNaturalSize
import com.davils.kiro.ui.core.state.pressableCursor
import com.davils.kiro.ui.icons.Icon
import com.davils.kiro.ui.icons.IconStyle

@Composable
internal fun MenubarTrigger(
    menu: MenubarMenu,
    look: TriggerLook,
    focusRequester: FocusRequester,
    style: MenubarStyle,
    onHover: (Boolean) -> Unit,
    onFocus: (Boolean) -> Unit,
    onClick: () -> Unit,
) {
    val source = remember { MutableInteractionSource() }
    val isHovered by source.collectIsHoveredAsState()
    val isFocusVisible by source.collectIsFocusVisibleAsState()
    LaunchedEffect(isHovered) { onHover(isHovered) }
    val isActive = look.isOpen || isFocusVisible || (isHovered && look.isHoverShown)
    val click = Modifier.pressableCursor(enabled = menu.isEnabled).focusAnchor().clickable(
        interactionSource = source,
        indication = null,
        enabled = menu.isEnabled,
        role = Role.Button,
        onClick = onClick,
    )
    val container = style.triggerActive.takeIf { isActive } ?: Color.Transparent
    Box(
        modifier = Modifier
            .alpha(disabledAlphaOf(isDisabled = !menu.isEnabled, alpha = style.menu.disabledAlpha))
            .surface(shape = style.triggerShape, color = container)
            .focusRequester(focusRequester)
            .onFocusChanged { focus -> onFocus(focus.isFocused) }
            .hoverable(interactionSource = source, enabled = menu.isEnabled)
            .expandable(isExpanded = look.isOpen, enabled = menu.isEnabled) { onClick() }
            .then(click)
            .padding(horizontal = style.triggerHorizontalPadding, vertical = style.triggerVerticalPadding),
    ) {
        when (menu.isCollapsed) {
            true -> CollapsedLabel(menu = menu, style = style)
            false -> TriggerLabel(menu = menu, isLetterShown = look.isLetterShown, style = style)
        }
    }
}

@Composable
private fun CollapsedLabel(menu: MenubarMenu, style: MenubarStyle) {
    Icon(
        icon = style.collapsedIcon,
        contentDescription = menu.label,
        style = IconStyle(size = style.collapsedIconSize, color = style.triggerTextStyle.color),
    )
}

@Composable
private fun TriggerLabel(menu: MenubarMenu, isLetterShown: Boolean, style: MenubarStyle) {
    val letter = menu.letter?.takeIf { isLetterShown }
    val text = remember(menu.label, letter, style.letterStyle) {
        markedOf(label = menu.label, letter = letter, style = style.letterStyle)
    }
    val contentColor = LocalContentColor.current
    BasicText(
        text = text,
        modifier = Modifier.boundedNaturalSize(),
        style = style.triggerTextStyle.copy(color = style.triggerTextStyle.color.takeOrElse { contentColor }),
        maxLines = 1,
    )
}

private fun markedOf(label: String, letter: Int?, style: SpanStyle): AnnotatedString = buildAnnotatedString {
    append(label)
    letter?.let { index -> addStyle(style = style, start = index, end = index + 1) }
}
