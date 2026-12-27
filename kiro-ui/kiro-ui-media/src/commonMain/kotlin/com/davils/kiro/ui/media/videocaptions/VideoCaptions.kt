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

package com.davils.kiro.ui.media.videocaptions

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.TextUnit
import com.davils.kiro.platform.video.caption.Caption
import com.davils.kiro.platform.video.caption.CaptionAlign
import com.davils.kiro.platform.video.caption.Captions
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.spacing.invoke
import com.davils.kiro.ui.core.typography.textStyleOf
import com.davils.kiro.ui.media.videocaptions.internal.CaptionLayout
import com.davils.kiro.ui.media.videocaptions.internal.styledTextOf
import com.davils.kiro.ui.media.videoplayer.VideoPlayerState

private const val HEIGHT_SHARE: Float = 0.05f

/**
 * Shows the captions of the moment where their file wants them, such as in the captions of the
 * [VideoPlayer][com.davils.kiro.ui.media.videoplayer.VideoPlayer]. The text grows with the video, but never falls below
 * the size of the style. When two captions want the same place, one moves by as many lines as it takes for both to be
 * read; one that is alone stays exactly where its file wants it.
 *
 * @param captions the captions of the video.
 * @param state says where the video is.
 * @param modifier the modifier of the space the captions lie in, which is as large as it can be.
 * @param style the look of the captions.
 * @param caption shows one caption, or `null` for its text, of which at most 2000 letters are shown.
 * @since 1.0.0
 */
@Composable
public fun VideoCaptions(
    captions: Captions,
    state: VideoPlayerState,
    modifier: Modifier = Modifier,
    style: VideoCaptionsStyle = videoCaptionsStyle(),
    caption: (@Composable (Caption) -> Unit)? = null,
) {
    val shown by remember(captions, state) { derivedStateOf { captions.at(state.position) } }
    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val height = maxHeight * style.heightShare
        val text = textStyleOf(style = style, wanted = with(LocalDensity.current) { height.toSp() })
        CaptionLayout(captions = shown, gap = style.gap) { line ->
            caption?.invoke(line) ?: CaptionText(caption = line, text = text, style = style)
        }
    }
}

@Composable
private fun CaptionText(caption: Caption, text: TextStyle, style: VideoCaptionsStyle) {
    val box = Modifier
        .background(color = style.container, shape = style.shape)
        .padding(horizontal = style.paddingHorizontal, vertical = style.paddingVertical)
    val align = when (caption.place.align) {
        CaptionAlign.Start -> TextAlign.Start
        CaptionAlign.Center -> TextAlign.Center
        CaptionAlign.End -> TextAlign.End
    }
    BasicText(text = styledTextOf(caption), modifier = box, style = text.copy(textAlign = align))
}

private fun textStyleOf(style: VideoCaptionsStyle, wanted: TextUnit): TextStyle {
    val smallest = style.text.fontSize.value
    val largest = maxOf(a = smallest, b = style.largestTextSize.value)
    val factor = wanted.value.coerceIn(minimumValue = smallest, maximumValue = largest) / smallest
    return style.text.copy(
        color = style.color,
        fontSize = style.text.fontSize * factor,
        lineHeight = style.text.lineHeight * factor,
    )
}

internal fun defaultVideoCaptionsStyle(theme: Theme): VideoCaptionsStyle {
    val scale = theme.typography.scale
    return VideoCaptionsStyle(
        text = theme.textStyleOf(size = scale.sm),
        color = theme.colors.content.default,
        largestTextSize = scale.xl3.fontSize,
        heightShare = HEIGHT_SHARE,
        container = theme.colors.surface.overlay,
        shape = theme.radii.shape(theme.radii.sm),
        paddingHorizontal = theme.spacing(steps = 3f),
        paddingVertical = theme.spacing(steps = 1f),
        gap = theme.spacing(steps = 1f),
    )
}
