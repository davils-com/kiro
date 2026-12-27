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

package com.davils.kiro.ui.components.drawer

import androidx.compose.animation.core.animate
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.layout
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import com.davils.kiro.ui.components.primitive.motion.spatialSpring
import com.davils.kiro.ui.components.primitive.overlay.ModalLayer
import com.davils.kiro.ui.components.primitive.overlay.PaneDescription
import com.davils.kiro.ui.components.primitive.overlay.PaneTitle
import com.davils.kiro.ui.components.primitive.overlay.Physical
import com.davils.kiro.ui.components.primitive.overlay.Side
import com.davils.kiro.ui.components.primitive.overlay.drawerTransitions
import com.davils.kiro.ui.components.primitive.overlay.latched
import com.davils.kiro.ui.components.primitive.overlay.physicalSideOf
import com.davils.kiro.ui.components.primitive.surface.surface
import com.davils.kiro.ui.components.sheet.EdgeExtent
import com.davils.kiro.ui.components.sheet.alignmentOf
import com.davils.kiro.ui.components.sheet.edgeSized
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.components.theme
import com.davils.kiro.ui.core.accessibility.scaledWithText
import com.davils.kiro.ui.core.content.LocalContentColor
import com.davils.kiro.ui.core.content.LocalTextStyle
import com.davils.kiro.ui.core.focus.focusScope
import com.davils.kiro.ui.core.focus.rememberFocusScopeState
import kotlin.math.roundToInt

private const val ANSWER_FRAMES: Int = 2

/**
 * A modal panel that slides in from an edge of the window over a scrim and can be dragged away.
 *
 * A drawer at the top or bottom edge opens to the first snap point of the style, a fraction of the height of the window
 * less the edge inset, and can be dragged between the snap points; dragged far enough below the first one, it asks to
 * be closed. With more than one snap point its handle takes the focus: the arrow keys, Home and End move the drawer
 * between them, and a screen reader does the same. A drawer at the start or end edge takes a fraction of the width of
 * the window and asks to be closed when it is dragged further than the dismiss fraction of its width. With a [size] the
 * drawer has only that one. A click on the scrim and the Escape key ask to close it too.
 *
 * @param open whether the drawer is shown.
 * @param onOpenChange called with `false` when the drawer asks to be closed.
 * @param modifier the modifier of the panel of the drawer.
 * @param side the edge of the window the drawer slides in from; start and end follow the layout direction.
 * @param size the width of the panel at the start or end edge, or its height at the top or bottom edge, which grows
 * with the size of the text, or `null` for the snap points or the share of the window that the style gives.
 * @param style the style of the drawer.
 * @param content the content of the drawer, laid out in a column.
 * @throws IllegalArgumentException if the drawer is at the top or bottom edge and the snap points of [style] are
 * empty.
 * @since 1.0.0
 */
@Composable
public fun Drawer(
    open: Boolean,
    onOpenChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    side: Side = Side.Bottom,
    size: Dp? = null,
    style: DrawerStyle = drawerStyle(),
    content: @Composable ColumnScope.() -> Unit,
) {
    val shown = latched(value = side, isOpen = open)
    val physical = physicalSideOf(side = shown, isRtl = LocalLayoutDirection.current == LayoutDirection.Rtl)
    ModalLayer(
        isOpen = open,
        onDismiss = { onOpenChange(false) },
        isScrimDismissing = true,
        scrim = style.scrim,
        transitions = drawerTransitions(motion = theme.motion, physical = physical),
        alignment = alignmentOf(physical),
    ) {
        CompositionLocalProvider(
            LocalContentColor provides style.content,
            LocalTextStyle provides style.textStyle,
            LocalDrawerPhysical provides physical,
        ) {
            DrawerPanel(
                isOpen = open,
                physical = physical,
                size = size?.scaledWithText(),
                modifier = modifier,
                style = style,
                onDismiss = { onOpenChange(false) },
                content = content,
            )
        }
    }
}

@Composable
private fun DrawerPanel(
    isOpen: Boolean,
    physical: Physical,
    size: Dp?,
    modifier: Modifier,
    style: DrawerStyle,
    onDismiss: () -> Unit,
    content: @Composable ColumnScope.() -> Unit,
) {
    val shape = shapeOf(physical = physical, radius = style.radius)
    val face = Modifier.surface(shape = shape, color = style.container, border = style.border)
    if (isVertical(physical)) {
        EdgeDrawer(
            isOpen = isOpen,
            physical = physical,
            size = size,
            modifier = modifier,
            face = face,
            style = style,
            onDismiss = onDismiss,
            content = content,
        )
        return
    }
    SideDrawer(
        isOpen = isOpen,
        physical = physical,
        size = size,
        modifier = modifier,
        face = face,
        style = style,
        onDismiss = onDismiss,
        content = content,
    )
}

