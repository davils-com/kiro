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

package com.davils.kiro.ui.diagram.flow.internal

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import com.davils.kiro.ui.diagram.model.internal.FlowPoint

internal class Block(
    val size: Size,
    val places: Map<FlowPoint, Rect> = emptyMap(),
    val strands: Map<Int, List<Offset>> = emptyMap(),
    val labels: Map<Int, Rect> = emptyMap(),
    val ports: Map<Int, Offset> = emptyMap(),
) {
    fun moved(by: Offset): Block = Block(
        size = size,
        places = places.mapValues { place -> place.value.translate(by) },
        strands = strands.mapValues { strand -> strand.value.map { point -> point + by } },
        labels = labels.mapValues { label -> label.value.translate(by) },
        ports = ports.mapValues { port -> port.value + by },
    )
}
