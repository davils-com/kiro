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

package com.davils.kiro.ui.components.floatingpanel

import androidx.compose.animation.core.AnimationSpec
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.snap
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.components.IconPlacement
import com.davils.kiro.ui.components.button.Button
import com.davils.kiro.ui.components.button.ButtonSize
import com.davils.kiro.ui.components.button.ButtonStyleKey
import com.davils.kiro.ui.components.button.ButtonVariant
import com.davils.kiro.ui.components.primitive.motion.sizeTransition
import com.davils.kiro.ui.components.primitive.overlay.LocalPane
import com.davils.kiro.ui.components.primitive.overlay.PaneBond
import com.davils.kiro.ui.components.primitive.overlay.PaneTitle
import com.davils.kiro.ui.components.primitive.overlay.PanelStyle
import com.davils.kiro.ui.components.primitive.surface.boxShadow
import com.davils.kiro.ui.components.primitive.surface.surface
import com.davils.kiro.ui.components.primitive.textStyleOf
import com.davils.kiro.ui.components.texts.ComponentTexts
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.accessibility.pane
import com.davils.kiro.ui.core.accessibility.scaledWithText
import com.davils.kiro.ui.core.content.LocalContentColor
import com.davils.kiro.ui.core.content.LocalTextStyle
import com.davils.kiro.ui.core.focus.focusScope
import com.davils.kiro.ui.core.focus.rememberFocusScopeState
import com.davils.kiro.ui.core.spacing.invoke
import com.davils.kiro.ui.core.style.Border
import com.davils.kiro.ui.icons.IconGraphic
import com.davils.kiro.ui.icons.lucide.Lucide
import com.davils.kiro.ui.icons.lucide.Maximize2
import com.davils.kiro.ui.icons.lucide.Minimize2
import com.davils.kiro.ui.icons.lucide.Minus
import com.davils.kiro.ui.icons.lucide.X

private const val PADDING_STEPS: Float = 3f
private const val HEADER_STEPS: Float = 2f
private const val CONTROL_GAP_STEPS: Float = 0.5f
private const val EDGE_STEPS: Float = 1.5f
private const val CORNER_STEPS: Float = 3f
private const val STEP_STEPS: Float = 2f
private const val LARGE_STEP_STEPS: Float = 8f
private const val MIN_WIDTH_STEPS: Float = 48f
private const val MIN_HEIGHT_STEPS: Float = 24f

/**
 * A window that floats inside its container: a titled panel that can be moved by its header, resized at its edges and
 * corners, reduced to its header, enlarged to the whole container and closed.
 *
 * The panel is not modal: the content behind it stays usable and the panel does not take the focus when it appears.
 * Everything a pointer can do the keyboard can do too. While the header has the focus the arrow keys move the panel by
 * a step, with Shift by a larger step, and with Alt they resize it; the buttons of the header minimize, maximize,
 * restore and close it. A click on the title opens a menu that moves the panel to a corner or the center and makes it
 * larger or smaller, so that nothing needs a drag. The panel never leaves its container, which has to have a limited
 * size, and its position, its size and its mode live in [state].
 *
 * @param state the position, the size and the mode of the panel.
 * @param title the title in the header, which a screen reader says as the name of the panel.
 * @param modifier the modifier of the area the panel floats in, which fills its container.
 * @param style the look, the steps and the texts of the panel.
 * @param controls the buttons at the end of the header, by default the [FloatingPanelControls].
 * @param content the content of the panel below its header.
 * @since 1.0.0
 */