@Composable
private fun EdgeDrawer(
    isOpen: Boolean,
    physical: Physical,
    size: Dp?,
    modifier: Modifier,
    face: Modifier,
    style: DrawerStyle,
    onDismiss: () -> Unit,
    content: @Composable ColumnScope.() -> Unit,
) {
    val height = with(LocalDensity.current) { size?.toPx() }
    val snaps = remember(style.snapPoints, height) { DrawerSnaps(points = style.snapPoints, size = height) }
    val isStillOpen by rememberUpdatedState(isOpen)
    val sign = dismissSignOf(physical)
    val spring = theme.spatialSpring<Float>()
    val drag = Modifier.draggable(
        state = rememberDraggableState { delta -> snaps.drag(-delta * sign) },
        orientation = orientationOf(physical),
        onDragStopped = {
            val target = snaps.targetOf(style.dismissFraction)
            target?.let { stop -> snaps.settle(target = stop, spec = spring) }
            if (target == null && isRefused(onDismiss = onDismiss) { isStillOpen }) snaps.rest(spring)
        },
    )
    LaunchedEffect(isOpen) { if (isOpen && snaps.isAway) snaps.rest(spring) }
    val handle: @Composable () -> Unit = {
        if (snaps.isAdjustable) DrawerSnapHandle(snaps = snaps, physical = physical, style = style)
        if (!snaps.isAdjustable) DrawerHandle(isVertical = true, style = style, color = style.handleColor)
    }
    Column(
        modifier = modifier.then(
            Modifier
                .fillMaxWidth()
                .snapped(snaps = snaps, inset = style.edgeInset)
                .then(face)
                .then(drag)
                .focusScope(state = rememberFocusScopeState(), isEntered = true),
        ),
    ) {
        if (isHandleFirst(physical)) handle()
        Column(modifier = Modifier.weight(1f).clipToBounds(), content = content)
        if (!isHandleFirst(physical)) handle()
    }
}

@Composable
private fun SideDrawer(
    isOpen: Boolean,
    physical: Physical,
    size: Dp?,
    modifier: Modifier,
    face: Modifier,
    style: DrawerStyle,
    onDismiss: () -> Unit,
    content: @Composable ColumnScope.() -> Unit,
) {
    var offset by remember { mutableFloatStateOf(0f) }
    var extent by remember { mutableFloatStateOf(1f) }
    val sign = dismissSignOf(physical)
    val spring = theme.spatialSpring<Float>()
    val isStillOpen by rememberUpdatedState(isOpen)
    val rest: suspend () -> Unit = {
        animate(initialValue = offset, targetValue = 0f, animationSpec = spring) { value, _ -> offset = value }
    }
    val drag = Modifier.draggable(
        state = rememberDraggableState { delta -> offset = (offset + delta * sign).coerceAtLeast(0f) },
        orientation = orientationOf(physical),
        onDragStopped = {
            val isFar = offset > extent * style.dismissFraction
            val isKept = !isFar || isRefused(onDismiss = onDismiss) { isStillOpen }
            if (isKept) rest()
        },
    )
    LaunchedEffect(isOpen) { if (isOpen) rest() }
    val isFirst = isHandleFirst(physical) != (LocalLayoutDirection.current == LayoutDirection.Rtl)
    val handle: @Composable () -> Unit = {
        DrawerHandle(isVertical = false, style = style, color = style.handleColor)
    }
    Row(
        modifier = modifier.then(
            Modifier
                .graphicsLayer { translationX = offset * sign }
                .edgeSized(physical, EdgeExtent(size, style.sideFraction, style.minSize))
                .onSizeChanged { panel -> extent = panel.width.toFloat() }
                .then(face)
                .then(drag)
                .focusScope(state = rememberFocusScopeState(), isEntered = true),
        ),
    ) {
        if (isFirst) handle()
        Column(modifier = Modifier.weight(1f), content = content)
        if (!isFirst) handle()
    }
}

private suspend fun isRefused(onDismiss: () -> Unit, isStillOpen: () -> Boolean): Boolean {
    onDismiss()
    repeat(ANSWER_FRAMES) { withFrameNanos {} }
    return isStillOpen()
}

private fun Modifier.snapped(snaps: DrawerSnaps, inset: Dp): Modifier = layout { measurable, constraints ->
    val space = (constraints.maxHeight - inset.roundToPx()).coerceAtLeast(0)
    snaps.measure(space.toFloat())
    val height = snaps.shown.roundToInt().coerceIn(minimumValue = 0, maximumValue = space)
    val placeable = measurable.measure(constraints.copy(minHeight = height, maxHeight = height))
    layout(width = placeable.width, height = placeable.height) { placeable.place(x = 0, y = 0) }
}

