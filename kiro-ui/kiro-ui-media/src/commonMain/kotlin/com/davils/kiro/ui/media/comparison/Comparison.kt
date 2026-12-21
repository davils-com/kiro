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

package com.davils.kiro.ui.media.comparison

import androidx.compose.foundation.focusable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.isShiftPressed
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.PointerIcon
import androidx.compose.ui.input.pointer.PointerInputScope
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.setProgress
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.LayoutDirection
import com.davils.kiro.ui.components.primitive.interaction.focusOutline
import com.davils.kiro.ui.components.primitive.surface.surface
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.focus.collectIsFocusVisibleAsState
import com.davils.kiro.ui.core.focus.focusAnchor
import com.davils.kiro.ui.core.style.Border
import com.davils.kiro.ui.icons.lucide.ChevronsLeftRight
import com.davils.kiro.ui.icons.lucide.Lucide
import com.davils.kiro.ui.media.motionOf
import com.davils.kiro.ui.media.texts.MediaTexts
import kotlin.math.roundToInt

private const val PERCENT: Float = 100f
private const val STEP: Float = 0.01f
private const val LARGE_STEP: Float = 0.1f

/**
 * Shows two contents on top of each other, such as a picture before and after an edit, with a line between them that
 * reveals more of the one or the other.
 *
 * The first content shows from the start edge up to the line, the second one from the line to the end edge; both take
 * the size of the second one. The line follows a press and a drag, in [ComparisonMode.Hover] also the hovering
 * pointer. It is a slider to the keyboard and to a screen reader: the arrow keys move it by the step of the style,
 * with shift or the page keys by the large step, home and end move it to the edges.
 *
 * @param value the position of the line, as the fraction of the width that shows the first content.
 * @param onValueChange called with the position the line is asked to move to.
 * @param before the first content, at the start edge.
 * @param after the second content, at the end edge, which gives the comparison its size.
 * @param modifier the modifier of the comparison.
 * @param mode how the pointer moves the line.
 * @param style the look and the texts of the comparison.
 * @param handle the handle on the line, a [ComparisonHandle] by default; it gets whether the comparison is hovered,
 * dragged or focused.
 * @since 1.0.0
 */
@Composable
public fun Comparison(
    value: Float,
    onValueChange: (Float) -> Unit,
    before: @Composable BoxScope.() -> Unit,
    after: @Composable BoxScope.() -> Unit,
    modifier: Modifier = Modifier,
    mode: ComparisonMode = ComparisonMode.Drag,
    style: ComparisonStyle = comparisonStyle(),
    handle: @Composable (isActive: Boolean) -> Unit = { isActive -> ComparisonHandle(isActive, style = style) },
) {
    val latest by rememberUpdatedState(onValueChange)
    val position = value.coerceIn(minimumValue = 0f, maximumValue = 1f)
    val isRtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    val source = remember { MutableInteractionSource() }
    val isHovered by source.collectIsHoveredAsState()
    val isFocusVisible by source.collectIsFocusVisibleAsState()
    var isDragging by remember { mutableStateOf(false) }
    val steps = remember(key1 = style.step, key2 = style.largeStep) {
        DividerSteps(step = style.step, largeStep = style.largeStep)
    }
    val keys = Modifier.onKeyEvent { event ->
        val target = steps.next(value = position, key = event.key, isShifted = event.isShiftPressed, isRtl = isRtl)
        val isTaken = target != null && event.type == KeyEventType.KeyDown
        if (isTaken) latest(target)
        target != null
    }
    val described = Modifier.semantics {
        contentDescription = style.label
        stateDescription = style.valueText((position * PERCENT).roundToInt())
        progressBarRangeInfo = ProgressBarRangeInfo(current = position, range = 0f..1f)
        setProgress { target ->
            latest(target.coerceIn(minimumValue = 0f, maximumValue = 1f))
            true
        }
    }
    val pointing = pointingOf(mode = mode, isRtl = isRtl, onDragging = { isDragging = it }) { moved -> latest(moved) }
    val root = Modifier
        .clip(style.shape)
        .hoverable(interactionSource = source)
        .pointerHoverIcon(PointerIcon.Hand)
        .then(pointing)
        .then(keys)
        .focusAnchor()
        .focusable(interactionSource = source)
        .then(described)
    Box(modifier = modifier.then(root)) {
        Box(content = after)
        Box(modifier = Modifier.matchParentSize().then(clippedTo(position = position, isRtl = isRtl)), content = before)
        Box(modifier = Modifier.matchParentSize().then(dividerOf(position = position, isRtl = isRtl, style = style)))
        val edge = Modifier
            .matchParentSize()
            .surface(shape = style.shape, color = Color.Transparent, border = style.border)
            .focusOutline(
                source = source,
                shape = style.shape,
                color = style.focusRing.color,
                width = style.focusRing.width,
            )
        Box(modifier = edge)
        Box(modifier = Modifier.matchParentSize().then(centeredOn(position = position))) {
            handle(isHovered || isDragging || isFocusVisible)
        }
    }
}

