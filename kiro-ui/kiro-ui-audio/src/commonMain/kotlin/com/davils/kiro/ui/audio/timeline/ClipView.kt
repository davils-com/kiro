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

package com.davils.kiro.ui.audio.timeline

import androidx.compose.foundation.focusable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.PointerIcon
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.IntSize
import com.davils.kiro.ui.audio.beginningOf
import com.davils.kiro.ui.components.primitive.interaction.focusOutline
import com.davils.kiro.ui.core.accessibility.ZoomedWithText
import com.davils.kiro.ui.core.focus.focusAnchor
import com.davils.kiro.ui.core.focus.onOwnKeyEvent
import kotlin.time.Duration.Companion.seconds
import kotlin.time.DurationUnit

@Composable
internal fun ClipView(
    clip: Clip,
    zoom: Float,
    onAction: (TimelineAction) -> Unit,
    modifier: Modifier,
    isSelected: Boolean,
    style: AudioClipStyle,
    start: Density.() -> Float = { 0f },
    badges: @Composable RowScope.() -> Unit,
) {
    ZoomedWithText {
        val current by rememberUpdatedState(clip)
        val act by rememberUpdatedState(onAction)
        val marks = rememberClipMarks(isSelected)
        val window = remember { ClipWindow() }
        val measurer = rememberTextMeasurer()
        val source = remember { MutableInteractionSource() }
        val geometryOf = { size: IntSize, density: Density ->
            ClipGeometry(
                clip = current,
                height = size.height.toFloat(),
                perSecond = zoom * density.density,
                style = style,
                density = density,
            )
        }
        val pointer = ClipPointer(geometryOf = geometryOf, window = window, marks = marks) { action -> act(action) }
        val keys = ClipKeys(clip = clip, step = (style.keyStep.value / zoom).toDouble().seconds, gain = style.gainStep)
        val noticed = Modifier.onFocusChanged { focus ->
            val isAway = focus.isFocused && window.shown == 0
            if (isAway) act(TimelineAction.Scroll(clip.start))
        }
        val focus = Modifier
            .focusOutline(source = source, shape = RoundedCornerShape(style.radius))
            .then(noticed)
            .onOwnKeyEvent { event -> keys.actionOf(event)?.let(act) != null }
            .focusAnchor(clip.id.value)
            .focusable(interactionSource = source)
        val drawing = clipDrawing(
            clip = clip,
            zoom = zoom,
            marks = marks,
            window = window,
            measurer = measurer,
            style = style,
        )
        val width = clip.length.toDouble(DurationUnit.SECONDS) * zoom
        val placed = window.modifier(width = { (width * density).toFloat() }, start = start)
        val spoken = spokenOf(clip = clip, isSelected = isSelected, style = style) { action -> act(action) }
        Box(
            modifier = modifier.then(placed).then(
                Modifier
                    .fillMaxHeight()
                    .graphicsLayer { alpha = style.mutedAlpha.takeIf { clip.isMuted } ?: 1f }
                    .pointerHoverIcon(iconOf(zone = marks.hovered, isLocked = clip.isLocked))
                    .then(pointer.modifier(keys = listOf(clip.id, zoom, style)) { current.id })
                    .then(drawing)
                    .then(focus)
                    .then(spoken),
            ),
        ) {
            ClipHeader(name = clip.name, color = style.nameOf(clip), style = style, badges = badges)
        }
    }
}

@Composable
private fun rememberClipMarks(isSelected: Boolean): ClipMarks {
    val marks = remember { ClipMarks() }
    marks.isSelected = isSelected
    return marks
}

private fun spokenOf(clip: Clip, isSelected: Boolean, style: AudioClipStyle, act: (TimelineAction) -> Unit): Modifier =
    Modifier.semantics {
        contentDescription = beginningOf(clip.name)
        role = Role.Button
        if (isSelected) stateDescription = style.selectedLabel
        onClick {
            act(TimelineAction.Select(clip.id))
            true
        }
    }

@Composable
private fun ClipHeader(name: String, color: Color, style: AudioClipStyle, badges: @Composable RowScope.() -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(style.headerHeight)
            .padding(horizontal = style.padding),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        BasicText(
            text = beginningOf(name),
            modifier = Modifier.weight(weight = 1f, fill = true).clearAndSetSemantics {},
            style = style.nameStyle.copy(color = color),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        badges()
    }
}

private fun iconOf(zone: ClipZone?, isLocked: Boolean): PointerIcon {
    if (isLocked) return PointerIcon.Default
    return when (zone) {
        ClipZone.Start, ClipZone.End -> resizeCursor()
        ClipZone.FadeIn, ClipZone.FadeOut, ClipZone.Gain -> PointerIcon.Crosshair
        ClipZone.Body -> moveCursor()
        null -> PointerIcon.Default
    }
}
