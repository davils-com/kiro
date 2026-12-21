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

package com.davils.kiro.ui.effects.hello

import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.vector.PathParser

internal class HelloPaths(drawing: HelloDrawing) {
    val strokes: List<Path> = drawing.strokes.map { data -> pathOf(data) }

    val measures: List<PathMeasure> = strokes.map { stroke -> measureOf(stroke) }

    val schedule: StrokeSchedule = StrokeSchedule(FloatArray(measures.size) { index -> measures[index].length })
}

private fun pathOf(data: String): Path {
    val parser = PathParser().parsePathString(data)
    return parser.toPath()
}

private fun measureOf(stroke: Path): PathMeasure {
    val measure = PathMeasure()
    measure.setPath(path = stroke, forceClosed = false)
    return measure
}
