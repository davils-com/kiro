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

package com.davils.kiro.ui.components.toast

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.animate
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupProperties
import com.davils.kiro.ui.components.primitive.motion.animatedHeight
import com.davils.kiro.ui.components.primitive.motion.spatialSpring
import com.davils.kiro.ui.components.primitive.overlay.hoverTracking
import com.davils.kiro.ui.components.primitive.overlay.spreadFade
import com.davils.kiro.ui.components.theme
import com.davils.kiro.ui.core.accessibility.scaledWithText
import com.davils.kiro.ui.core.focus.FocusScopeState
import com.davils.kiro.ui.core.focus.LocalInputModality
import com.davils.kiro.ui.core.focus.focusRegion
import com.davils.kiro.ui.core.focus.layerInput
import com.davils.kiro.ui.core.motion.tweenOf
import kotlin.math.abs

private const val EXIT_SHIFT: Float = 0.5f

/**
 * Shows the toasts of a [ToasterState] in a stack at a corner or an edge of the window, in a popup that does not take
 * the focus on its own. The stack is one of the [com.davils.kiro.ui.core.focus.FocusRegions] of the window, so that the
 * keyboard reaches the buttons of a toast; Escape gives the focus back.
 *
 * The newest toast is in front and the older ones peek out behind it, smaller with each step. The stack holds as many
 * toasts as the style shows; while the pointer is over it or the focus is in it, it expands to show each of them in
 * full and the timers of all toasts pause. A dismissible toast can be swiped away horizontally.
 *
 * A toast that newer ones push out of the stack comes back when there is room again, without being announced a second
 * time. Its time runs on meanwhile, so that a toast with a duration does not come back after its time is over.
 *
 * @param toaster the state that holds the toasts.
 * @param modifier the modifier of the stack.
 * @param position the corner or the edge of the window where the toasts are stacked.
 * @param isRich whether the toasts take the status colors of their type.
 * @param isCloseButtonShown whether dismissible toasts always show their close button, not only while hovered or
 * focused.
 * @param isTimerShown whether toasts with a duration show a bar of their remaining time.
 * @param style the style of the toasts.
 * @since 1.0.0
 */
@Composable
public fun Toaster(
    toaster: ToasterState,
    modifier: Modifier = Modifier,
    position: ToastPosition = ToastPosition.BottomEnd,
    isRich: Boolean = false,
    isCloseButtonShown: Boolean = false,
    isTimerShown: Boolean = false,
    style: ToastStyle = toastStyle(),
) {
    val shown = toaster.toasts.takeLast(style.visibleCount)
    if (shown.isEmpty()) return
    val density = LocalDensity.current
    var isHovered by remember { mutableStateOf(false) }
    val scope = remember { FocusScopeState() }
    val isKeyDriven = scope.hasFocus && LocalInputModality.current?.isKeyboard != false
    val isExpanded = isHovered || isKeyDriven
    val heights = remember { mutableStateMapOf<ToastId, Int>() }
    val isTopEdge = isTop(position)
    val newestFirst = shown.reversed()
    val layout = stackOf(
        toasts = newestFirst,
        heights = heights,
        isExpanded = isExpanded,
        style = style,
        density = density,
    )
    ToastTimers(toaster = toaster, shown = shown, isPaused = isExpanded, tick = style.tick)
    val height = animateDpAsState(
        targetValue = with(density) { layout.height.toDp() },
        animationSpec = theme.spatialSpring(),
    )
    val options = ToastOptions(
        isRich = isRich,
        isCloseButtonShown = isCloseButtonShown,
        isTimerShown = isTimerShown,
        swipe = swipeOf(position),
    )
    val offset = with(density) { style.edgeOffset.roundToPx() }
    ToastPopup(position = position, offset = offset, scope = scope, isFocusable = isKeyDriven) {
        Box(
            modifier = modifier.width(style.width.scaledWithText()).then(
                Modifier
                    .animatedHeight(height)
                    .hoverTracking(onHover = { hovered -> isHovered = hovered })
                    .focusRegion(scope),
            ),
            contentAlignment = Alignment.TopCenter.takeIf { isTopEdge } ?: Alignment.BottomCenter,
        ) {
            shown.forEach { toast ->
                key(toast.id) {
                    StackedToast(
                        toast = toast,
                        placement = StackPlacement(
                            offset = layout.offsets.getValue(toast.id).toFloat(),
                            scale = scaleOf(depth = newestFirst.indexOf(toast), isExpanded = isExpanded, style = style),
                            isTopEdge = isTopEdge,
                        ),
                        heights = heights,
                        toaster = toaster,
                        options = options,
                        style = style,
                    )
                }
            }
        }
    }
}

@Composable
private fun ToastPopup(
    position: ToastPosition,
    offset: Int,
    scope: FocusScopeState,
    isFocusable: Boolean,
    content: @Composable () -> Unit,
) {
    val provider = remember(position, offset) { CornerPositionProvider(position = position, offset = offset) }
    Popup(
        popupPositionProvider = provider,
        onDismissRequest = scope::release,
        properties = PopupProperties(focusable = isFocusable),
    ) {
        val escape = Modifier.onKeyEvent { event ->
            val isEscape = event.type == KeyEventType.KeyDown && event.key == Key.Escape
            if (isEscape) scope.release()
            isEscape
        }
        Box(modifier = Modifier.layerInput().then(escape)) { content() }
    }
}

