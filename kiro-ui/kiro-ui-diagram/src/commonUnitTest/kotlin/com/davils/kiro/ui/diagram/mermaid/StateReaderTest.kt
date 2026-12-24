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

import com.davils.kiro.ui.diagram.fixture.failureOf
import com.davils.kiro.ui.diagram.fixture.flowOf
import com.davils.kiro.ui.diagram.model.internal.FlowDirection
import com.davils.kiro.ui.diagram.model.internal.FlowKind
import com.davils.kiro.ui.diagram.model.internal.LinkLine
import com.davils.kiro.ui.diagram.model.internal.NodeShape
import com.davils.kiro.ui.diagram.view.DiagramFailureReason
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.shouldBe

private fun states(vararg rows: String): String = "stateDiagram-v2\n" + rows.joinToString("\n")

class StateReaderTest : FunSpec({
    test("reads transitions with their text, a start and an end") {
        val flow = flowOf(states("direction LR", "[*] --> Idle", "Idle --> Running : start", "Running --> [*]"))

        flow.kind shouldBe FlowKind.States
        flow.direction shouldBe FlowDirection.Right
        flow.nodes.map { node -> node.shape } shouldContainExactly
            listOf(NodeShape.Start, NodeShape.Rounded, NodeShape.Rounded, NodeShape.End)
        flow.links.map { link -> link.stroke.label } shouldContainExactly listOf("", "start", "")
    }

    test("reads names, descriptions, choices and forks") {
        val flow = flowOf(
            states(
                "state \"Waiting for a person\" as Idle",
                "Running : The pump runs",
                "state c <<choice>>",
                "state f <<fork>>",
                "Alone",
                "hide empty description",
            ),
        )
        flow.nodes.map { node -> node.label } shouldContainExactly
            listOf("Waiting for a person", "The pump runs", "", "", "Alone")
        flow.nodes.map { node -> node.shape } shouldContain NodeShape.Bar
    }

    test("a composite state has a start and an end of its own") {
        val flow = flowOf(states("[*] --> A", "state A {", "[*] --> B", "}", "state \"Long\" as C {", "D", "}"))

        flow.nodes.count { node -> node.shape == NodeShape.Start } shouldBe 2
        flow.groups.map { group -> group.title } shouldContainExactly listOf("A", "Long")
        val first = flow.links.first()
        first.to.isGroup shouldBe true
    }

    test("a note hangs at its state, in one line or in several") {
        val flow = flowOf(states("A", "note right of A : short", "note left of A", "long", "note", "end note"))
        val notes = flow.nodes.filter { node -> node.shape == NodeShape.Note }

        notes.map { node -> node.label } shouldContainExactly listOf("short", "long\nnote")
        flow.links.all { link -> link.stroke.line == LinkLine.Dotted } shouldBe true
    }

    test("says what is wrong") {
        val states = listOf("--", "a b", "}", "state x <<odd>>", "state a b")
        val others = listOf("a --> b c", "note here: a", "direction A")
        (states + others).forEach { line -> failureOf(states(line)).reason shouldBe DiagramFailureReason.Unexpected }
        listOf("state A {", "note left of A").forEach { line ->
            failureOf(states(line)).reason shouldBe DiagramFailureReason.Incomplete
        }
    }
})
