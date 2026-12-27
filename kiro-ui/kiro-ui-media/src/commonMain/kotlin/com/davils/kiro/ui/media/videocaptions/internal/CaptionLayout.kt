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
import androidx.compose.ui.unit.IntSize
import com.davils.kiro.platform.video.caption.Caption

@Composable
internal fun CaptionLayout(captions: List<Caption>, gap: Dp, caption: @Composable (Caption) -> Unit) {
    val content = @Composable {
        captions.forEach { shown -> key(shown) { Box { caption(shown) } } }
    }
    Layout(content = content) { measurables, constraints ->
        val space = constraints.copy(minWidth = 0, minHeight = 0)
        val boxes = measurables.map { measurable -> measurable.measure(space) }
        val between = gap.roundToPx()
        val size = IntSize(width = constraints.maxWidth, height = constraints.maxHeight)
        val sizes = boxes.map { box -> IntSize(width = box.width, height = box.height) }
        val wanted = captions.map(Caption::place).zip(sizes)
        val places = CaptionPlaces.placesOf(captions = wanted, space = size, gap = maxOf(a = between, b = 0))
        layout(width = size.width, height = size.height) {
            val placed = boxes.zip(places)
            placed.asReversed().forEach { [box, place] -> box.place(place) }
        }
    }
}
