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

package com.davils.kiro.ui.components.sidebar

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.snap
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredWidth
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.isCtrlPressed
import androidx.compose.ui.input.key.isMetaPressed
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import com.davils.kiro.ui.components.IconPlacement
import com.davils.kiro.ui.components.button.Button
import com.davils.kiro.ui.components.button.ButtonSize
import com.davils.kiro.ui.components.button.ButtonVariant
import com.davils.kiro.ui.components.primitive.interaction.collectInteractionState
import com.davils.kiro.ui.components.primitive.layout.mirroredInRtl
import com.davils.kiro.ui.components.primitive.motion.animatedWidth
import com.davils.kiro.ui.components.primitive.overlay.Side
import com.davils.kiro.ui.components.primitive.surface.boxShadow
import com.davils.kiro.ui.components.primitive.surface.surface
import com.davils.kiro.ui.components.sidebar.resize.SidebarHandle
import com.davils.kiro.ui.components.sidebar.resize.reachOf
import com.davils.kiro.ui.components.theme
import com.davils.kiro.ui.core.accessibility.scaledWithText
import com.davils.kiro.ui.core.content.LocalContentColor
import com.davils.kiro.ui.core.content.LocalTextStyle
import com.davils.kiro.ui.core.focus.focusAnchor
import com.davils.kiro.ui.core.state.InteractionState
import com.davils.kiro.ui.core.state.pressableCursor
import com.davils.kiro.ui.core.style.Border
import com.davils.kore.core.annotation.DavilsInternal

/**
 * Lays out a [Sidebar] and a [SidebarInset] in a row that fills its space and shares a [SidebarState] and a
 * [SidebarVariant] with them.
 *
 * While [isShortcutEnabled] is `true`, Ctrl+B or Cmd+B inside the provider opens or closes the sidebars.
 *
 * @param state whether the sidebars are open.
 * @param modifier the modifier of the row.
 * @param variant the look of the sidebars and of the inset.
 * @param isShortcutEnabled whether Ctrl+B or Cmd+B toggles the sidebars.
 * @param style the style of the sidebar, by default the style of the theme.
 * @param content the sidebars and the inset.
 * @since 1.0.0
 */
@Composable
public fun SidebarProvider(
    state: SidebarState,
    modifier: Modifier = Modifier,
    variant: SidebarVariant = SidebarVariant.Sidebar,
    isShortcutEnabled: Boolean = true,
    style: SidebarStyle = sidebarStyle(),
    content: @Composable RowScope.() -> Unit,
) {
    val shortcut = Modifier.onKeyEvent { event ->
        val isModified = event.isCtrlPressed || event.isMetaPressed
        val isToggle = isShortcutEnabled && isModified && event.type == KeyEventType.KeyDown && event.key == Key.B
        if (isToggle) state.toggle()
        isToggle
    }
    val backdrop = style.container.takeIf { variant == SidebarVariant.Inset } ?: style.background
    CompositionLocalProvider(LocalSidebar provides SidebarContext(state = state, variant = variant)) {
        Row(modifier = modifier.then(Modifier.fillMaxSize().background(backdrop).then(shortcut)), content = content)
    }
}

/**
 * A panel at the side of a [SidebarProvider] that holds navigation, built from a [SidebarHeader], a
 * [SidebarContent] with groups and menus, and a [SidebarFooter].
 *
 * The sidebar opens and closes with the [SidebarState] of its provider, animating its width, and collapses as
 * [collapsible] says. While it is collapsed to its icons, group labels, actions and badges hide and menu buttons show
 * their tooltip.
 *
 * A sidebar that [isResizable] has the [SidebarState.width] of its provider. The user drags its inner edge between
 * [SidebarStyle.minWidth] and [SidebarStyle.maxWidth]; far below the least width it collapses, and the edge of a
 * collapsed one opens it again. A double click returns to the width of the style. With the focus on the edge the arrow
 * keys change the width, and Enter collapses or opens the sidebar.
 *
 * @param modifier the modifier of the sidebar.
 * @param side the side of the window at which the sidebar sits, which decides where its edge line and its rail are.
 * @param collapsible how the sidebar collapses when its state is closed.
 * @param isRailShown whether a rail at the inner edge of the sidebar toggles it when it is clicked.
 * @param isResizable whether the inner edge of the sidebar changes its width.
 * @param style the style of the sidebar, by default the style of the theme.
 * @param content the content of the sidebar, laid out in a column.
 * @since 1.0.0
 */
