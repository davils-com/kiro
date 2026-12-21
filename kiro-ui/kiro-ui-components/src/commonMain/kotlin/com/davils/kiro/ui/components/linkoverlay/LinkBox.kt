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

package com.davils.kiro.ui.components.linkoverlay

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import com.davils.kiro.ui.components.primitive.colorTransition
import com.davils.kiro.ui.components.primitive.controlColors
import com.davils.kiro.ui.components.primitive.interaction.animate
import com.davils.kiro.ui.components.primitive.interaction.collectInteractionState
import com.davils.kiro.ui.components.primitive.interaction.pressableCursor
import com.davils.kiro.ui.components.primitive.surface.surface
import com.davils.kiro.ui.components.primitive.textStyleOf
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.accessibility.scaledWithText
import com.davils.kiro.ui.core.content.LocalContentColor
import com.davils.kiro.ui.core.content.LocalTextStyle
import com.davils.kiro.ui.core.focus.focusAnchor
import com.davils.kiro.ui.core.spacing.invoke
import com.davils.kiro.ui.core.state.InteractionState
import com.davils.kiro.ui.core.state.StateValue
import com.davils.kiro.ui.core.style.Border

private const val PADDING_STEPS: Float = 4f

/**
 * A box, such as a card of an article, that one link covers as a whole: a click anywhere in the box activates its
 * [LinkOverlay], while the buttons and other links in the content stay controls of their own above it.
 *
 * The link is the only stop of the Tab key that the box adds, and it is named by its text, so a screen reader hears
 * one link instead of a whole card. While the pointer is over the box or the link holds the focus of the keyboard,
 * the box shows it. Without a [LinkOverlay] the box only holds its content.
 *
 * @param modifier the modifier of the box.
 * @param style the look of the box and of its link.
 * @param content the content of the box, in a column: a [LinkOverlay] and whatever else the box shows.
 * @since 1.0.0
 */
@Composable
public fun LinkBox(
    modifier: Modifier = Modifier,
    style: LinkBoxStyle = linkBoxStyle(),
    content: @Composable LinkBoxScope.() -> Unit,
) {
    val link = remember { LinkBoxLink() }
    val colors = style.colors.animate(state = link.source.collectInteractionState(), animation = style.colorAnimation)
    val surface = Modifier.surface(
        shape = style.shape,
        color = colors.container,
        border = Border(width = style.borderWidth, color = colors.border),
        ring = Border(width = style.ringWidth, color = colors.ring),
    )
    Box(modifier = modifier.then(surface)) {
        Cover(link = link, modifier = Modifier.matchParentSize())
        CompositionLocalProvider(LocalContentColor provides colors.content, LocalTextStyle provides style.textStyle) {
            Column(
                modifier = Modifier.padding(style.padding),
                verticalArrangement = Arrangement.spacedBy(style.gap),
            ) {
                val scope = remember(style, link) { LinkBoxScopeImpl(style = style, link = link) }
                scope.content()
            }
        }
    }
}

@Composable
private fun Cover(link: LinkBoxLink, modifier: Modifier) {
    val action = link.action ?: return
    Box(
        modifier = modifier.then(
            Modifier
                .clearAndSetSemantics {}
                .pressableCursor()
                .focusProperties { canFocus = false }
                .clickable(interactionSource = link.source, indication = null, onClick = action),
        ),
    )
}

/**
 * The link of a [LinkBox]: a text that is shown where it stands in the content and that covers the whole box, so that
 * a click anywhere in the box activates it.
 *
 * It has the role of a button and is named by its text. A box takes one link; of several, the last one covers the box.
 *
 * @param text the text of the link, which names it.
 * @param onClick called when the link or the box around it is activated.
 * @param modifier the modifier of the text of the link.
 * @since 1.0.0
 */
@Composable
public fun LinkBoxScope.LinkOverlay(text: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val link = (this as LinkBoxScopeImpl).link
    val look = style
    val click by rememberUpdatedState(onClick)
    DisposableEffect(link) {
        link.action = { click() }
        onDispose { link.action = null }
    }
    val state = link.source.collectInteractionState()
    Box(
        modifier = modifier.then(
            Modifier
                .heightIn(min = look.linkHeight.scaledWithText())
                .pressableCursor()
                .focusAnchor()
                .clickable(interactionSource = link.source, indication = null, role = Role.Button, onClick = onClick),
        ),
        contentAlignment = Alignment.CenterStart,
    ) {
        Text(text = text, style = linkStyleOf(state = state, style = look), color = look.linkColor)
    }
}

private fun linkStyleOf(state: InteractionState, style: LinkBoxStyle): TextStyle {
    val isUnderlined = style.isUnderlinedOnHover && (state.isHovered || state.isFocusVisible)
    if (!isUnderlined) return style.linkStyle
    return style.linkStyle.copy(textDecoration = TextDecoration.Underline)
}

internal fun defaultLinkBoxStyle(theme: Theme): LinkBoxStyle {
    val colors = theme.colors
    val scale = theme.typography.scale
    val container = StateValue(
        default = colors.surface.raised,
        hovered = colors.fill.hover,
        pressed = colors.fill.pressed,
    )
    return LinkBoxStyle(
        shape = theme.radii.shape(theme.radii.xl),
        colors = theme.controlColors(
            container = container,
            content = StateValue(default = colors.content.default),
            border = colors.stroke.default,
        ),
        borderWidth = theme.borders.thin,
        ringWidth = theme.focusRing.width,
        padding = theme.spacing(PADDING_STEPS),
        gap = theme.spacing(2f),
        textStyle = theme.textStyleOf(size = scale.sm),
        linkStyle = theme.textStyleOf(
            size = scale.base,
            weight = FontWeight.Medium,
            lineHeight = theme.typography.leading.snug,
            family = theme.typography.families.heading,
        ),
        linkColor = colors.content.strong,
        linkHeight = theme.sizes.xs.height,
        isUnderlinedOnHover = true,
        colorAnimation = theme.colorTransition(),
    )
}
