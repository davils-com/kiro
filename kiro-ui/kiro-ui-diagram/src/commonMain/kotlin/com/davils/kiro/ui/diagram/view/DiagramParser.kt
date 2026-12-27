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

package com.davils.kiro.ui.diagram.view

import com.davils.kiro.ui.diagram.Limits
import com.davils.kiro.ui.diagram.flow.internal.FlowPoints
import com.davils.kiro.ui.diagram.mermaid.internal.DiagramReader
import com.davils.kiro.ui.diagram.model.internal.FlowModel
import com.davils.kore.core.outcome.Outcome

/**
 * Reads diagrams in the notation of Mermaid: flowcharts, state diagrams, sequence diagrams and pie charts.
 *
 * Colors, classes and clicks in the text are left out: the theme gives a diagram its look, and a diagram opens nothing.
 *
 * @since 1.0.0
 */
public object DiagramParser {
    /**
     * Reads a diagram.
     *
     * @param source the text of the diagram, such as `flowchart LR` and its lines.
     * @return the diagram, or what is wrong and where.
     * @since 1.0.0
     */
    public fun parse(source: String): Outcome<ParsedDiagram, DiagramFailure> {
        if (source.length > Limits.TEXT) {
            return Outcome.Failure(DiagramFailure(reason = DiagramFailureReason.TooLong, position = Limits.TEXT))
        }
        val reader = DiagramReader()
        val model = reader.read(source.replace(oldValue = "\r\n", newValue = " \n"))
        val isTooWide = model is FlowModel && FlowPoints(model).count() > Limits.POINTS
        val tooWide = DiagramFailure(reason = DiagramFailureReason.TooComplex, position = 0).takeIf { isTooWide }
        val diagram = model.takeUnless { isTooWide }?.let { found ->
            ParsedDiagram(source = source, title = reader.title, description = reader.description, model = found)
        }
        return diagram?.let { found -> Outcome.Success(found) } ?: Outcome.Failure(tooWide ?: failureOf(reader))
    }

    private fun failureOf(reader: DiagramReader): DiagramFailure =
        reader.failure ?: DiagramFailure(reason = DiagramFailureReason.Incomplete, position = 0)
}
