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

package com.davils.kiro.ui.components.resizable

import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.animate
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import com.davils.kiro.ui.components.Orientation
import com.davils.kiro.ui.components.primitive.item.itemKeysOf
import com.davils.kiro.ui.components.primitive.motion.spatialSpring
import com.davils.kiro.ui.components.resizable.junction.HandleActions
import com.davils.kiro.ui.components.resizable.junction.JunctionGrips
import com.davils.kiro.ui.components.resizable.junction.LocalResizableCoordinator
import com.davils.kiro.ui.components.resizable.junction.ResizableCoordinator
import com.davils.kiro.ui.components.theme

private const val TOTAL: Float = 100f

/**
 * Lays out panels in a row or a column, separated by handles that the user drags to share the space between them.
 *
 * The sizes of the panels come from [state], in percent of the space that the handles leave. A handle can also be
 * focused and moved with the arrow keys. Changes of the sizes animate, except while a handle is dragged.
 *
 * Where the handles of nested groups meet, a junction moves both at once. A junction that is released or clicked within
 * [ResizableStyle.snapDistance] of another one on the same handle snaps to it, and both become one junction that moves
 * all three handles. Dragging one of the two opposite handles beside the junction or a double click on it takes them
 * apart, and they stay apart until one of the junctions is released or clicked near the other again. The Enter key and
 * the space bar join and part the focused junction.
 *
 * @param state the sizes of the panels, one for each panel that [content] declares.
 * @param modifier the modifier of the group.
 * @param orientation whether the panels are laid out in a row or in a column.
 * @param isGripShown whether the handles and the junctions show a grip.
 * @param style the look of the handles.
 * @param content declares the panels of the group with [ResizableScope.panel].
 * @throws IllegalArgumentException if [content] declares a different number of panels than [state] has sizes.
 * @since 1.0.0
 */
@Composable
public fun ResizablePanelGroup(
    state: ResizableState,
    modifier: Modifier = Modifier,
    orientation: Orientation = Orientation.Horizontal,
    isGripShown: Boolean = false,
    style: ResizableStyle = resizableStyle(),
    content: ResizableScope.() -> Unit,
) {
    ResizablePanels(
        state = state,
        panels = ResizableScopeImpl().apply(content).panels,
        modifier = modifier,
        orientation = orientation,
        isGripShown = isGripShown,
        style = style,
    )
}

@Composable
internal fun ResizablePanels(
    state: ResizableState,
    panels: List<ResizablePanel>,
    modifier: Modifier = Modifier,
    orientation: Orientation = Orientation.Horizontal,
    isGripShown: Boolean = false,
    style: ResizableStyle = resizableStyle(),
) {
    require(panels.size == state.sizes.size) { "The group has ${panels.size} panels but ${state.sizes.size} sizes." }
    SideEffect { state.panels = panels }
    val places = itemKeysOf(panels.map { panel -> panel.key })
    val parent = LocalResizableCoordinator.current
    val coordinator = parent ?: remember { ResizableCoordinator() }
    val isHorizontal = orientation == Orientation.Horizontal
    val sign = signOf(isReversed = isHorizontal && LocalLayoutDirection.current == LayoutDirection.Rtl)
    val handles = with(LocalDensity.current) { style.thickness.toPx() } * (panels.size - 1)
    val length = remember { mutableFloatStateOf(0f) }
    val conversion = rememberUpdatedState(
        Conversion(sign = sign, available = maxOf(a = length.floatValue - handles, b = 1f), step = style.keyboardStep),
    )
    val shown = animatedSizes(target = state.sizes, isInstant = state.isDragging, spec = theme.spatialSpring())
    val actions = rememberActions(state = state, count = panels.size - 1, conversion = conversion, shown = shown)
    DisposableEffect(coordinator, actions) { onDispose { actions.forEach(coordinator::remove) } }
    val root = Modifier.onGloballyPositioned(coordinator::anchor).takeIf { parent == null } ?: Modifier
    CompositionLocalProvider(LocalResizableCoordinator provides coordinator) {
        Box(modifier = modifier.then(root)) {
            Layout(
                content = {
                    panels.forEachIndexed { index, panel ->
                        key(places[index]) {
                            val slid = Modifier.slidingPanel(isFirst = index == 0).takeIf { panel.reveal != null }
                            val place = Modifier.clipToBounds().then(slid ?: Modifier)
                            Box(modifier = place.fillMaxSize()) { panel.content() }
                        }
                        actions.getOrNull(index)?.let { handle ->
                            ResizableHandle(
                                orientation = orientation,
                                isGripShown = isGripShown,
                                moves = coordinator.loosening(handle).moves,
                                style = style,
                                onPlaced = { layout ->
                                    coordinator.place(
                                        isVerticalLine = isHorizontal,
                                        coordinates = layout,
                                        actions = handle,
                                    )
                                },
                            )
                        }
                    }
                },
                modifier = Modifier.fillMaxSize().onSizeChanged { measured ->
                    length.floatValue = (measured.width.takeIf { isHorizontal } ?: measured.height).toFloat()
                },
                measurePolicy = ResizableMeasurePolicy(
                    sizes = shown,
                    orientation = orientation,
                    thickness = style.thickness,
                    reveals = panels.map { panel -> panel.reveal },
                    kept = keptOf(panels = panels, state = state, style = style),
                ),
            )
            if (parent == null) JunctionGrips(coordinator = coordinator, isGripShown = isGripShown, style = style)
        }
    }
}

