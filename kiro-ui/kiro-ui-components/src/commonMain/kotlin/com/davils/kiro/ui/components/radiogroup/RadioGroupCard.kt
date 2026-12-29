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

package com.davils.kiro.ui.components.radiogroup

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import com.davils.kiro.ui.components.Orientation
import com.davils.kiro.ui.components.primitive.colorTransition
import com.davils.kiro.ui.components.primitive.controlColors
import com.davils.kiro.ui.components.primitive.interaction.animate
import com.davils.kiro.ui.components.primitive.interaction.collectInteractionState
import com.davils.kiro.ui.components.primitive.surface.surface
import com.davils.kiro.ui.components.primitive.textfield.disabledAlphaOf
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.accessibility.disabledAlpha
import com.davils.kiro.ui.core.content.LocalContentColor
import com.davils.kiro.ui.core.spacing.invoke
import com.davils.kiro.ui.core.state.StateValue
import com.davils.kiro.ui.core.style.Border
import com.davils.kiro.ui.core.style.StateColors
import com.davils.kiro.ui.core.typography.textStyleOf
import com.davils.kiro.ui.icons.IconStyle
import com.davils.kiro.ui.icons.LocalIconStyle

/**
 * One choice of a [RadioGroup] as a card with a picture, a title and a description, for a few choices that need more
 * than a word, such as a light or a dark theme.
 *
 * The whole card is the radio item: it is selected with a click, the arrow keys, Home and End like a [RadioGroupItem],
 * and both may stand in one group. Cards of the same width lie in a row of your own inside a horizontal group, such as
 * `RadioGroup(…, orientation = Orientation.Horizontal) { Row { RadioGroupCard(…, modifier = Modifier.weight(1f)) } }`.
 *
 * @param T the type of the values of the group.
 * @param value the value this card stands for.
 * @param title the title, which also names the card for a screen reader.
 * @param modifier the modifier of the card.
 * @param description a text below the title, or `null` for none.
 * @param enabled whether the card can be selected; it cannot while the group is disabled.
 * @param orientation whether the picture stands above the texts or before them.
 * @param style the style of the card.
 * @param media the picture, usually an icon, or `null` for none.
 * @since 1.0.0
 */
@Composable
public fun <T> RadioGroupScope<T>.RadioGroupCard(
    value: T,
    title: String,
    modifier: Modifier = Modifier,
    description: String? = null,
    enabled: Boolean = true,
    orientation: Orientation = Orientation.Vertical,
    style: RadioCardStyle = radioCardStyle(),
    media: (@Composable () -> Unit)? = null,
) {
    val group = this as RadioGroupState<T>
    val source = remember { MutableInteractionSource() }
    val member = group.memberOf(value = value, enabled = enabled)
    val state = source.collectInteractionState(isDisabled = !member.isEnabled, isInvalid = group.isInvalid)
    val palette = style.checkedColors.takeIf { member.isSelected } ?: style.colors
    val colors = palette.animate(state = state, animation = style.colorAnimation)
    val alpha = Modifier.alpha(disabledAlphaOf(isDisabled = !member.isEnabled, alpha = style.disabledAlpha))
    val surface = Modifier.surface(
        shape = style.shape,
        color = colors.container,
        border = Border(width = style.borderWidth, color = colors.border),
        ring = Border(width = style.ringWidth, color = colors.ring),
    )
    val control = member.control(source).padding(style.padding)
    val face = alpha.then(surface).then(control)
    val picture: @Composable () -> Unit = {
        val tint = style.checkedIconColor.takeIf { member.isSelected } ?: style.iconColor
        CompositionLocalProvider(
            LocalContentColor provides tint,
            LocalIconStyle provides IconStyle(size = style.iconSize),
        ) { media?.invoke() }
    }
    val texts: @Composable () -> Unit = {
        CardTexts(title = title, description = description, color = colors.content, style = style)
    }
    CompositionLocalProvider(LocalContentColor provides colors.content) {
        CardLayout(modifier = modifier.then(face), orientation = orientation, style = style) {
            if (media != null) picture()
            texts()
        }
    }
}

@Composable
private fun CardLayout(
    modifier: Modifier,
    orientation: Orientation,
    style: RadioCardStyle,
    content: @Composable () -> Unit,
) {
    val arrangement = Arrangement.spacedBy(style.gap)
    when (orientation) {
        Orientation.Vertical -> {
            Column(modifier = modifier, verticalArrangement = arrangement) { content() }
        }

        Orientation.Horizontal -> {
            Row(
                modifier = modifier,
                horizontalArrangement = arrangement,
                verticalAlignment = Alignment.CenterVertically,
            ) { content() }
        }
    }
}

@Composable
private fun CardTexts(title: String, description: String?, color: Color, style: RadioCardStyle) {
    Column(verticalArrangement = Arrangement.spacedBy(style.textGap)) {
        Text(text = title, style = style.titleStyle, color = color)
        description?.let { text ->
            Text(text = text, style = style.descriptionStyle, color = style.descriptionColor)
        }
    }
}

internal fun defaultRadioCardStyle(theme: Theme): RadioCardStyle {
    val colors = theme.colors
    val scale = theme.typography.scale
    return RadioCardStyle(
        shape = theme.radii.shape(theme.radii.lg),
        colors = colorsOf(
            theme = theme,
            container = StateValue(default = Color.Transparent, hovered = colors.fill.soft),
            border = colors.stroke.default,
        ),
        checkedColors = colorsOf(
            theme = theme,
            container = StateValue(default = colors.accent.soft),
            border = colors.accent.solid,
        ),
        borderWidth = theme.borders.thin,
        ringWidth = theme.focusRing.width,
        padding = theme.spacing(steps = 4f),
        gap = theme.spacing(steps = 3f),
        textGap = theme.spacing(steps = 1f),
        titleStyle = theme.textStyleOf(
            size = scale.sm,
            weight = FontWeight.Medium,
            lineHeight = theme.typography.leading.snug,
        ),
        descriptionStyle = theme.textStyleOf(size = scale.sm, lineHeight = theme.typography.leading.normal),
        descriptionColor = colors.content.subtle,
        iconSize = theme.spacing(steps = 5f),
        iconColor = colors.content.subtle,
        checkedIconColor = colors.accent.content,
        disabledAlpha = theme.disabledAlpha,
        colorAnimation = theme.colorTransition(),
    )
}

private fun colorsOf(theme: Theme, container: StateValue<Color>, border: Color): StateColors = theme.controlColors(
    container = container,
    content = StateValue(default = theme.colors.content.strong),
    border = border,
)