@Composable
public fun FloatingPanel(
    state: FloatingPanelState,
    title: String,
    modifier: Modifier = Modifier,
    style: FloatingPanelStyle = floatingPanelStyle(),
    controls: @Composable RowScope.() -> Unit = { FloatingPanelControls(state = state, style = style) },
    content: @Composable BoxScope.() -> Unit,
) {
    if (!state.isOpen) return
    val smallest = DpSize(width = style.minSize.width.scaledWithText(), height = style.minSize.height.scaledWithText())
    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val area = Size(width = maxWidth.value, height = maxHeight.value)
        val floor = Size(width = smallest.width.value, height = smallest.height.value)
        SideEffect { state.contain(area = area, floor = floor) }
        val motion = snap<Dp>().takeIf { state.isDragging } ?: style.frameAnimation
        val frame = animated(frame = state.shown(area = area, floor = floor), animation = motion)
        Box(modifier = Modifier.offset(x = frame.left.dp, y = frame.top.dp)) {
            val isMinimized = state.mode == FloatingPanelMode.Minimized
            val extent = Modifier.width(frame.width.dp).takeIf { isMinimized } ?: Modifier.size(frame.size.dpSize)
            Surface(modifier = extent, title = title, style = style) {
                Header(state = state, title = title, style = style, controls = controls)
                if (!isMinimized) {
                    val body = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .clipToBounds()
                        .padding(style.panel.padding)
                    Box(modifier = body, content = content)
                }
            }
            if (state.mode == FloatingPanelMode.Floating) ResizeHandles(state = state, style = style)
        }
    }
}

/**
 * The buttons of the header of a [FloatingPanel]: one that reduces the panel to its header, one that lets it fill its
 * container and one that closes it. The first two give a minimized and a maximized panel its size back.
 *
 * @param state the state of the panel the buttons change.
 * @param modifier the modifier of the row of buttons.
 * @param style the style that gives the look, the icons and the spoken labels of the buttons.
 * @since 1.0.0
 */
@Composable
public fun FloatingPanelControls(
    state: FloatingPanelState,
    modifier: Modifier = Modifier,
    style: FloatingPanelStyle = floatingPanelStyle(),
) {
    val isMinimized = state.mode == FloatingPanelMode.Minimized
    val isMaximized = state.mode == FloatingPanelMode.Maximized
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(style.controlGap),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Control(
            icon = style.restoreIcon.takeIf { isMinimized } ?: style.minimizeIcon,
            label = style.restoreLabel.takeIf { isMinimized } ?: style.minimizeLabel,
            style = style,
            onClick = state::restore.takeIf { isMinimized } ?: state::minimize,
        )
        Control(
            icon = style.restoreIcon.takeIf { isMaximized } ?: style.maximizeIcon,
            label = style.restoreLabel.takeIf { isMaximized } ?: style.maximizeLabel,
            style = style,
            onClick = state::restore.takeIf { isMaximized } ?: state::maximize,
        )
        Control(icon = style.closeIcon, label = style.closeLabel, style = style, onClick = state::close)
    }
}

@Composable
private fun Control(icon: IconGraphic, label: String, style: FloatingPanelStyle, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        modifier = Modifier.semantics { contentDescription = label },
        style = style.controls,
    ) { Icon(icon = icon, placement = IconPlacement.Inline) }
}

@Composable
private fun Surface(
    modifier: Modifier,
    title: String,
    style: FloatingPanelStyle,
    content: @Composable ColumnScope.() -> Unit,
) {
    val bond = remember { PaneBond() }
    val panel = style.panel
    CompositionLocalProvider(
        LocalContentColor provides panel.content,
        LocalTextStyle provides style.textStyle,
        LocalPane provides bond,
    ) {
        PaneTitle(title)
        Column(
            modifier = modifier.then(
                Modifier
                    .boxShadow(shape = panel.shape, shadow = panel.shadow)
                    .surface(shape = panel.shape, color = panel.container, ring = panel.ring)
                    .clip(panel.shape)
                    .pointerInput(Unit) { detectTapGestures {} }
                    .pane(title = bond.title)
                    .focusScope(state = rememberFocusScopeState()),
            ),
            content = content,
        )
    }
}

