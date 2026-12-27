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

package com.davils.kiro.ui.ai.canvas

import androidx.compose.foundation.background
import androidx.compose.foundation.focusable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEvent
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.PointerInputScope
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.IntSize
import com.davils.kiro.ui.ai.kit.frameSecondsOf
import com.davils.kiro.ui.ai.kit.rememberVisibility
import com.davils.kiro.ui.ai.texts.AiTexts
import com.davils.kiro.ui.components.button.ButtonSize
import com.davils.kiro.ui.components.button.ButtonStyles
import com.davils.kiro.ui.components.button.ButtonVariant
import com.davils.kiro.ui.components.hovercard.HoverCardStyles
import com.davils.kiro.ui.components.primitive.interaction.focusOutline
import com.davils.kiro.ui.components.primitive.interaction.isChord
import com.davils.kiro.ui.components.primitive.overlay.PanelStyle
import com.davils.kiro.ui.components.primitive.surface.surface
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.content.LocalContentColor
import com.davils.kiro.ui.core.content.LocalTextStyle
import com.davils.kiro.ui.core.focus.onOwnKeyEvent
import com.davils.kiro.ui.core.spacing.invoke
import com.davils.kiro.ui.core.style.Border
import com.davils.kiro.ui.core.typography.textStyleOf
import com.davils.kiro.ui.icons.lucide.LocateFixed
import com.davils.kiro.ui.icons.lucide.Lucide
import com.davils.kiro.ui.icons.lucide.Scan
import com.davils.kiro.ui.icons.lucide.ZoomIn
import com.davils.kiro.ui.icons.lucide.ZoomOut
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.time.DurationUnit

private const val FLOWS: Int = 4
private const val MIDDLE: Float = 0.5f
private const val SPARSE: Float = 4f

private val directions: Map<Key, Offset> = mapOf(
    Key.DirectionLeft to Offset(x = -1f, y = 0f),
    Key.DirectionRight to Offset(x = 1f, y = 0f),
    Key.DirectionUp to Offset(x = 0f, y = -1f),
    Key.DirectionDown to Offset(x = 0f, y = 1f),
)
private val zoomInKeys: Set<Key> = setOf(Key.Plus, Key.Equals, Key.NumPadAdd)
private val zoomOutKeys: Set<Key> = setOf(Key.Minus, Key.NumPadSubtract)
private val resetKeys: Set<Key> = setOf(Key.Zero, Key.NumPad0)

/**
 * A canvas of nodes joined by edges that pans and zooms, for flows, graphs and agent pipelines.
 *
 * The canvas lays nothing out: each node stands at the position the caller keeps, and dragging a node or moving it
 * with the arrow keys while it is focused hands its new position to [onNodeMove]. Dragging the background pans, the
 * mouse wheel zooms around the pointer, and while the canvas is focused the arrow keys pan, plus and minus zoom and
 * zero resets the view. An edge runs as a curve from the right side of one node to the left side of another.
 *
 * @param nodes the nodes at the positions the caller keeps; a node whose position is not specified or not finite is
 * left out, together with its edges.
 * @param edges the edges between the nodes; an edge to a node that is not there is left out.
 * @param onNodeMove called with the identifier and the new position of a node the user moves.
 * @param modifier the modifier of the canvas; give it a size, since it fills the room it gets.
 * @param state the pan and the zoom of the canvas.
 * @param style the look, the motion and the texts of the canvas.
 * @param overlay content above the canvas, such as [CanvasControls] and a [CanvasPanel], placed by the caller.
 * @param node the content of a node inside its frame, by default its label.
 * @since 1.0.0
 */