@Composable
internal fun DrawerHandle(isVertical: Boolean, style: DrawerStyle, color: Color, modifier: Modifier = Modifier) {
    val area = handleAreaOf(isVertical = isVertical, style = style)
    val bar = handleBarOf(isVertical = isVertical, style = style)
    Box(modifier = modifier.then(area), contentAlignment = Alignment.Center) {
        Box(modifier = bar.background(color = color, shape = CircleShape))
    }
}

private fun handleAreaOf(isVertical: Boolean, style: DrawerStyle): Modifier {
    if (isVertical) return Modifier.fillMaxWidth().height(style.handleArea)
    return Modifier.fillMaxHeight().width(style.handleArea)
}

private fun handleBarOf(isVertical: Boolean, style: DrawerStyle): Modifier {
    if (isVertical) return Modifier.size(width = style.handleLength, height = style.handleThickness)
    return Modifier.size(width = style.handleThickness, height = style.handleLength)
}

/**
 * The header of a [Drawer]: a column for its title and description with the section padding of the style above and to
 * the sides, centered in a drawer at the top or bottom edge.
 *
 * @param modifier the modifier of the header.
 * @param style the style of the drawer.
 * @param content the title and description of the header.
 * @since 1.0.0
 */
@Composable
public fun DrawerHeader(
    modifier: Modifier = Modifier,
    style: DrawerStyle = drawerStyle(),
    content: @Composable ColumnScope.() -> Unit,
) {
    val isCentered = isVertical(LocalDrawerPhysical.current)
    Column(
        modifier = modifier.fillMaxWidth().padding(
            start = style.sectionPadding,
            top = style.sectionPadding,
            end = style.sectionPadding,
        ),
        verticalArrangement = Arrangement.spacedBy(style.headerGap),
        horizontalAlignment = Alignment.CenterHorizontally.takeIf { isCentered } ?: Alignment.Start,
        content = content,
    )
}

/**
 * The content between the header and the footer of a [Drawer], laid out in a column with the section padding of the
 * style on every side.
 *
 * @param modifier the modifier of the body.
 * @param style the style that gives the padding and the gap of the body.
 * @param content the content of the body.
 * @since 1.0.0
 */
@Composable
public fun DrawerBody(
    modifier: Modifier = Modifier,
    style: DrawerStyle = drawerStyle(),
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(
        modifier = modifier.fillMaxWidth().padding(style.sectionPadding),
        verticalArrangement = Arrangement.spacedBy(style.bodyGap),
        content = content,
    )
}

/**
 * The footer of a [Drawer]: a column for its actions at the bottom of the drawer, with the section padding of the style
 * below and to the sides.
 *
 * @param modifier the modifier of the footer.
 * @param style the style of the drawer.
 * @param content the actions of the footer.
 * @since 1.0.0
 */
@Composable
public fun ColumnScope.DrawerFooter(
    modifier: Modifier = Modifier,
    style: DrawerStyle = drawerStyle(),
    content: @Composable ColumnScope.() -> Unit,
) {
    Spacer(modifier = Modifier.weight(1f, fill = false))
    Column(
        modifier = modifier.fillMaxWidth().padding(
            start = style.sectionPadding,
            end = style.sectionPadding,
            bottom = style.sectionPadding,
        ),
        verticalArrangement = Arrangement.spacedBy(style.footerGap),
        content = content,
    )
}

/**
 * The title of a [Drawer], centered in a drawer at the top or bottom edge and aligned to the start otherwise.
 *
 * @param text the title.
 * @param modifier the modifier of the title.
 * @param style the style of the drawer whose title style is used.
 * @since 1.0.0
 */
@Composable
public fun DrawerTitle(text: String, modifier: Modifier = Modifier, style: DrawerStyle = drawerStyle()) {
    PaneTitle(text)
    Text(
        text = text,
        modifier = modifier.semantics { heading() },
        style = style.titleStyle.copy(textAlign = alignOf(LocalDrawerPhysical.current)),
    )
}

/**
 * The description of a [Drawer], centered in a drawer at the top or bottom edge and aligned to the start otherwise.
 *
 * @param text the description.
 * @param modifier the modifier of the description.
 * @param style the style of the drawer whose description style and color are used.
 * @since 1.0.0
 */
@Composable
public fun DrawerDescription(text: String, modifier: Modifier = Modifier, style: DrawerStyle = drawerStyle()) {
    PaneDescription(text)
    Text(
        text = text,
        modifier = modifier,
        style = style.descriptionStyle.copy(textAlign = alignOf(LocalDrawerPhysical.current)),
        color = style.descriptionColor,
    )
}

private fun alignOf(physical: Physical): TextAlign {
    if (isVertical(physical)) return TextAlign.Center
    return TextAlign.Start
}
