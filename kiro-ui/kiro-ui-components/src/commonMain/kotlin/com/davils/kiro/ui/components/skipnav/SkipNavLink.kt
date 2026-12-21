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

package com.davils.kiro.ui.components.skipnav

import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.zIndex
import com.davils.kiro.ui.components.primitive.colorTransition
import com.davils.kiro.ui.components.primitive.controlColors
import com.davils.kiro.ui.components.primitive.interaction.animate
import com.davils.kiro.ui.components.primitive.interaction.collectInteractionState
import com.davils.kiro.ui.components.primitive.interaction.pressableCursor
import com.davils.kiro.ui.components.primitive.surface.surface
import com.davils.kiro.ui.components.primitive.textStyleOf
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.components.texts.ComponentTexts
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.accessibility.scaledWithText
import com.davils.kiro.ui.core.focus.focusAnchor
import com.davils.kiro.ui.core.spacing.invoke
import com.davils.kiro.ui.core.state.StateValue
import com.davils.kiro.ui.core.style.Border

/**
 * A link that lets a person on the keyboard skip the navigation of a page: it cannot be seen until the Tab key reaches
 * it, then shows above the page, and moves the focus to the content marked with [skipNavTarget] when it is activated.
 *
 * Place it as the first element of the page, so that it is the first stop of the Tab key. It takes no space in the
 * layout, hidden or shown.
 *
 * @param state the state that the marked content shares.
 * @param modifier the modifier of the link.
 * @param style the look and the text of the link.
 * @param text the text of the link.
 * @since 1.0.0
 */
@Composable
public fun SkipNavLink(
    state: SkipNavState,
    modifier: Modifier = Modifier,
    style: SkipNavStyle = skipNavStyle(),
    text: String = style.label,
) {
    val source = remember { MutableInteractionSource() }
    val isFocused by source.collectIsFocusedAsState()
    val colors = style.colors.animate(state = source.collectInteractionState(), animation = style.colorAnimation)
    val hidden = Modifier.clipToBounds().takeUnless { isFocused } ?: Modifier
    val link = Modifier
        .heightIn(min = style.height.scaledWithText())
        .surface(shape = style.shape, color = colors.container, ring = Border(style.ringWidth, colors.ring))
        .pressableCursor()
        .focusAnchor()
        .clickable(interactionSource = source, indication = null, role = Role.Button) { val _ = state.skip() }
        .padding(horizontal = style.padding)
    Layout(
        content = {
            Box(modifier = link, contentAlignment = Alignment.Center) {
                Text(text = text, style = style.textStyle, color = colors.content)
            }
        },
        modifier = modifier.then(Modifier.zIndex(style.zIndex).then(hidden)),
    ) { measurables, _ ->
        val placeable = measurables.first().measure(Constraints())
        val offset = style.offset.roundToPx()
        layout(width = 0, height = 0) { placeable.placeRelative(x = offset, y = offset) }
    }
}

internal fun defaultSkipNavStyle(theme: Theme): SkipNavStyle {
    val control = theme.sizes.md
    val accent = theme.colors.accent
    return SkipNavStyle(
        label = ComponentTexts.skipNav.label.text(theme.formats),
        height = control.height,
        padding = control.padding,
        shape = theme.radii.shape(theme.radii.md),
        textStyle = theme.textStyleOf(size = theme.typography.scale.sm, weight = FontWeight.Medium),
        colors = theme.controlColors(
            container = StateValue(default = accent.solid, hovered = accent.hover, pressed = accent.pressed),
            content = StateValue(default = accent.onSolid),
        ),
        ringWidth = theme.focusRing.width,
        offset = theme.spacing(2f),
        zIndex = 1f,
        colorAnimation = theme.colorTransition(),
    )
}