@Composable
public fun NodeCanvas(
    nodes: List<CanvasNode>,
    edges: List<CanvasEdge>,
    onNodeMove: (id: String, position: DpOffset) -> Unit,
    modifier: Modifier = Modifier,
    state: NodeCanvasState = rememberNodeCanvasState(),
    style: CanvasStyle = canvasStyle(),
    overlay: @Composable BoxScope.() -> Unit = {},
    node: @Composable (CanvasNode) -> Unit = { item -> Text(text = item.label) },
) {
    val density = LocalDensity.current
    val source = remember { MutableInteractionSource() }
    val visibility = rememberVisibility()
    val hasFlow = edges.any { edge -> edge.kind == CanvasEdgeKind.Animated }
    val time = frameSecondsOf(isRunning = style.isAnimated && visibility.isShown && hasFlow)
    val worlds = nodes.map { item -> item to worldOf(position = item.position, density = density) }
    val placed = worlds.filter { (_, world) -> isPlace(world) }
    val positions = placed.associate { (item, world) -> item.id to world }
    SideEffect {
        state.positions = positions
        state.fitPadding = with(density) { style.fitPadding.toPx() }
    }
    val panStep = with(density) { style.panStep.toPx() }
    val face = Modifier
        .clipToBounds()
        .onSizeChanged { size -> state.viewport = size }
        .background(style.background)
        .drawBehind { drawGrid(state = state, style = style) }
    val input = Modifier
        .focusOutline(source = source, shape = RectangleShape)
        .onOwnKeyEvent { event -> isViewKey(event = event, state = state, step = panStep) }
        .focusable(interactionSource = source)
        .semantics { contentDescription = style.label }
        .pointerInput(state) { detectDragGestures { change, drag -> if (!change.isConsumed) state.panBy(drag) } }
        .then(wheelZoom(state))
    val view = visibility.modifier.then(face)
    Box(modifier = modifier.then(view).then(input)) {
        val path = remember { Path() }
        Spacer(
            modifier = Modifier.fillMaxSize().drawBehind {
                drawEdges(edges = edges, positions = positions, state = state, style = style, time = time, path = path)
            },
        )
        val shown = placed.map { (item, _) -> item }
        NodeLayer(nodes = shown, positions = positions, state = state, style = style, onNodeMove = onNodeMove) { item ->
            node(item)
        }
        overlay()
    }
}

@Composable
private fun NodeLayer(
    nodes: List<CanvasNode>,
    positions: Map<String, Offset>,
    state: NodeCanvasState,
    style: CanvasStyle,
    onNodeMove: (id: String, position: DpOffset) -> Unit,
    content: @Composable (CanvasNode) -> Unit,
) {
    Layout(
        modifier = Modifier.fillMaxSize(),
        content = {
            nodes.forEach { item ->
                key(item.id) {
                    NodeFrame(node = item, state = state, style = style, onNodeMove = onNodeMove) { content(item) }
                }
            }
        },
    ) { measurables, constraints ->
        val placeables = measurables.map { measurable -> measurable.measure(Constraints()) }
        layout(width = constraints.maxWidth, height = constraints.maxHeight) {
            placeables.forEachIndexed { index, placeable ->
                val world = positions.getValue(nodes[index].id)
                val screen = state.toScreen(world)
                placeable.placeWithLayer(x = screen.x.roundToInt(), y = screen.y.roundToInt()) {
                    transformOrigin = TransformOrigin(pivotFractionX = 0f, pivotFractionY = 0f)
                    scaleX = state.zoom
                    scaleY = state.zoom
                }
            }
        }
    }
}

@Composable
private fun NodeFrame(
    node: CanvasNode,
    state: NodeCanvasState,
    style: CanvasStyle,
    onNodeMove: (id: String, position: DpOffset) -> Unit,
    content: @Composable () -> Unit,
) {
    val density = LocalDensity.current
    val source = remember { MutableInteractionSource() }
    val focus = remember { FocusRequester() }
    val position by rememberUpdatedState(node.position)
    val move by rememberUpdatedState(onNodeMove)
    val step = with(density) { style.moveStep.toPx() }
    DisposableEffect(state, node.id) { onDispose { state.forget(id = node.id, owner = source) } }
    val handles = Modifier.drawWithContent {
        drawContent()
        drawHandles(style = style)
    }
    val face = Modifier
        .focusOutline(source = source, shape = style.nodeShape)
        .surface(shape = style.nodeShape, color = style.nodeContainer, border = style.nodeBorder)
    val keys = Modifier.onOwnKeyEvent { event ->
        val direction = directionOf(event)
        if (direction != null) move(node.id, shifted(position, direction * step, density))
        direction != null || isViewKey(event = event, state = state, step = step)
    }
    val drag = Modifier.pointerInput(node.id) {
        dragNode(focus = focus, position = { position }, density = density) { moved -> move(node.id, moved) }
    }
    val named = Modifier.semantics(mergeDescendants = true) { contentDescription = node.label }
    val measured = Modifier.onSizeChanged { size -> state.measure(id = node.id, owner = source, size = size) }
    val frame = measured.then(handles).then(face)
    val input = Modifier.focusRequester(focus).then(keys).focusable(interactionSource = source)
    val reach = named.then(drag).padding(style.nodePadding)
    Box(modifier = frame.then(input).then(reach)) {
        CompositionLocalProvider(
            LocalTextStyle provides style.nodeTextStyle,
            LocalContentColor provides style.nodeTextColor,
            content = content,
        )
    }
}

