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

package com.davils.kiro.ui.components.limelightnav

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import com.davils.kiro.ui.components.Orientation
import com.davils.kiro.ui.components.primitive.colorTransition
import com.davils.kiro.ui.components.primitive.disabledAlpha
import com.davils.kiro.ui.components.primitive.indicator.IndicatorMark
import com.davils.kiro.ui.components.primitive.motion.springOf
import com.davils.kiro.ui.components.primitive.navbar.NavBar
import com.davils.kiro.ui.components.primitive.navbar.NavBarEntry
import com.davils.kiro.ui.components.primitive.navbar.NavBarLook
import com.davils.kiro.ui.components.primitive.textStyleOf
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.spacing.invoke
import com.davils.kiro.ui.core.state.StateValue
import com.davils.kiro.ui.core.style.Border

private const val GAP_STEPS: Float = 1f
private const val HEIGHT_STEPS: Float = 2f
private const val INDICATOR_THICKNESS_STEPS: Float = 0.75f
private const val INDICATOR_WIDTH_STEPS: Float = 6f

/**
 * A navigation bar in which a short bright bar glides along the top edge to the chosen item, while the other items
 * stay quiet.
 *
 * Use it for a few places of one level, as texts, as icons or as both. The navigation is a list of tabs: it takes the
 * focus once, on the chosen item, the arrow keys choose the neighbor and Home and End the first and the last one. A
 * navigation with a fixed width shares it equally between its items.
 *
 * @param T the type of the values that identify the items.
 * @param selected the value of the chosen item.
 * @param onSelectedChange called with the value of an item when it is chosen.
 * @param modifier the modifier of the navigation.
 * @param style the look of the navigation.
 * @param content the items, declared in the scope with [LimelightNavScope.item].
 * @since 1.0.0
 */
@Composable
public fun <T> LimelightNav(
    selected: T,
    onSelectedChange: (T) -> Unit,
    modifier: Modifier = Modifier,
    style: LimelightNavStyle = limelightNavStyle(),
    content: LimelightNavScope<T>.() -> Unit,
) {
    val entries = LimelightNavScopeImpl<T>().apply(content).entries
    NavBar(
        entries = entries.map { entry ->
            val described = entry.label.takeIf { entry.content != null }
            NavBarEntry(value = entry.value, isEnabled = entry.isEnabled, description = described) {
                LimelightItem(entry = entry, style = style)
            }
        },
        selected = selected,
        onSelectedChange = onSelectedChange,
        orientation = Orientation.Horizontal,
        look = lookOf(style),
        modifier = modifier,
    )
}

@Composable
private fun <T> LimelightItem(entry: LimelightNavEntry<T>, style: LimelightNavStyle) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(style.contentGap, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        val content: @Composable RowScope.() -> Unit = entry.content ?: { Text(text = entry.label) }
        content()
    }
}

private fun lookOf(style: LimelightNavStyle): NavBarLook = NavBarLook(
    padding = style.padding,
    gap = style.gap,
    shape = style.shape,
    containerColor = style.containerColor,
    border = style.border,
    itemHeight = style.itemHeight,
    itemMinWidth = style.itemMinWidth,
    itemPadding = style.itemPadding,
    itemShape = style.itemShape,
    textStyle = style.textStyle,
    iconSize = style.iconSize,
    content = style.content,
    hoverColor = style.hoverColor,
    indicator = IndicatorMark(
        color = style.indicatorColor,
        shape = style.indicatorShape,
        thickness = style.indicatorThickness,
        length = style.indicatorWidth,
        isLeading = true,
    ),
    indicatorLeading = style.indicatorLeading,
    indicatorTrailing = style.indicatorTrailing,
    colorAnimation = style.colorAnimation,
    disabledAlpha = style.disabledAlpha,
)

internal fun defaultLimelightNavStyle(theme: Theme): LimelightNavStyle {
    val colors = theme.colors
    val control = theme.sizes.md
    return LimelightNavStyle(
        padding = Dp.Hairline,
        gap = theme.spacing(steps = GAP_STEPS),
        shape = theme.radii.shape(theme.radii.lg),
        containerColor = colors.surface.raised,
        border = Border(width = theme.borders.thin, color = colors.stroke.default),
        itemHeight = control.height + theme.spacing(steps = HEIGHT_STEPS),
        itemMinWidth = control.height + theme.spacing(steps = HEIGHT_STEPS),
        itemPadding = control.padding,
        itemShape = theme.radii.shape(theme.radii.md),
        contentGap = control.gap,
        iconSize = control.icon,
        textStyle = theme.textStyleOf(size = theme.typography.scale.sm, weight = FontWeight.Medium),
        content = StateValue(
            default = colors.content.subtle,
            hovered = colors.content.strong,
            selected = colors.content.strong,
        ),
        hoverColor = colors.fill.hover,
        indicatorColor = colors.accent.solid,
        indicatorShape = CircleShape,
        indicatorThickness = theme.spacing(steps = INDICATOR_THICKNESS_STEPS),
        indicatorWidth = theme.spacing(steps = INDICATOR_WIDTH_STEPS),
        indicatorLeading = theme.springOf(theme.motion.indicator.leading),
        indicatorTrailing = theme.springOf(theme.motion.indicator.trailing),
        colorAnimation = theme.colorTransition(),
        disabledAlpha = theme.disabledAlpha,
    )
}
