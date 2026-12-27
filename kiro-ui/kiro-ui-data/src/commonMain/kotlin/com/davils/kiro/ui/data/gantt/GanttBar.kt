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

package com.davils.kiro.ui.data.gantt

import androidx.compose.foundation.background
import androidx.compose.foundation.focusable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.input.key.KeyEvent
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.layoutId
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.components.primitive.interaction.animate
import com.davils.kiro.ui.components.primitive.interaction.collectInteractionState
import com.davils.kiro.ui.components.primitive.interaction.focusOutline
import com.davils.kiro.ui.core.state.pressableCursor

private const val MIRRORED: Float = -1f
private const val GRIP: Float = 0.4f
private const val BACK: Int = -1

@Composable
internal fun GanttBar(bar: GanttBarState, chart: GanttChart, focus: GanttFocus) {
    val feature = bar.feature
    val style = chart.style
    val source = remember { MutableInteractionSource() }
    var drag by remember { mutableStateOf<GanttDrag?>(null) }
    val shown = draggedOf(feature = feature, drag = drag, chart = chart)
    val colors = style.barColors.animate(state = source.collectInteractionState(), animation = style.colorAnimation)
    val dates = style.datesText(shown.start, shown.end)
    val dragging = draggingOf(bar = bar, chart = chart, drag = { drag }, onDrag = { next -> drag = next })
    val described = Modifier.semantics {
        contentDescription = feature.name
        stateDescription = dates
        customActions = actionsOf(bar = bar, style = style, focus = focus)
    }
    val span = GanttSpan.of(feature = shown, timeline = chart.timeline, least = style.barHeight.value)
    Box(
        modifier = Modifier
            .layoutId(GanttPlace(x = span.x))
            .background(color = colors.container, shape = style.barShape)
            .then(gripsOf(chart = chart, feature = shown, color = colors.content))
            .focusOutline(source = source, shape = style.barShape)
            .pressableCursor()
            .onFocusChanged { state -> if (state.isFocused) focus.focused = feature.id }
            .focusRequester(focus.requesters.requesterOf(feature.id))
            .focusProperties { canFocus = focus.canFocus(id = feature.id, stop = bar.stop) }
            .onPreviewKeyEvent { event -> keyOf(event = event, bar = bar, chart = chart, focus = focus) }
            .then(described)
            .hoverable(interactionSource = source)
            .focusable(interactionSource = source)
            .then(dragging)
            .sizedAs(width = span.width.dp, height = style.barHeight),
    )
}

@Composable
private fun draggingOf(
    bar: GanttBarState,
    chart: GanttChart,
    drag: () -> GanttDrag?,
    onDrag: (GanttDrag?) -> Unit,
): Modifier {
    val current by rememberUpdatedState(bar)
    val shown by rememberUpdatedState(chart)
    return Modifier.pointerInput(bar.feature.id) {
        try {
            detectDragGestures(
                onDragStart = { offset ->
                    val grip = shown.style.handleWidth.toPx()
                    val handle = handleAt(x = offset.x, width = size.width.toFloat(), grip = grip, chart = shown)
                    val isInside = isInside(handle = handle, feature = current.feature, timeline = shown.timeline)
                    onDrag(GanttDrag(handle = handle.takeIf { isInside } ?: GanttHandle.Body, amount = 0f))
                },
                onDragEnd = {
                    val feature = current.feature
                    val changed = draggedOf(feature = feature, drag = drag(), chart = shown)
                    onDrag(null)
                    if (changed != feature) current.onChange(changed)
                },
                onDragCancel = { onDrag(null) },
                onDrag = { change, delta ->
                    change.consume()
                    val amount = delta.x / density * (MIRRORED.takeIf { shown.isRtl } ?: 1f)
                    onDrag(drag()?.let { going -> going.copy(amount = going.amount + amount) })
                },
            )
        } finally {
            onDrag(null)
        }
    }
}