private suspend fun PointerInputScope.dragNode(
    focus: FocusRequester,
    position: () -> DpOffset,
    density: Density,
    onMove: (DpOffset) -> Unit,
) {
    var start = DpOffset.Zero
    var total = Offset.Zero
    detectDragGestures(
        onDragStart = {
            focus.requestFocus()
            start = position()
            total = Offset.Zero
        },
    ) { change, drag ->
        change.consume()
        total += drag
        onMove(shifted(start, total, density))
    }
}

private fun shifted(position: DpOffset, delta: Offset, density: Density): DpOffset = with(density) {
    DpOffset(x = position.x + delta.x.toDp(), y = position.y + delta.y.toDp())
}

private fun worldOf(position: DpOffset, density: Density): Offset = with(density) {
    Offset(x = position.x.toPx(), y = position.y.toPx())
}

private fun isPlace(position: Offset): Boolean = position.x.isFinite() && position.y.isFinite()

private fun isPlainPress(event: KeyEvent): Boolean = event.type == KeyEventType.KeyDown && !event.isChord

private fun directionOf(event: KeyEvent): Offset? = directions[event.key].takeIf { isPlainPress(event) }

private fun isViewKey(event: KeyEvent, state: NodeCanvasState, step: Float): Boolean {
    if (!isPlainPress(event)) return false
    val direction = directions[event.key]
    if (direction != null) state.panBy(direction * -step)
    if (event.key in zoomInKeys) state.zoomIn()
    if (event.key in zoomOutKeys) state.zoomOut()
    if (event.key in resetKeys) state.reset()
    return direction != null || event.key in zoomInKeys || event.key in zoomOutKeys || event.key in resetKeys
}

private fun wheelZoom(state: NodeCanvasState): Modifier = Modifier.pointerInput(state) {
    awaitPointerEventScope {
        while (true) {
            val event = awaitPointerEvent()
            val change = event.changes.firstOrNull()
            if (event.type == PointerEventType.Scroll && change?.isConsumed == false) {
                state.zoomBy(factor = state.zoomStep.pow(-change.scrollDelta.y), focus = change.position)
                change.consume()
            }
        }
    }
}

private fun DrawScope.drawGrid(state: NodeCanvasState, style: CanvasStyle) {
    val spacing = style.gridSpacing.toPx() * state.zoom
    val radius = style.gridDotSize.toPx() / 2f
    if (spacing < radius * SPARSE * 2f) return
    val pan = state.pan
    var x = pan.x.mod(spacing)
    while (x < size.width) {
        var y = pan.y.mod(spacing)
        while (y < size.height) {
            drawCircle(color = style.gridColor, radius = radius, center = Offset(x = x, y = y))
            y += spacing
        }
        x += spacing
    }
}

private fun DrawScope.drawHandles(style: CanvasStyle) {
    val radius = style.handleSize.toPx() / 2f
    val border = style.handleBorder.width.toPx()
    listOf(Offset(x = 0f, y = size.height / 2f), Offset(x = size.width, y = size.height / 2f)).forEach { spot ->
        drawCircle(color = style.handleColor, radius = radius, center = spot)
        drawCircle(
            color = style.handleBorder.color,
            radius = radius - border / 2f,
            center = spot,
            style = Stroke(width = border),
        )
    }
}

