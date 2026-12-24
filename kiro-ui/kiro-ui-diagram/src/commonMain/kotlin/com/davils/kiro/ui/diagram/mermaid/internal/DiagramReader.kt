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

package com.davils.kiro.ui.diagram.mermaid.internal

import com.davils.kiro.ui.diagram.model.internal.DiagramModel
import com.davils.kiro.ui.diagram.view.DiagramFailure
import com.davils.kiro.ui.diagram.view.DiagramFailureReason

internal class DiagramReader {
    private val problem = Problem()
    private val readers: Map<String, (Statement, List<Statement>) -> DiagramModel?> = mapOf(
        "flowchart" to ::flow,
        "graph" to ::flow,
        "stateDiagram" to ::states,
        "stateDiagram-v2" to ::states,
        "sequenceDiagram" to ::sequence,
        "pie" to ::pie,
    )

    val failure: DiagramFailure? get() = problem.failure

    var title: String? = null
        private set

    var description: String? = null
        private set

    fun read(text: String): DiagramModel? {
        val source = DiagramSource.read(text)
        title = source.title
        description = source.description
        val header = source.lines.firstOrNull() ?: return problem.incomplete(0)
        return read(header = header, body = source.lines.drop(1))
    }

    private fun read(header: Statement, body: List<Statement>): DiagramModel? {
        val reader = readers[header.word.substringBefore(';')]
            ?: return problem.report(reason = DiagramFailureReason.UnknownKind, position = header.position)
        return reader(header, body)
    }

    private fun flow(header: Statement, body: List<Statement>): DiagramModel? =
        FlowReader(problem).read(header = header, body = body)

    private fun states(header: Statement, body: List<Statement>): DiagramModel? =
        StateReader(problem).read(header = header, body = body)

    private fun sequence(header: Statement, body: List<Statement>): DiagramModel? {
        val reader = SequenceReader(problem)
        val model = reader.read(header = header, body = body)
        title = reader.title ?: title
        return model
    }

    private fun pie(header: Statement, body: List<Statement>): DiagramModel? {
        val reader = PieReader(problem)
        val model = reader.read(header = header, body = body)
        title = reader.title ?: title
        return model
    }
}