private fun keptOf(panels: List<ResizablePanel>, state: ResizableState, style: ResizableStyle): KeptContent =
    KeptContent(
        panels = panels.map { panel -> panel.isContentKept },
        margin = style.contentMargin,
        onMeasure = { contents -> state.contentSizes = contents },
    )

@Composable
private fun rememberActions(
    state: ResizableState,
    count: Int,
    conversion: State<Conversion>,
    shown: State<List<Float>>,
): List<HandleActions> = remember(state, count) {
    List(count) { index -> actionsOf(state = state, index = index, conversion = conversion, shown = shown) }
}

private fun actionsOf(
    state: ResizableState,
    index: Int,
    conversion: State<Conversion>,
    shown: State<List<Float>>,
): HandleActions = HandleActions(
    begin = state::begin,
    dragTo = { pixels -> state.dragTo(handle = index, delta = conversion.value.percentOf(pixels)) },
    end = state::end,
    nudge = { direction ->
        val current = conversion.value
        state.resize(handle = index, delta = current.sign * direction * current.step)
    },
    moveBy = { pixels -> state.resize(handle = index, delta = conversion.value.percentOf(pixels)) },
    reachOf = { pixels ->
        val current = conversion.value
        current.pixelsOf(state.reachOf(handle = index, delta = current.percentOf(pixels)))
    },
    step = { conversion.value.available * conversion.value.step / TOTAL },
    isResting = { !state.isDragging && shown.value == state.sizes },
)

@Composable
private fun animatedSizes(
    target: List<Float>,
    isInstant: Boolean,
    spec: FiniteAnimationSpec<Float>,
): State<List<Float>> {
    val shown = remember(target.size) { mutableStateOf(target) }
    LaunchedEffect(shown, target) {
        transition(from = shown.value, to = target, isInstant = isInstant, spec = spec) { frame -> shown.value = frame }
    }
    return shown
}

private suspend fun transition(
    from: List<Float>,
    to: List<Float>,
    isInstant: Boolean,
    spec: FiniteAnimationSpec<Float>,
    onFrame: (List<Float>) -> Unit,
) {
    if (isInstant || from == to) {
        onFrame(to)
        return
    }
    animate(initialValue = 0f, targetValue = 1f, animationSpec = spec) { progress, _ ->
        onFrame(from.zip(to) { start, end -> start + (end - start) * progress })
    }
    onFrame(to)
}

private fun signOf(isReversed: Boolean): Float {
    if (isReversed) return -1f
    return 1f
}