private fun pointingOf(
    mode: ComparisonMode,
    isRtl: Boolean,
    onDragging: (Boolean) -> Unit,
    onMove: (Float) -> Unit,
): Modifier {
    fun PointerInputScope.moveTo(x: Float) = onMove(fractionOf(x = x, width = size.width.toFloat(), isRtl = isRtl))
    val pressing = Modifier.pointerInput(isRtl) { detectTapGestures(onPress = { offset -> moveTo(offset.x) }) }
    val dragging = Modifier.pointerInput(isRtl) {
        detectHorizontalDragGestures(
            onDragStart = { onDragging(true) },
            onDragEnd = { onDragging(false) },
            onDragCancel = { onDragging(false) },
        ) { change, _ ->
            change.consume()
            moveTo(change.position.x)
        }
    }
    val hovering = Modifier.pointerInput(isRtl) {
        awaitPointerEventScope {
            while (true) {
                val event = awaitPointerEvent()
                val change = event.changes.firstOrNull()?.takeIf { event.type == PointerEventType.Move }
                change?.let { moved -> moveTo(moved.position.x) }
            }
        }
    }
    val hover = hovering.takeIf { mode == ComparisonMode.Hover } ?: Modifier
    return pressing.then(dragging).then(hover)
}

private fun startOf(position: Float, width: Float, isRtl: Boolean): Float =
    width * ((1f - position).takeIf { isRtl } ?: position)

private fun clippedTo(position: Float, isRtl: Boolean): Modifier = Modifier.drawWithContent {
    val line = startOf(position = position, width = size.width, isRtl = isRtl)
    val left = line.takeIf { isRtl } ?: 0f
    val right = size.width.takeIf { isRtl } ?: line
    clipRect(left = left, top = 0f, right = right, bottom = size.height) { this@drawWithContent.drawContent() }
}

private fun dividerOf(position: Float, isRtl: Boolean, style: ComparisonStyle): Modifier = Modifier.drawBehind {
    val width = style.dividerWidth.toPx()
    val line = startOf(position = position, width = size.width, isRtl = isRtl)
    drawRect(
        color = style.dividerColor,
        topLeft = Offset(x = line - width / 2f, y = 0f),
        size = Size(width = width, height = size.height),
    )
}

private fun centeredOn(position: Float): Modifier = Modifier.layout { measurable, constraints ->
    val placeable = measurable.measure(constraints.copy(minWidth = 0, minHeight = 0))
    layout(width = constraints.maxWidth, height = constraints.maxHeight) {
        val x = (constraints.maxWidth * position - placeable.width / 2f).roundToInt()
        placeable.placeRelative(x = x, y = (constraints.maxHeight - placeable.height) / 2)
    }
}

internal fun defaultComparisonStyle(theme: Theme): ComparisonStyle {
    val colors = theme.colors
    val control = theme.sizes.sm
    val motion = theme.motion
    return ComparisonStyle(
        shape = theme.radii.shape(theme.radii.lg),
        border = Border(width = theme.borders.thin, color = colors.stroke.default),
        dividerWidth = theme.borders.thick,
        dividerColor = colors.knob,
        handleSize = control.height,
        handleShape = CircleShape,
        handleContainer = colors.knob,
        handleActiveContainer = colors.accent.solid,
        handleContent = colors.content.default,
        handleActiveContent = colors.accent.onSolid,
        handleBorder = Border(width = theme.borders.thin, color = colors.stroke.strong),
        handleIcon = Lucide.ChevronsLeftRight,
        iconSize = control.icon,
        focusRing = Border(width = theme.borders.thick, color = colors.stroke.focus),
        colorAnimation = motionOf(
            duration = motion.durations.short,
            easing = motion.easings.standard,
            isAnimated = !motion.isReduced,
        ),
        step = STEP,
        largeStep = LARGE_STEP,
        label = MediaTexts.comparison.label.text(theme.formats),
        valueText = { percent -> MediaTexts.comparison.value(percent = percent.toLong()).text(theme.formats) },
    )
}
