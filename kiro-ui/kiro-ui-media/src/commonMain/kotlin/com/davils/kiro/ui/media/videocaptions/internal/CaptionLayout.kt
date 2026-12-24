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

package com.davils.kiro.ui.media.videocaptions.internal

import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.unit.Dp
import com.davils.kiro.platform.video.caption.Caption
import com.davils.kiro.platform.video.caption.CaptionAlign
import com.davils.kiro.platform.video.caption.CaptionPlace

private val anchors: Map<CaptionAlign, Float> = mapOf(
    CaptionAlign.Start to 0f,
    CaptionAlign.Center to 0.5f,
    CaptionAlign.End to 1f,
)

@Composable
internal fun CaptionLayout(captions: List<Caption>, gap: Dp, caption: @Composable (Caption) -> Unit) {
    val content = @Composable {
        captions.forEach { shown -> key(shown) { Box { caption(shown) } } }
    }
    Layout(content = content) { measurables, constraints ->
        val space = constraints.copy(minWidth = 0, minHeight = 0)
        val boxes = measurables.map { measurable -> measurable.measure(space) }
        val between = gap.roundToPx()
        layout(width = constraints.maxWidth, height = constraints.maxHeight) {
            var bottom = constraints.maxHeight
            val shownBoxes = boxes.zip(captions)
            shownBoxes.asReversed().forEach { [box, shown] ->
                val lowest = bottom - box.height
                val wanted = shown.place.top?.let { share -> (share * constraints.maxHeight).toInt() }
                val top = wanted ?: lowest
                if (wanted == null) bottom = top - between
                box.place(
                    x = startOf(place = shown.place, width = box.width, space = constraints.maxWidth),
                    y = minOf(a = top, b = constraints.maxHeight - box.height).coerceAtLeast(0),
                )
            }
        }
    }
}

private fun startOf(place: CaptionPlace, width: Int, space: Int): Int {
    val anchor = anchors.getValue(place.align)
    val at = (place.start ?: anchor) * space - anchor * width
    return at.toInt().coerceIn(minimumValue = 0, maximumValue = maxOf(a = space - width, b = 0))
}