@Composable
private fun StackedToast(
    toast: Toast,
    placement: StackPlacement,
    heights: MutableMap<ToastId, Int>,
    toaster: ToasterState,
    options: ToastOptions,
    style: ToastStyle,
) {
    val offset = animateFloatAsState(placement.offset, theme.spatialSpring())
    val scale = animateFloatAsState(placement.scale, theme.spatialSpring())
    val entrance = rememberEntrance(spec = theme.tweenOf(theme.motion.durations.long, theme.motion.easings.emphasized))
    val exit = remember { Animatable(0f) }
    val swiped = remember { mutableFloatStateOf(0f) }
    var isGone by remember { mutableStateOf(false) }
    val isLeaving = toaster.isLeaving(toast.id)
    val leave = theme.tweenOf<Float>(theme.motion.durations.medium, theme.motion.easings.exit)
    val settle = theme.spatialSpring<Float>()
    val density = LocalDensity.current
    val width = with(density) { style.width.toPx() }
    val fling = with(density) { style.flingVelocity.toPx() }
    ToastHeight(id = toast.id, heights = heights)
    LaunchedEffect(isLeaving) { leaveIf(isLeaving = isLeaving, exit = exit, spec = leave) { toaster.remove(toast.id) } }
    val drag = Modifier.draggable(
        state = rememberDraggableState { delta -> swiped.floatValue += delta },
        orientation = Orientation.Horizontal,
        enabled = toast.isDismissible && !isLeaving,
        onDragStopped = { velocity ->
            val shown = resisted(swiped = swiped.floatValue, swipe = options.swipe, resistance = style.swipeResistance)
            val outcome = SwipeRelease(
                swiped = swiped.floatValue,
                shown = shown,
                velocity = velocity,
                width = width,
                threshold = style.swipeThreshold,
                fling = fling,
            )
            isGone = outcome.isGone
            val spec = settle.takeUnless { outcome.isGone } ?: leave
            release(outcome = outcome, spec = spec) { value -> swiped.floatValue = value }
            if (outcome.isGone) toaster.remove(toast.id)
        },
    )
    ToastItem(
        toast = toast,
        life = toaster.lifeOf(toast.id),
        isLeaving = { isGone || toaster.isLeaving(toast.id) },
        options = options,
        onDismiss = { toaster.dismiss(toast.id) },
        style = style,
        modifier = stackedLayer(
            toast = toast,
            placement = placement,
            heights = heights,
            motion = StackMotion(
                offset = offset,
                scale = scale,
                entrance = entrance.asState(),
                exit = exit.asState(),
                swiped = swiped,
            ),
            options = options,
            width = width,
            resistance = style.swipeResistance,
            drag = drag,
        ),
    )
}

private fun stackedLayer(
    toast: Toast,
    placement: StackPlacement,
    heights: MutableMap<ToastId, Int>,
    motion: StackMotion,
    options: ToastOptions,
    width: Float,
    resistance: Float,
    drag: Modifier,
): Modifier {
    val direction = 1f.takeIf { placement.isTopEdge } ?: -1f
    val align = Alignment.Top.takeIf { placement.isTopEdge } ?: Alignment.Bottom
    val measured = Modifier
        .wrapContentHeight(align = align, unbounded = true)
        .onSizeChanged { size -> heights[toast.id] = size.height }
        .then(drag)
    val placed = measured.graphicsLayer {
        val height = heights[toast.id] ?: 0
        val entrance = motion.entrance.value
        val exit = motion.exit.value
        val shift = resisted(swiped = motion.swiped.value, swipe = options.swipe, resistance = resistance)
        val hidden = entrance + exit * EXIT_SHIFT
        translationX = shift
        translationY = direction * (motion.offset.value - hidden * height)
        scaleX = motion.scale.value
        scaleY = motion.scale.value
        val pivot = 0f.takeIf { placement.isTopEdge } ?: 1f
        transformOrigin = TransformOrigin(pivotFractionX = 0.5f, pivotFractionY = pivot)
    }
    return placed.spreadFade {
        val shift = resisted(swiped = motion.swiped.value, swipe = options.swipe, resistance = resistance)
        val kept = 1f - (abs(shift) / width).coerceAtMost(1f)
        (1f - motion.entrance.value) * (1f - motion.exit.value) * kept
    }
}

private suspend fun leaveIf(
    isLeaving: Boolean,
    exit: Animatable<Float, *>,
    spec: FiniteAnimationSpec<Float>,
    onLeft: () -> Unit,
) {
    if (!isLeaving) return
    exit.animateTo(1f, animationSpec = spec)
    onLeft()
}

private suspend fun release(outcome: SwipeRelease, spec: FiniteAnimationSpec<Float>, onFrame: (Float) -> Unit) {
    animate(
        initialValue = outcome.swiped,
        targetValue = outcome.target,
        animationSpec = spec,
    ) { value, _ -> onFrame(value) }
}

private fun resisted(swiped: Float, swipe: Float, resistance: Float): Float {
    val isAgainstEdge = swipe != 0f && swiped * swipe < 0f
    return (swiped * resistance).takeIf { isAgainstEdge } ?: swiped
}

private fun swipeOf(position: ToastPosition): Float = when (position) {
    ToastPosition.TopStart, ToastPosition.BottomStart -> -1f
    ToastPosition.TopCenter, ToastPosition.BottomCenter -> 0f
    ToastPosition.TopEnd, ToastPosition.BottomEnd -> 1f
}

private fun scaleOf(depth: Int, isExpanded: Boolean, style: ToastStyle): Float {
    if (isExpanded) return 1f
    return 1f - depth * style.scaleStep
}
