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

package com.davils.kiro.ui.components.bottomnavigation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.layout.layout
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import com.davils.kiro.ui.components.Orientation
import com.davils.kiro.ui.components.primitive.colorTransition
import com.davils.kiro.ui.components.primitive.indicator.IndicatorMark
import com.davils.kiro.ui.components.primitive.navbar.NavBar
import com.davils.kiro.ui.components.primitive.navbar.NavBarEntry
import com.davils.kiro.ui.components.primitive.navbar.NavBarLook
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.accessibility.disabledAlpha
import com.davils.kiro.ui.core.motion.springOf
import com.davils.kiro.ui.core.spacing.invoke
import com.davils.kiro.ui.core.state.StateValue
import com.davils.kiro.ui.core.style.Border
import com.davils.kiro.ui.core.typography.textStyleOf

private const val PADDING_STEPS: Float = 1f
private const val GAP_STEPS: Float = 1f
private const val LABEL_STEPS: Float = 4f
private const val CONTENT_GAP_STEPS: Float = 0.5f
private const val BADGE_STEPS: Float = 1.5f
private const val WIDTH_FACTOR: Int = 2

/**
 * A bar of three to five destinations at the bottom of a screen, each an icon above its label, of which exactly one is
 * chosen and marked by a tile that slides to it.
 *
 * Use it for the main places of an application on a narrow screen. The bar is a list of tabs: it takes the focus once,
 * on the chosen destination, the arrow keys choose the neighbor and Home and End the first and the last one. A bar
 * with a fixed width, such as one that fills the screen, shares it equally between its destinations.
 *
 * @param T the type of the values that identify the destinations.
 * @param selected the value of the chosen destination.
 * @param onSelectedChange called with the value of a destination when it is chosen.
 * @param modifier the modifier of the bar.
 * @param style the look of the bar.
 * @param content the destinations, declared in the scope with [BottomNavigationScope.item].
 * @since 1.0.0
 */
@Composable
public fun <T> BottomNavigation(
    selected: T,
    onSelectedChange: (T) -> Unit,
    modifier: Modifier = Modifier,
    style: BottomNavigationStyle = bottomNavigationStyle(),
    content: BottomNavigationScope<T>.() -> Unit,
) {
    val entries = BottomNavigationScopeImpl<T>().apply(content).entries
    NavBar(
        entries = entries.map { entry ->
            NavBarEntry(value = entry.value, isEnabled = entry.isEnabled, description = null) {
                Destination(entry = entry, style = style)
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
private fun <T> Destination(entry: BottomNavigationEntry<T>, style: BottomNavigationStyle) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(style.contentGap, Alignment.CenterVertically),
    ) {
        Box {
            entry.icon()
            entry.badge?.let { badge ->
                Box(modifier = Modifier.align(Alignment.TopEnd).besideCorner(style.badgeOffset)) { badge() }
            }
        }
        Text(text = entry.label)
    }
}

private fun Modifier.besideCorner(raise: Dp): Modifier = layout { measurable, _ ->
    val placeable = measurable.measure(Constraints())
    layout(width = 0, height = 0) { placeable.placeRelative(x = 0, y = -raise.roundToPx()) }
}

private fun lookOf(style: BottomNavigationStyle): NavBarLook = NavBarLook(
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
        thickness = Dp.Unspecified,
        length = Dp.Unspecified,
        isLeading = true,
        border = style.indicatorBorder,
    ),
    indicatorLeading = style.indicatorLeading,
    indicatorTrailing = style.indicatorTrailing,
    colorAnimation = style.colorAnimation,
    disabledAlpha = style.disabledAlpha,
)

internal fun defaultBottomNavigationStyle(theme: Theme): BottomNavigationStyle {
    val colors = theme.colors
    val control = theme.sizes.lg
    val tile = theme.radii.shape(theme.radii.md)
    val label = theme.textStyleOf(size = theme.typography.scale.xs, weight = FontWeight.Medium)
    return BottomNavigationStyle(
        padding = theme.spacing(steps = PADDING_STEPS),
        gap = theme.spacing(steps = GAP_STEPS),
        shape = RectangleShape,
        containerColor = colors.surface.raised,
        border = Border(width = theme.borders.thin, color = colors.stroke.default),
        itemHeight = control.height + theme.spacing(steps = LABEL_STEPS),
        itemMinWidth = control.height * WIDTH_FACTOR,
        itemPadding = control.padding,
        itemShape = tile,
        contentGap = theme.spacing(steps = CONTENT_GAP_STEPS),
        iconSize = control.icon,
        textStyle = label.copy(textAlign = TextAlign.Center),
        content = StateValue(
            default = colors.content.subtle,
            hovered = colors.content.strong,
            selected = colors.content.strong,
        ),
        hoverColor = colors.fill.hover,
        badgeOffset = theme.spacing(steps = BADGE_STEPS),
        indicatorColor = colors.fill.soft,
        indicatorBorder = Border(width = theme.borders.thin, color = colors.stroke.default),
        indicatorShape = tile,
        indicatorLeading = theme.springOf(theme.motion.indicator.leading),
        indicatorTrailing = theme.springOf(theme.motion.indicator.trailing),
        colorAnimation = theme.colorTransition(),
        disabledAlpha = theme.disabledAlpha,
    )
}