@Composable
private fun Header(
    state: FloatingPanelState,
    title: String,
    style: FloatingPanelStyle,
    controls: @Composable RowScope.() -> Unit,
) {
    val density = LocalDensity.current.density
    val line = style.headerBorder.takeIf { state.mode != FloatingPanelMode.Minimized }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .onSizeChanged { size -> state.header = size.height / density }
            .heightIn(min = style.headerHeight.scaledWithText())
            .background(style.headerContainer)
            .bottomLine(line)
            .panelDrag(state = state)
            .padding(horizontal = style.headerPadding),
        horizontalArrangement = Arrangement.spacedBy(style.headerGap),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        PanelMenu(state = state, title = title, style = style, modifier = Modifier.weight(1f))
        controls()
    }
}

@Composable
private fun animated(frame: Rect, animation: AnimationSpec<Dp>): Rect {
    val left by animateDpAsState(targetValue = frame.left.dp, animationSpec = animation)
    val top by animateDpAsState(targetValue = frame.top.dp, animationSpec = animation)
    val width by animateDpAsState(targetValue = frame.width.dp, animationSpec = animation)
    val height by animateDpAsState(targetValue = frame.height.dp, animationSpec = animation)
    return Rect(left = left.value, top = top.value, right = left.value + width.value, bottom = top.value + height.value)
}

private val Size.dpSize: DpSize
    get() = DpSize(width = width.dp, height = height.dp)

internal fun defaultFloatingPanelStyle(theme: Theme): FloatingPanelStyle {
    val colors = theme.colors
    val scale = theme.typography.scale
    val buttons = theme.components.resolve(ButtonStyleKey, theme)
    val texts = ComponentTexts.floatingPanel
    val line = Border(width = theme.borders.thin, color = colors.stroke.default)
    return FloatingPanelStyle(
        panel = PanelStyle(
            container = colors.surface.overlay,
            content = colors.content.strong,
            shape = RoundedCornerShape(theme.radii.lg),
            ring = line,
            shadow = theme.shadows.lg,
            padding = theme.spacing(PADDING_STEPS),
        ),
        textStyle = theme.textStyleOf(size = scale.sm),
        headerHeight = theme.sizes.lg.height,
        headerPadding = theme.spacing(HEADER_STEPS),
        headerGap = theme.spacing(HEADER_STEPS),
        headerContainer = colors.surface.raised,
        headerBorder = line,
        titleStyle = theme.textStyleOf(size = scale.sm, weight = FontWeight.Medium),
        titleColor = colors.content.strong,
        handleShape = RoundedCornerShape(theme.radii.sm),
        handlePadding = theme.spacing(1f),
        handleLabel = FloatingPanelText(theme.formats)::handle,
        moveLabel = FloatingPanelText(theme.formats)::move,
        largerLabel = texts.larger.text(theme.formats),
        smallerLabel = texts.smaller.text(theme.formats),
        controls = buttons.resolve(theme, ButtonVariant.Ghost, ButtonSize.IconSm),
        controlGap = theme.spacing(CONTROL_GAP_STEPS),
        minimizeIcon = Lucide.Minus,
        maximizeIcon = Lucide.Maximize2,
        restoreIcon = Lucide.Minimize2,
        closeIcon = Lucide.X,
        minimizeLabel = texts.minimize.text(theme.formats),
        maximizeLabel = texts.maximize.text(theme.formats),
        restoreLabel = texts.restore.text(theme.formats),
        closeLabel = texts.close.text(theme.formats),
        edgeArea = theme.spacing(EDGE_STEPS),
        cornerArea = theme.spacing(CORNER_STEPS),
        step = theme.spacing(STEP_STEPS),
        largeStep = theme.spacing(LARGE_STEP_STEPS),
        minSize = DpSize(width = theme.spacing(MIN_WIDTH_STEPS), height = theme.spacing(MIN_HEIGHT_STEPS)),
        frameAnimation = theme.sizeTransition(),
    )
}
