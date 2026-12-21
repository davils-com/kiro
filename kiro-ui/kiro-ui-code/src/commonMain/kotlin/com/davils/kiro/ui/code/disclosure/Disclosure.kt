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

package com.davils.kiro.ui.code.disclosure

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.clickable
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.collapse
import androidx.compose.ui.semantics.expand
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.LayoutDirection
import com.davils.kiro.ui.code.primitive.fadeTransition
import com.davils.kiro.ui.code.primitive.pressableCursor
import com.davils.kiro.ui.code.primitive.sizeTransition
import com.davils.kiro.ui.components.collapsible.CollapsibleStyleKey
import com.davils.kiro.ui.components.primitive.interaction.animateColor
import com.davils.kiro.ui.components.primitive.interaction.collectInteractionState
import com.davils.kiro.ui.components.primitive.interaction.focusOutline
import com.davils.kiro.ui.components.primitive.surface.surface
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.accessibility.scaledWithText
import com.davils.kiro.ui.core.focus.focusAnchor
import com.davils.kiro.ui.core.spacing.invoke
import com.davils.kiro.ui.core.state.InteractionState
import com.davils.kiro.ui.icons.Icon
import com.davils.kiro.ui.icons.IconStyle
import com.davils.kiro.ui.icons.lucide.ChevronDown
import com.davils.kiro.ui.icons.lucide.Lucide

private const val QUARTER_TURN: Float = 90f

@Composable
internal fun DisclosureRow(
    isExpanded: Boolean,
    onToggle: () -> Unit,
    style: DisclosureStyle,
    modifier: Modifier = Modifier,
    content: @Composable RowScope.() -> Unit,
) {
    val turn = animateFloatAsState(0f.takeIf { isExpanded } ?: 1f, animationSpec = style.turnAnimation)
    val toggled = {
        onToggle()
        true
    }
    val states = Modifier.semantics {
        if (isExpanded) collapse(action = toggled)
        if (!isExpanded) expand(action = toggled)
    }
    PressableRow(onClick = onToggle, style = style, modifier = modifier.then(states)) {
        Chevron(turn = turn, style = style)
        content()
    }
}

@Composable
internal fun PressableRow(
    onClick: () -> Unit,
    style: DisclosureStyle,
    modifier: Modifier = Modifier,
    content: @Composable RowScope.() -> Unit,
) {
    val source = remember { MutableInteractionSource() }
    val state = source.collectInteractionState()
    val container by animateColor(containerOf(state = state, style = style), style.colorAnimation)
    Row(
        modifier = modifier.then(
            Modifier
                .heightIn(min = style.minHeight.scaledWithText())
                .surface(shape = style.shape, color = container)
                .focusOutline(source = source, shape = style.shape, color = style.focusColor, width = style.focusWidth)
                .hoverable(interactionSource = source)
                .pressableCursor()
                .focusAnchor()
                .clickable(interactionSource = source, indication = null, role = Role.Button, onClick = onClick)
                .padding(style.padding),
        ),
        horizontalArrangement = Arrangement.spacedBy(style.gap),
        verticalAlignment = Alignment.CenterVertically,
        content = content,
    )
}

@Composable
private fun Chevron(turn: State<Float>, style: DisclosureStyle) {
    val side = 1f.takeIf { LocalLayoutDirection.current == LayoutDirection.Rtl } ?: -1f
    Icon(
        icon = style.chevron,
        contentDescription = null,
        modifier = Modifier.graphicsLayer { rotationZ = QUARTER_TURN * side * turn.value },
        style = IconStyle(size = style.chevronSize.scaledWithText(), color = style.chevronColor),
    )
}

@Composable
internal fun DisclosureContent(
    isExpanded: Boolean,
    style: DisclosureStyle,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    AnimatedVisibility(
        visible = isExpanded,
        modifier = modifier,
        enter = style.motion.enter,
        exit = style.motion.exit,
    ) {
        Column(content = content)
    }
}

private fun containerOf(state: InteractionState, style: DisclosureStyle): Color {
    val held = style.pressed.takeIf { state.isPressed }
    val hovered = style.hover.takeIf { state.isHovered }
    return held ?: hovered ?: style.container
}

internal fun defaultDisclosureStyle(theme: Theme): DisclosureStyle {
    val colors = theme.colors
    val collapsibles = theme.components.resolve(CollapsibleStyleKey, theme)
    return DisclosureStyle(
        shape = RoundedCornerShape(theme.radii.md),
        minHeight = theme.sizes.sm.height,
        padding = PaddingValues(horizontal = theme.spacing(steps = 1.5f), vertical = theme.spacing(steps = 1f)),
        gap = theme.sizes.sm.gap,
        container = Color.Transparent,
        hover = colors.fill.hover,
        pressed = colors.fill.pressed,
        focusColor = colors.stroke.focus,
        focusWidth = theme.borders.thick,
        chevron = Lucide.ChevronDown,
        chevronSize = theme.sizes.sm.icon,
        chevronColor = colors.content.subtle,
        colorAnimation = theme.fadeTransition(),
        turnAnimation = theme.sizeTransition(),
        motion = collapsibles.resolve(theme),
    )
}