@Composable
public fun Sidebar(
    modifier: Modifier = Modifier,
    side: Side = Side.Start,
    collapsible: SidebarCollapsible = SidebarCollapsible.Offcanvas,
    isRailShown: Boolean = false,
    isResizable: Boolean = false,
    style: SidebarStyle = sidebarStyle(),
    content: @Composable ColumnScope.() -> Unit,
) {
    val context = LocalSidebar.current
    val state = context.state
    val isOpen = state.isOpen || collapsible == SidebarCollapsible.None
    val isPadded = context.variant != SidebarVariant.Sidebar
    val iconWidth = style.iconWidth + (style.floatingPadding * 2).takeIf { isPadded }.orZero()
    val full = wantedWidthOf(state = state, isResizable = isResizable, style = style).scaledWithText()
    val closed = closedWidthOf(collapsible = collapsible, icon = iconWidth.scaledWithText())
    val target = full.takeIf { isOpen } ?: closed ?: full
    val animation = snap<Dp>().takeIf { state.isDragged } ?: style.widthAnimation
    val width = animateDpAsState(targetValue = target, animationSpec = animation)
    val isIconCollapsed = !isOpen && collapsible == SidebarCollapsible.Icon
    val iconPanel = Modifier.animatedWidth(width)
    val panelWidth = iconPanel.takeIf { collapsible == SidebarCollapsible.Icon } ?: Modifier.width(full)
    val alignment = Alignment.End.takeIf { side == Side.Start } ?: Alignment.Start
    CompositionLocalProvider(
        LocalIconCollapsed provides isIconCollapsed,
        LocalContentColor provides style.content,
        LocalTextStyle provides style.textStyle,
    ) {
        val place = modifier.then(Modifier.zIndex(1f).takeIf { isResizable } ?: Modifier)
        Box(modifier = place.animatedWidth(width).fillMaxHeight()) {
            val isGone = !isOpen && collapsible == SidebarCollapsible.Offcanvas
            val panel = Modifier.matchParentSize().clipToBounds()
            Box(modifier = panel.leavingWindow(isGone = isGone, width = width)) {
                val unbounded = Modifier.wrapContentWidth(align = alignment, unbounded = true)
                Box(modifier = unbounded.then(panelWidth).fillMaxHeight()) {
                    SidebarPanel(variant = context.variant, side = side, style = style, content = content)
                }
            }
            if (isRailShown) SidebarRail(side = side, style = style, onToggle = state::toggle)
            if (isResizable && (!isGone || state.isDragged)) {
                val reach = reachOf(style = style, current = target, collapsed = closed)
                SidebarHandle(state = state, reach = reach, side = side, style = style)
            }
        }
    }
}

@Composable
private fun SidebarPanel(
    variant: SidebarVariant,
    side: Side,
    style: SidebarStyle,
    content: @Composable ColumnScope.() -> Unit,
) {
    val isFloating = variant == SidebarVariant.Floating
    val isPlain = variant == SidebarVariant.Sidebar
    val outer = Modifier.padding(style.floatingPadding).takeUnless { isPlain } ?: Modifier
    val line = Border(width = theme.borders.thin, color = style.border)
    val face = floatingFaceOf(isFloating = isFloating, style = style, ring = line)
    val edge = edgeOf(isShown = isPlain, side = side, line = line)
    val panel = Modifier
        .fillMaxSize()
        .then(outer)
        .then(face)
        .then(edge)
    Column(modifier = panel, content = content)
}

private fun floatingFaceOf(isFloating: Boolean, style: SidebarStyle, ring: Border): Modifier {
    if (!isFloating) return Modifier.background(style.container)
    return Modifier
        .boxShadow(shape = style.floatingShape, shadow = style.shadow)
        .surface(shape = style.floatingShape, color = style.container, ring = ring)
}

private fun Modifier.edgeLine(side: Side, line: Border): Modifier = drawBehind {
    val stroke = line.width.toPx()
    val isLeading = side == Side.Start
    val x = (size.width - stroke / 2).takeIf { isLeading } ?: stroke / 2
    drawLine(color = line.color, start = Offset(x, 0f), end = Offset(x, size.height), strokeWidth = stroke)
}

