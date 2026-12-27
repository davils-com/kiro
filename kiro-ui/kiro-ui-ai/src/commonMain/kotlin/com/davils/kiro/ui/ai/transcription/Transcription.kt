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

package com.davils.kiro.ui.ai.transcription

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.animateScrollBy
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.PointerIcon
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import com.davils.kiro.ui.ai.kit.TABULAR
import com.davils.kiro.ui.ai.texts.AiTexts
import com.davils.kiro.ui.components.Orientation
import com.davils.kiro.ui.components.primitive.interaction.animateColor
import com.davils.kiro.ui.components.primitive.interaction.collectInteractionState
import com.davils.kiro.ui.components.primitive.interaction.focusOutline
import com.davils.kiro.ui.components.scrollarea.LazyScrollArea
import com.davils.kiro.ui.components.scrollarea.ScrollAreaStyles
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.accessibility.scaledWithText
import com.davils.kiro.ui.core.focus.focusAnchor
import com.davils.kiro.ui.core.motion.sizeTransition
import com.davils.kiro.ui.core.motion.tweenOf
import com.davils.kiro.ui.core.spacing.invoke
import com.davils.kiro.ui.core.state.StateValue
import com.davils.kiro.ui.core.state.resolve
import com.davils.kiro.ui.core.typography.clockOf
import com.davils.kiro.ui.core.typography.textStyleOf
import kotlin.time.Duration

/**
 * The segments of a transcript with their times, the segment at [currentTime] marked and scrolled into view.
 *
 * A click on a segment, or Enter on it, asks to seek to its start through [onSeek]; playing, recognising and timing
 * stay with the caller, who moves [currentTime] along. The segments come in the order of their start.
 *
 * @param segments the segments of the transcript, ordered by their start.
 * @param currentTime the time of the recording that is played now.
 * @param onSeek called with the start of a segment that asks to be played.
 * @param modifier the modifier of the transcript.
 * @param style the look and the texts of the transcript.
 * @since 1.0.0
 */
@Composable
public fun Transcription(
    segments: List<TranscriptSegment>,
    currentTime: Duration,
    onSeek: (Duration) -> Unit,
    modifier: Modifier = Modifier,
    style: TranscriptionStyle = transcriptionStyle(),
) {
    val spoken = segments.toList()
    val locator = remember(spoken) { SegmentLocator(spoken) }
    val active = locator.indexAt(currentTime)
    val state = rememberLazyListState()
    LaunchedEffect(key1 = active, key2 = state) { reveal(state = state, index = active, style = style) }
    LazyScrollArea(
        modifier = modifier.then(
            Modifier
                .heightIn(max = style.maxHeight)
                .semantics { contentDescription = style.title },
        ),
        state = state,
        orientation = Orientation.Vertical,
        contentPadding = PaddingValues(),
        style = style.scrollArea,
    ) {
        itemsIndexed(spoken) { index, segment ->
            key(segment.start) {
                SegmentRow(segment = segment, isActive = index == active, style = style) { onSeek(segment.start) }
            }
        }
    }
}

private suspend fun reveal(state: LazyListState, index: Int, style: TranscriptionStyle) {
    if (index < 0) return
    val layout = state.layoutInfo
    val item = layout.visibleItemsInfo.firstOrNull { info -> info.index == index }
    if (item == null) {
        state.scrollToItem(index)
        return
    }
    val isWhole = item.offset >= layout.viewportStartOffset && item.offset + item.size <= layout.viewportEndOffset
    if (!isWhole) state.animateScrollBy(value = item.offset.toFloat(), animationSpec = style.scrollAnimation)
}

@Composable
private fun SegmentRow(segment: TranscriptSegment, isActive: Boolean, style: TranscriptionStyle, onClick: () -> Unit) {
    val source = remember { MutableInteractionSource() }
    val state = source.collectInteractionState(isSelected = isActive)
    val target = style.activeContainer.takeIf { isActive } ?: style.rowContainer.resolve(state)
    val container = animateColor(targetValue = target, animationSpec = style.colorAnimation)
    val time = style.time(segment.start)
    val click = Modifier.clickable(
        interactionSource = source,
        indication = null,
        onClickLabel = style.seek(time),
        role = Role.Button,
        onClick = onClick,
    )
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .focusOutline(source = source, shape = style.rowShape)
            .background(color = container.value, shape = style.rowShape)
            .pointerHoverIcon(PointerIcon.Hand)
            .focusAnchor()
            .then(click)
            .semantics { selected = isActive }
            .padding(horizontal = style.rowHorizontalPadding, vertical = style.rowVerticalPadding),
        horizontalArrangement = Arrangement.spacedBy(style.rowGap),
        verticalAlignment = Alignment.Top,
    ) {
        Text(
            text = time,
            modifier = Modifier.widthIn(min = style.timeWidth.scaledWithText()),
            style = style.timeStyle,
            color = style.timeColor,
        )
        Column(modifier = Modifier.weight(1f)) {
            if (segment.speaker.isNotEmpty()) {
                Text(text = segment.speaker, style = style.speakerStyle, color = style.speakerColor)
            }
            Text(
                text = segment.text,
                style = style.textStyle,
                color = style.activeTextColor.takeIf { isActive } ?: style.textColor,
            )
        }
    }
}

internal fun defaultTranscriptionStyle(theme: Theme): TranscriptionStyle {
    val colors = theme.colors
    val scale = theme.typography.scale
    return TranscriptionStyle(
        maxHeight = theme.spacing(steps = 80f),
        scrollArea = ScrollAreaStyles.Default.resolve(theme),
        rowShape = theme.radii.shape(theme.radii.md),
        rowHorizontalPadding = theme.sizes.sm.padding,
        rowVerticalPadding = theme.spacing(steps = 1.5f),
        rowGap = theme.sizes.md.gap,
        rowContainer = StateValue(default = Color.Transparent, hovered = colors.fill.soft, pressed = colors.fill.hover),
        activeContainer = colors.accent.soft,
        colorAnimation = theme.tweenOf(duration = theme.motion.durations.short),
        timeStyle = theme.textStyleOf(size = scale.xs, family = theme.typography.families.mono).copy(
            fontFeatureSettings = TABULAR,
        ),
        timeColor = colors.content.subtle,
        timeWidth = theme.spacing(steps = 10f),
        speakerStyle = theme.textStyleOf(size = scale.xs, weight = FontWeight.Medium),
        speakerColor = colors.content.subtle,
        textStyle = theme.textStyleOf(size = scale.sm),
        textColor = colors.content.default,
        activeTextColor = colors.content.strong,
        scrollAnimation = theme.sizeTransition(),
        title = AiTexts.transcription.title.text(theme.formats),
        time = ::clockOf,
        seek = TranscriptionText(theme.formats)::seek,
    )
}