private fun DrawScope.drawEdges(
    edges: List<CanvasEdge>,
    positions: Map<String, Offset>,
    state: NodeCanvasState,
    style: CanvasStyle,
    time: State<Float>,
    path: Path,
) {
    val zoom = state.zoom
    val width = style.edgeWidth.toPx() * zoom
    val dashes = PathEffect.dashPathEffect(floatArrayOf(style.dashLength.toPx() * zoom, style.dashGap.toPx() * zoom))
    val period = style.flowPeriod.toDouble(DurationUnit.SECONDS).toFloat()
    val phase = (time.value / period).mod(1f).takeIf { style.isAnimated } ?: MIDDLE
    edges.forEach { edge ->
        val curve = curveOf(edge = edge, positions = positions, state = state, curve = style.curve.toPx() * zoom)
        if (curve != null) {
            curve.pathInto(path)
            val isTemporary = edge.kind == CanvasEdgeKind.Temporary
            val color = style.temporaryColor.takeIf { isTemporary } ?: style.edgeColor
            val effect = dashes.takeIf { isTemporary }
            drawPath(path = path, color = color, style = Stroke(width = width, pathEffect = effect))
            if (edge.kind == CanvasEdgeKind.Animated) {
                val flow = style.flowSize.toPx() * zoom / 2f
                drawCircle(color = style.flowColor, radius = flow, center = curve.pointAt(phase))
            }
        }
    }
}

private fun curveOf(
    edge: CanvasEdge,
    positions: Map<String, Offset>,
    state: NodeCanvasState,
    curve: Float,
): EdgeCurve? {
    val start = sideOf(position = positions[edge.from], size = state.sizeOf(edge.from), isRight = true)
    val end = sideOf(position = positions[edge.to], size = state.sizeOf(edge.to), isRight = false)
    if (start == null || end == null) return null
    return EdgeCurve(start = state.toScreen(start), end = state.toScreen(end), curve = curve)
}

private fun sideOf(position: Offset?, size: IntSize?, isRight: Boolean): Offset? {
    if (position == null || size == null) return null
    val shift = size.width.toFloat().takeIf { isRight } ?: 0f
    return Offset(x = position.x + shift, y = position.y + size.height / 2f)
}

internal fun defaultCanvasStyle(theme: Theme): CanvasStyle {
    val colors = theme.colors
    return CanvasStyle(
        background = colors.surface.sunken,
        gridColor = colors.stroke.default,
        gridSpacing = theme.spacing(steps = 5f),
        gridDotSize = theme.spacing(steps = 0.5f),
        nodeContainer = colors.surface.raised,
        nodeBorder = Border(width = theme.borders.thin, color = colors.stroke.default),
        nodeShape = theme.radii.shape(theme.radii.md),
        nodePadding = theme.sizes.md.padding,
        nodeTextStyle = theme.textStyleOf(size = theme.typography.scale.sm, weight = FontWeight.Medium),
        nodeTextColor = colors.content.strong,
        handleSize = theme.spacing(steps = 2.5f),
        handleColor = colors.surface.raised,
        handleBorder = Border(width = theme.borders.thick, color = colors.stroke.strong),
        edgeColor = colors.stroke.strong,
        edgeWidth = theme.borders.thick,
        temporaryColor = colors.content.subtle,
        dashLength = theme.spacing(steps = 1.5f),
        dashGap = theme.spacing(steps = 1f),
        curve = theme.spacing(steps = 10f),
        flowColor = colors.accent.solid,
        flowSize = theme.spacing(steps = 2f),
        flowPeriod = theme.motion.durations.long * FLOWS,
        isAnimated = !theme.motion.isReduced,
        panStep = theme.spacing(steps = 10f),
        moveStep = theme.spacing(steps = 2f),
        fitPadding = theme.spacing(steps = 8f),
        panel = panelOf(theme),
        controlGap = theme.spacing(steps = 0.5f),
        control = ButtonStyles.Default.resolve(theme = theme, variant = ButtonVariant.Ghost, size = ButtonSize.IconSm),
        zoomInIcon = Lucide.ZoomIn,
        zoomOutIcon = Lucide.ZoomOut,
        fitIcon = Lucide.Scan,
        resetIcon = Lucide.LocateFixed,
        label = AiTexts.canvas.label.text(theme.formats),
        zoomInLabel = AiTexts.canvas.zoomIn.text(theme.formats),
        zoomOutLabel = AiTexts.canvas.zoomOut.text(theme.formats),
        fitLabel = AiTexts.canvas.fit.text(theme.formats),
        resetLabel = AiTexts.canvas.reset.text(theme.formats),
    )
}

private fun panelOf(theme: Theme): PanelStyle {
    val hover = HoverCardStyles.Default.resolve(theme)
    return hover.panel.copy(padding = theme.spacing(steps = 1f))
}