private fun draggedOf(feature: GanttFeature, drag: GanttDrag?, chart: GanttChart): GanttFeature {
    val going = drag ?: return feature
    return GanttEdit.dragged(
        feature = feature,
        timeline = chart.timeline,
        handle = going.handle,
        amount = going.amount,
    )
}

private fun isInside(handle: GanttHandle, feature: GanttFeature, timeline: GanttTimeline): Boolean = when (handle) {
    GanttHandle.Body -> true
    GanttHandle.Start -> feature.start in timeline
    GanttHandle.End -> feature.end in timeline
}

private fun gripsOf(chart: GanttChart, feature: GanttFeature, color: Color): Modifier = Modifier.drawBehind {
    val grip = chart.style.handleWidth.toPx() / 2
    val sides = listOf(feature.start, feature.end).map { date -> date in chart.timeline }
    val [isLeft, isRight] = sides.takeIf { !chart.isRtl } ?: sides.reversed()
    if (isLeft) grip(color = color, x = grip)
    if (isRight) grip(color = color, x = size.width - grip)
}

private fun DrawScope.grip(color: Color, x: Float) {
    drawLine(
        color = color,
        start = Offset(x = x, y = size.height * GRIP),
        end = Offset(x = x, y = size.height * (1 - GRIP)),
        strokeWidth = 1.dp.toPx(),
    )
}

private fun handleAt(x: Float, width: Float, grip: Float, chart: GanttChart): GanttHandle {
    val first = GanttHandle.End.takeIf { chart.isRtl } ?: GanttHandle.Start
    val last = GanttHandle.Start.takeIf { chart.isRtl } ?: GanttHandle.End
    val atFirst = first.takeIf { x < grip }
    val atLast = last.takeIf { x > width - grip }
    return atFirst ?: atLast ?: GanttHandle.Body
}

private fun keyOf(event: KeyEvent, bar: GanttBarState, chart: GanttChart, focus: GanttFocus): Boolean {
    val key = GanttKey.of(event = event, isRtl = chart.isRtl) ?: return false
    val features = bar.features
    val index = features.indexOf(bar.feature)
    when (key) {
        GanttKey.Previous, GanttKey.Next -> {
            val step = BACK.takeIf { key == GanttKey.Previous } ?: 1
            features.getOrNull(index + step)?.let { other -> focus.move(other.id) }
        }

        GanttKey.Earlier, GanttKey.Later, GanttKey.EndEarlier, GanttKey.EndLater -> {
            change(bar = bar, key = key, style = chart.style, focus = focus)
        }
    }
    return true
}

private fun change(bar: GanttBarState, key: GanttKey, style: GanttStyle, focus: GanttFocus): Boolean {
    val feature = bar.feature
    val edited = when (key) {
        GanttKey.Earlier -> GanttEdit.moved(feature = feature, days = -1)
        GanttKey.Later -> GanttEdit.moved(feature = feature, days = 1)
        GanttKey.EndEarlier -> GanttEdit.resized(feature = feature, days = -1)
        GanttKey.EndLater, GanttKey.Previous, GanttKey.Next -> GanttEdit.resized(feature = feature, days = 1)
    }
    val changed = edited.takeIf { result -> result != feature }
    changed?.let { result ->
        bar.onChange(result)
        focus.message = style.datesText(result.start, result.end)
    }
    return changed != null
}

private fun actionsOf(bar: GanttBarState, style: GanttStyle, focus: GanttFocus): List<CustomAccessibilityAction> {
    val feature = bar.feature
    val keys = listOf(
        style.earlierLabel to GanttKey.Earlier,
        style.laterLabel to GanttKey.Later,
        style.endEarlierLabel to GanttKey.EndEarlier,
        style.endLaterLabel to GanttKey.EndLater,
    )
    val possible = keys.filter { (_, key) -> key != GanttKey.EndEarlier || feature.end > feature.start }
    return possible.map { (label, key) ->
        CustomAccessibilityAction(label = label) { change(bar = bar, key = key, style = style, focus = focus) }
    }
}