@Composable
private fun BoxScope.SidebarRail(side: Side, style: SidebarStyle, onToggle: () -> Unit) {
    val source = remember { MutableInteractionSource() }
    val state = source.collectInteractionState()
    val isLeading = side == Side.Start
    val label = style.toggleLabel
    val alignment = Alignment.CenterEnd.takeIf { isLeading } ?: Alignment.CenterStart
    val inside = minOf(a = style.railWidth / 2, b = style.section)
    val outside = style.railWidth - inside
    val line = Border(width = theme.borders.thick, color = railColorOf(state = state, style = style))
    Box(
        modifier = Modifier
            .align(alignment)
            .offset(x = outside.takeIf { isLeading } ?: -outside)
            .fillMaxHeight()
            .requiredWidth(style.railWidth)
            .then(railLine(line = line, inset = inside, isLeading = isLeading))
            .hoverable(interactionSource = source)
            .pressableCursor()
            .focusAnchor()
            .clickable(interactionSource = source, indication = null, role = Role.Button, onClick = onToggle)
            .semantics { contentDescription = label },
    )
}

/**
 * A ghost icon button that opens or closes the sidebars of the enclosing [SidebarProvider].
 *
 * @param modifier the modifier of the button.
 * @param style the style of the sidebar, which gives the icon and the label of the button.
 * @since 1.0.0
 */
@Composable
public fun SidebarTrigger(modifier: Modifier = Modifier, style: SidebarStyle = sidebarStyle()) {
    val state = LocalSidebar.current.state
    val label = style.toggleLabel
    Button(
        onClick = state::toggle,
        modifier = modifier.semantics { contentDescription = label },
        variant = ButtonVariant.Ghost,
        size = ButtonSize.IconSm,
    ) {
        val inline = this
        Box(
            modifier = Modifier.mirroredInRtl(),
        ) { inline.Icon(icon = style.triggerIcon, placement = IconPlacement.Inline) }
    }
}

/**
 * The main content next to a [Sidebar], which takes the remaining width of the [SidebarProvider].
 *
 * Next to a [SidebarVariant.Inset] sidebar the content sits in a raised panel with rounded corners and a shadow;
 * otherwise it fills its space with the background color of the style.
 *
 * @param modifier the modifier of the content.
 * @param style the style of the sidebar, by default the style of the theme.
 * @param content the content, laid out in a column.
 * @since 1.0.0
 */
@Composable
public fun RowScope.SidebarInset(
    modifier: Modifier = Modifier,
    style: SidebarStyle = sidebarStyle(),
    content: @Composable ColumnScope.() -> Unit,
) {
    val isInset = LocalSidebar.current.variant == SidebarVariant.Inset
    val face = insetFaceOf(isInset = isInset, style = style)
    Column(modifier = modifier.then(Modifier.weight(1f).fillMaxHeight().then(face)), content = content)
}

private fun insetFaceOf(isInset: Boolean, style: SidebarStyle): Modifier {
    if (!isInset) return Modifier.background(style.background)
    return Modifier
        .padding(style.floatingPadding)
        .boxShadow(shape = style.insetShape, shadow = style.shadow)
        .surface(shape = style.insetShape, color = style.background)
}

private fun railColorOf(state: InteractionState, style: SidebarStyle): Color {
    if (state.isFocusVisible) return style.ring
    return style.border.takeIf { state.isHovered } ?: Color.Transparent
}

private fun railLine(line: Border, inset: Dp, isLeading: Boolean): Modifier = Modifier.drawBehind {
    val isInsideLeft = isLeading == (layoutDirection == LayoutDirection.Ltr)
    val x = inset.toPx().takeIf { isInsideLeft } ?: size.width - inset.toPx()
    drawLine(
        color = line.color,
        start = Offset(x = x, y = 0f),
        end = Offset(x = x, y = size.height),
        strokeWidth = line.width.toPx(),
    )
}

private fun edgeOf(isShown: Boolean, side: Side, line: Border): Modifier {
    if (!isShown) return Modifier
    return Modifier.edgeLine(side = side, line = line)
}

private fun wantedWidthOf(state: SidebarState, isResizable: Boolean, style: SidebarStyle): Dp {
    val chosen = state.width.takeIf { isResizable } ?: return style.width
    val most = maxOf(a = style.maxWidth, b = style.minWidth)
    return chosen.coerceIn(minimumValue = style.minWidth, maximumValue = most)
}

private fun closedWidthOf(collapsible: SidebarCollapsible, icon: Dp): Dp? = when (collapsible) {
    SidebarCollapsible.Offcanvas -> 0.dp
    SidebarCollapsible.Icon -> icon
    SidebarCollapsible.None -> null
}

private fun Dp?.orZero(): Dp = this ?: 0.dp
