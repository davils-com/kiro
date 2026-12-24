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

package com.davils.kiro.ui.diagram.fixture

import androidx.compose.ui.geometry.Size
import com.davils.kiro.ui.diagram.flow.internal.FlowPicture
import com.davils.kiro.ui.diagram.model.internal.FlowModel
import com.davils.kiro.ui.diagram.model.internal.SequenceModel
import com.davils.kiro.ui.diagram.picture.internal.Mark
import com.davils.kiro.ui.diagram.picture.internal.Measures
import com.davils.kiro.ui.diagram.picture.internal.Picture
import com.davils.kiro.ui.diagram.sequence.internal.SequencePicture
import com.davils.kiro.ui.diagram.speech.internal.FrameNames
import com.davils.kiro.ui.diagram.view.DiagramFailure
import com.davils.kiro.ui.diagram.view.DiagramParser
import com.davils.kiro.ui.diagram.view.ParsedDiagram
import com.davils.kore.core.outcome.fold
import com.davils.kore.core.outcome.getOrNull

private const val LETTER: Float = 7f
private const val LINE: Float = 16f

internal val measures: Measures = Measures(
    ruler = { words ->
        val rows = words.text.split('\n')
        Size(width = rows.maxOf { row -> row.length } * LETTER, height = rows.size * LINE)
    },
    unit = 1f,
    padding = 16f,
    gap = 40f,
    levelGap = 48f,
)

internal fun diagramOf(source: String): ParsedDiagram {
    val outcome = DiagramParser.parse(source)
    return checkNotNull(outcome.getOrNull()) { "$source was not read: $outcome" }
}

internal fun failureOf(source: String): DiagramFailure {
    val outcome = DiagramParser.parse(source)
    return outcome.fold(onSuccess = { error("$source was read") }, onFailure = { failure -> failure })
}

internal fun flowOf(source: String): FlowModel = checkNotNull(diagramOf(source).model as? FlowModel)

internal fun sequenceOf(source: String): SequenceModel = checkNotNull(diagramOf(source).model as? SequenceModel)

internal fun flowPicture(source: String): Picture = FlowPicture(model = flowOf(source), measures = measures).draw()

internal fun sequencePicture(source: String): Picture =
    SequencePicture(model = sequenceOf(source), measures = measures, names = FrameNames(formatsOf("en"))).draw()

internal fun Picture.shapes(): List<Mark.Shape> = marks.filterIsInstance<Mark.Shape>()

internal fun Picture.lines(): List<Mark.Line> = marks.filterIsInstance<Mark.Line>()

internal fun Picture.texts(): List<Mark.Text> = marks.filterIsInstance<Mark.Text>()
