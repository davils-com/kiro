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
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.width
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
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.plus

private const val MIRRORED: Float = -1f
private const val GRIP: Float = 0.4f
private const val BACK: Int = -1

@Composable
internal fun GanttBar(bar: GanttBarState, chart: GanttChart, focus: GanttFocus) {
    val feature = bar.feature
    val style = chart.style
    val timeline = chart.timeline
    val source = remember { MutableInteractionSource() }
    var draft by remember(feature) { mutableStateOf<GanttFeature?>(null) }
    val shown = draft ?: feature
    val colors = style.barColors.animate(state = source.collectInteractionState(), animation = style.colorAnimation)
    val start = timeline.xOf(shown.start)
    val length = timeline.xOf(shown.end.plus(1, DateTimeUnit.DAY)) - start
    val width = maxOf(a = length.dp, b = style.barHeight)
    val dates = style.datesText(shown.start, shown.end)
    val onChange by rememberUpdatedState(bar.onChange)
    val dragging = Modifier.pointerInput(feature, timeline, chart.isRtl) {
        var handle = GanttHandle.Body
        var amount = 0f
        detectDragGestures(
            onDragStart = { offset ->
                val grip = style.handleWidth.toPx()
                handle = handleAt(x = offset.x, width = size.width.toFloat(), grip = grip, chart = chart)
                amount = 0f
            },
            onDragEnd = {
                draft?.takeIf { changed -> changed != feature }?.let(onChange)
                draft = null
            },
            onDragCancel = { draft = null },
            onDrag = { change, delta ->
                change.consume()
                amount += delta.x / density * (MIRRORED.takeIf { chart.isRtl } ?: 1f)
                draft = GanttEdit.dragged(feature = feature, timeline = timeline, handle = handle, amount = amount)
            },
        )
    }
    val described = Modifier.semantics {
        contentDescription = feature.name
        stateDescription = dates
        customActions = actionsOf(bar = bar, style = style, focus = focus)
    }
    Box(
        modifier = Modifier
            .offset(x = start.dp)
            .width(width)
            .height(style.barHeight)
            .background(color = colors.container, shape = style.barShape)
            .then(gripsOf(style = style, color = colors.content))
            .focusOutline(source = source, shape = style.barShape)
            .pressableCursor()
            .onFocusChanged { state -> if (state.isFocused) focus.focused = feature.id }
            .focusRequester(focus.requester(feature.id))
            .focusProperties { canFocus = focus.canFocus(id = feature.id, stop = bar.stop) }
            .onPreviewKeyEvent { event -> keyOf(event = event, bar = bar, chart = chart, focus = focus) }
            .then(described)
            .hoverable(interactionSource = source)
            .focusable(interactionSource = source)
            .then(dragging),
    )
}

private fun gripsOf(style: GanttStyle, color: Color): Modifier = Modifier.drawBehind {
    val grip = style.handleWidth.toPx() / 2
    grip(color = color, x = grip)
    grip(color = color, x = size.width - grip)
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
