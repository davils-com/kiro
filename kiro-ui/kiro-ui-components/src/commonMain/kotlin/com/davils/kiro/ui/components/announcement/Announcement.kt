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

@file:OptIn(DavilsInternal::class)

package com.davils.kiro.ui.components.announcement

import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import com.davils.kiro.ui.components.primitive.colorTransition
import com.davils.kiro.ui.components.primitive.controlColors
import com.davils.kiro.ui.components.primitive.interaction.animate
import com.davils.kiro.ui.components.primitive.interaction.collectInteractionState
import com.davils.kiro.ui.components.primitive.interaction.pressableCursor
import com.davils.kiro.ui.components.primitive.layout.mirroredInRtl
import com.davils.kiro.ui.components.primitive.surface.surface
import com.davils.kiro.ui.components.primitive.textStyleOf
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.accessibility.announced
import com.davils.kiro.ui.core.accessibility.scaledWithText
import com.davils.kiro.ui.core.content.LocalContentColor
import com.davils.kiro.ui.core.focus.focusAnchor
import com.davils.kiro.ui.core.spacing.invoke
import com.davils.kiro.ui.core.state.StateValue
import com.davils.kiro.ui.core.style.Border
import com.davils.kiro.ui.core.style.StateColors
import com.davils.kiro.ui.icons.Icon
import com.davils.kiro.ui.icons.IconStyle
import com.davils.kiro.ui.icons.LocalIconStyle
import com.davils.kiro.ui.icons.lucide.ChevronRight
import com.davils.kiro.ui.icons.lucide.Lucide
import com.davils.kore.core.annotation.DavilsInternal

private val colorsByVariant: Map<AnnouncementVariant, (Theme) -> StateColors> = mapOf(
    AnnouncementVariant.Default to ::filledColors,
    AnnouncementVariant.Outline to ::outlineColors,
)

/**
 * A pill on one line that announces a piece of news, such as a release: a small tag and a title.
 *
 * With an [onClick] the whole pill is one control with the role of a button, named by its tag and its title, that
 * follows the pointer and the keyboard and shows an icon at its end; without one it only shows its texts. A title that
 * does not fit on one line wraps and the pill grows with it. The texts are said when the announcement appears, without
 * moving the focus.
 *
 * @param title the news in a few words.
 * @param modifier the modifier of the announcement.
 * @param tag the small label in front of the title, such as "New", or `null` for none.
 * @param variant the variant, which selects the default look.
 * @param onClick called when the announcement is clicked, or `null` for an announcement that cannot be clicked.
 * @param isAnnounced whether a screen reader says the texts when the announcement appears.
 * @param style the look of the announcement.
 * @param icon the icon at the end, or `null` for the icon of the style on an announcement that can be clicked and for
 * none on one that cannot.
 * @since 1.0.0
 */
@Composable
public fun Announcement(
    title: String,
    modifier: Modifier = Modifier,
    tag: String? = null,
    variant: AnnouncementVariant = AnnouncementVariant.Default,
    onClick: (() -> Unit)? = null,
    isAnnounced: Boolean = true,
    style: AnnouncementStyle = announcementStyle(variant),
    icon: (@Composable () -> Unit)? = null,
) {
    val source = remember { MutableInteractionSource() }
    val colors = style.colors.animate(state = source.collectInteractionState(), animation = style.colorAnimation)
    val surface = Modifier.surface(
        shape = style.shape,
        color = colors.container,
        border = Border(width = style.borderWidth, color = colors.border),
        ring = Border(width = style.ringWidth, color = colors.ring),
    )
    val spoken = listOfNotNull(tag, title).joinToString(separator = " ")
    val said = Modifier.announced(text = spoken).takeIf { isAnnounced } ?: Modifier
    val start = style.tagInset.takeIf { tag != null } ?: style.padding
    Row(
        modifier = modifier.then(
            Modifier
                .heightIn(min = style.height.scaledWithText())
                .then(surface)
                .then(said)
                .pressable(source = source, onClick = onClick)
                .padding(start = start, top = style.tagInset, end = style.padding, bottom = style.tagInset),
        ),
        horizontalArrangement = Arrangement.spacedBy(style.gap),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        tag?.let { text -> Tag(text = text, style = style) }
        Text(
            text = title,
            modifier = Modifier.weight(weight = 1f, fill = false),
            style = style.textStyle,
            color = colors.content,
        )
        Trailing(isClickable = onClick != null, style = style, icon = icon)
    }
}

@Composable
private fun Modifier.pressable(source: MutableInteractionSource, onClick: (() -> Unit)?): Modifier {
    if (onClick == null) return this
    val anchored = pressableCursor().focusAnchor()
    return anchored.clickable(interactionSource = source, indication = null, role = Role.Button, onClick = onClick)
}

@Composable
private fun Tag(text: String, style: AnnouncementStyle) {
    Box(
        modifier = Modifier
            .heightIn(min = style.tagHeight.scaledWithText())
            .surface(shape = style.tagShape, color = style.tagColor)
            .padding(horizontal = style.tagPadding),
        contentAlignment = Alignment.Center,
    ) {
        Text(text = text, style = style.tagTextStyle, color = style.tagContentColor)
    }
}

@Composable
private fun Trailing(isClickable: Boolean, style: AnnouncementStyle, icon: (@Composable () -> Unit)?) {
    val look = IconStyle(size = style.iconSize, color = style.iconColor)
    if (icon != null) {
        CompositionLocalProvider(
            LocalContentColor provides style.iconColor,
            LocalIconStyle provides look,
            content = icon,
        )
        return
    }
    if (isClickable) {
        Icon(icon = style.icon, contentDescription = null, modifier = Modifier.mirroredInRtl(), style = look)
    }
}

internal fun defaultAnnouncementStyle(theme: Theme, variant: AnnouncementVariant): AnnouncementStyle {
    val colors = requireNotNull(colorsByVariant[variant]) { "No default style for the announcement variant $variant." }
    val control = theme.sizes.md
    val tag = theme.sizes.xs
    val scale = theme.typography.scale
    val pill = theme.radii.shape(theme.radii.xl4)
    return AnnouncementStyle(
        height = control.height,
        padding = control.padding,
        tagInset = theme.spacing(1f),
        gap = control.gap,
        shape = pill,
        textStyle = theme.textStyleOf(size = scale.sm, weight = FontWeight.Medium),
        colors = colors(theme),
        borderWidth = theme.borders.thin,
        ringWidth = theme.focusRing.width,
        tagHeight = tag.height,
        tagPadding = tag.padding,
        tagShape = pill,
        tagTextStyle = theme.textStyleOf(size = scale.xs, weight = FontWeight.Medium),
        tagColor = theme.colors.accent.solid,
        tagContentColor = theme.colors.accent.onSolid,
        icon = Lucide.ChevronRight,
        iconSize = control.icon,
        iconColor = theme.colors.content.subtle,
        colorAnimation = theme.colorTransition(),
    )
}

private fun filledColors(theme: Theme): StateColors {
    val fill = theme.colors.fill
    return theme.controlColors(
        container = StateValue(default = fill.soft, hovered = fill.hover, pressed = fill.pressed),
        content = StateValue(default = theme.colors.content.strong),
    )
}

private fun outlineColors(theme: Theme): StateColors {
    val fill = theme.colors.fill
    return theme.controlColors(
        container = StateValue(default = Color.Transparent, hovered = fill.hover, pressed = fill.pressed),
        content = StateValue(default = theme.colors.content.strong),
        border = theme.colors.stroke.default,
    )
}
