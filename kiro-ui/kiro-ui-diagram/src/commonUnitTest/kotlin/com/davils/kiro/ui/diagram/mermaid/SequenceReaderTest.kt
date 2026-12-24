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

package com.davils.kiro.ui.diagram.mermaid

import com.davils.kiro.ui.diagram.Limits
import com.davils.kiro.ui.diagram.fixture.diagramOf
import com.davils.kiro.ui.diagram.fixture.failureOf
import com.davils.kiro.ui.diagram.fixture.lines
import com.davils.kiro.ui.diagram.fixture.sequenceOf
import com.davils.kiro.ui.diagram.model.internal.LinkEnd
import com.davils.kiro.ui.diagram.model.internal.LinkLine
import com.davils.kiro.ui.diagram.model.internal.NoteSide
import com.davils.kiro.ui.diagram.model.internal.SequenceStep
import com.davils.kiro.ui.diagram.view.DiagramFailureReason
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.shouldBe

private fun sequence(vararg rows: String): String = "sequenceDiagram\n" + rows.joinToString("\n")

private fun messageOf(arrow: String): SequenceStep.Message? =
    sequenceOf(sequence("A${arrow}B: text")).steps.single() as? SequenceStep.Message

class SequenceReaderTest : FunSpec({
    test("reads participants in their order, with names of their own") {
        val model = sequenceOf(sequence("participant B as Valve", "actor A", "A->>C: Open", "autonumber"))

        model.actors.map { actor -> actor.label } shouldContainExactly listOf("Valve", "A", "C")
        model.actors.map { actor -> actor.isPerson } shouldContainExactly listOf(false, true, false)
        model.isNumbered shouldBe true
    }

    test("reads every arrow") {
        val arrows = listOf("->", "-->", "->>", "-->>", "-x", "--x", "-)", "--)", "<<->>", "<<-->>")
        val strokes = arrows.map { arrow -> messageOf(arrow)?.stroke }

        strokes.map { stroke -> stroke?.end } shouldContainExactly listOf(
            LinkEnd.None,
            LinkEnd.None,
            LinkEnd.Arrow,
            LinkEnd.Arrow,
            LinkEnd.Cross,
            LinkEnd.Cross,
            LinkEnd.Open,
            LinkEnd.Open,
            LinkEnd.Arrow,
            LinkEnd.Arrow,
        )
        val dotted = strokes.map { stroke -> stroke?.line == LinkLine.Dotted }
        dotted shouldContainExactly arrows.map { arrow -> "--" in arrow }
        strokes.map { stroke -> stroke?.label }.distinct() shouldContainExactly listOf("text")
        strokes.last()?.start shouldBe LinkEnd.Arrow
    }

    test("reads activations at a message and on their own") {
        val steps = sequenceOf(sequence("A->>+B: a", "B-->>-A: b", "activate A", "deactivate A")).steps
        val turns = steps.filterIsInstance<SequenceStep.Activation>()

        turns.map { step -> step.actor } shouldContainExactly listOf(1, 1, 0, 0)
        turns.map { step -> step.isStart } shouldContainExactly listOf(true, false, true, false)
    }

    test("reads notes and frames") {
        val notes = sequenceOf(sequence("Note left of A: a", "note right of B: b", "Note over B,A: c")).steps
        notes.filterIsInstance<SequenceStep.Note>().map { note -> note.side } shouldContainExactly
            listOf(NoteSide.Left, NoteSide.Right, NoteSide.Over)

        val alternative = lines("alt a", "A->>B: b", "else c", "opt", "end", "end")
        val parallel = lines("par x", "and y", "end")
        val frames = sequenceOf(sequence(alternative, parallel, "rect rgb(1, 2, 3)", "end")).steps
        frames.filterIsInstance<SequenceStep.Opening>().map { frame -> frame.text } shouldContainExactly
            listOf("a", "", "x", "")
        frames.filterIsInstance<SequenceStep.Division>().map { part -> part.text } shouldContainExactly listOf("c", "y")
    }

    test("takes its title from the text, from the head or from the accessible title") {
        diagramOf(sequence("title: The start", "A->>B: a")).title shouldBe "The start"
        diagramOf(lines("---", "title: \"The head\"", "---", "pie", "\"a\" : 1")).title shouldBe "The head"
        val named = diagramOf(lines("graph TD", "accTitle: Name", "accDescr: What it shows", "A"))
        named.title shouldBe "Name"
        named.description shouldBe "What it shows"
    }

    test("says what is wrong") {
        val unexpected = listOf("A", "end", "deactivate A", "Note A: a", "Note over A", "box Group", "else a")
        unexpected.forEach { line -> failureOf(sequence(line)).reason shouldBe DiagramFailureReason.Unexpected }
        listOf("loop a", "participant ", "A->>: a").forEach { line ->
            failureOf(sequence(line)).reason shouldBe DiagramFailureReason.Incomplete
        }
        val many = List(Limits.LINKS + 1) { "A->>B: a" }
        failureOf(sequence(many.joinToString("\n"))).reason shouldBe DiagramFailureReason.TooComplex
        val deep = List(Limits.DEPTH + 1) { "loop" }
        failureOf(sequence(deep.joinToString("\n"))).reason shouldBe DiagramFailureReason.TooComplex
    }
})
