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
import com.davils.kiro.ui.diagram.fixture.failureOf
import com.davils.kiro.ui.diagram.fixture.flowOf
import com.davils.kiro.ui.diagram.fixture.lines
import com.davils.kiro.ui.diagram.model.internal.FlowDirection
import com.davils.kiro.ui.diagram.model.internal.FlowPoint
import com.davils.kiro.ui.diagram.model.internal.FlowStroke
import com.davils.kiro.ui.diagram.model.internal.LinkEnd
import com.davils.kiro.ui.diagram.model.internal.LinkLine
import com.davils.kiro.ui.diagram.model.internal.NodeShape
import com.davils.kiro.ui.diagram.view.DiagramFailure
import com.davils.kiro.ui.diagram.view.DiagramFailureReason
import com.davils.kiro.ui.diagram.view.DiagramParser
import com.davils.kore.core.outcome.fold
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.shouldBe

private const val HEAD: String = "graph TD"
private const val SIDE: Int = 20
private const val LONG: Int = 1_000
private const val CHAIN: Int = 150
private const val DASHES: Int = 100

private fun strokeOf(link: String): FlowStroke = flowOf("graph TD\nA $link B").links.single().stroke

private fun labelsOf(source: String): List<String> = flowOf(source).nodes.map { node -> node.label }

private fun pairsOf(source: String): List<String> {
    val flow = flowOf(source)
    return flow.links.map { link -> flow.nodes[link.from.index].label + flow.nodes[link.to.index].label }
}

private fun namesOf(prefix: String, count: Int): String = List(count) { index -> "$prefix$index" }.joinToString(" & ")

class FlowReaderTest : FunSpec({
    context("the size of a flowchart") {
        test("may be the most links at once, and not one more") {
            val links = lines(HEAD, "${namesOf(prefix = "a", count = SIDE)} --> ${namesOf(prefix = "b", count = SIDE)}")
            flowOf(links).links.size shouldBe Limits.LINKS
            failureOf("$links\nc --> d").reason shouldBe DiagramFailureReason.TooComplex
        }

        test("ends at the first name that is missing") {
            failureOf(lines(HEAD, "a --> &&&&")) shouldBe
                DiagramFailure(reason = DiagramFailureReason.Unexpected, position = "$HEAD\na --> ".length)
        }

        test("counts how far its links reach, in every group") {
            strokeOf("-".repeat(LONG) + ">").span shouldBe Limits.SPAN
            strokeOf("-".repeat(LONG)).span shouldBe Limits.SPAN
            strokeOf("-" + ".".repeat(LONG) + "->").span shouldBe Limits.SPAN
            strokeOf("-. a " + ".".repeat(LONG) + "->").span shouldBe Limits.SPAN
            strokeOf("-- a " + "-".repeat(LONG) + ">").span shouldBe Limits.SPAN
            val chain = List(CHAIN) { index -> "n$index ${"-".repeat(DASHES)}> n${index + 1}" }
            val across = List(Limits.LINKS - CHAIN) { "n0 --> n$CHAIN" }
            flowOf(lines(HEAD, chain.joinToString("\n"))).links.size shouldBe CHAIN
            failureOf(lines(HEAD, (chain + across).joinToString("\n"))) shouldBe
                DiagramFailure(reason = DiagramFailureReason.TooComplex, position = 0)
            val groups = List(Limits.DEPTH) { index -> "subgraph g$index" }
            val ends = List(Limits.DEPTH) { "end" }
            val nested = listOf(HEAD) + groups + chain + across + ends
            failureOf(nested.joinToString("\n")).reason shouldBe DiagramFailureReason.TooComplex
        }
    }

    context("the first line") {
        test("names the direction, which is down by default") {
            val names = listOf("graph", "graph TB", "flowchart TD", "graph BT", "graph LR", "flowchart RL")
            names.map { name -> flowOf(name).direction } shouldContainExactly listOf(
                FlowDirection.Down,
                FlowDirection.Down,
                FlowDirection.Down,
                FlowDirection.Up,
                FlowDirection.Right,
                FlowDirection.Left,
            )
            failureOf("graph XY").reason shouldBe DiagramFailureReason.Unexpected
        }

        test("may hold the first statements") {
            pairsOf("graph LR; A-->B; B-->C") shouldContainExactly listOf("AB", "BC")
        }
    }

    context("nodes") {
        test("have the shape of their brackets") {
            val brackets = listOf(
                "[a]" to NodeShape.Rectangle,
                "(a)" to NodeShape.Rounded,
                "([a])" to NodeShape.Stadium,
                "[[a]]" to NodeShape.Subroutine,
                "[(a)]" to NodeShape.Cylinder,
                "((a))" to NodeShape.Circle,
                "(((a)))" to NodeShape.DoubleCircle,
                "{a}" to NodeShape.Diamond,
                "{{a}}" to NodeShape.Hexagon,
                "[/a/]" to NodeShape.Parallelogram,
                """[\a\]""" to NodeShape.ParallelogramBack,
                """[/a\]""" to NodeShape.Trapezoid,
                """[\a/]""" to NodeShape.TrapezoidUpsideDown,
                ">a]" to NodeShape.Flag,
            )
            brackets.forEach { [text, shape] ->
                val node = flowOf("graph TD\nid$text").nodes.single()
                node.shape shouldBe shape
                node.label shouldBe "a"
            }
        }

        test("take signs, entities and line breaks into their text") {
            labelsOf(lines(HEAD, """a["b (c) ] d"]""")) shouldContainExactly listOf("b (c) ] d")
            labelsOf("graph TD\na[b<br/>c #amp; #35; #nothing;]") shouldContainExactly listOf("b\nc & # #nothing;")
            labelsOf(lines(HEAD, """a["`b`"]""")) shouldContainExactly listOf("b")
            labelsOf("graph TD\na[/usr/bin]") shouldContainExactly listOf("/usr/bin")
        }

        test("keep the text that they got anywhere") {
            labelsOf("graph TD\nA --> B\nB[Valve]:::hot --> C") shouldContainExactly listOf("A", "Valve", "C")
        }

        test("may have dashes and points in their names") {
            labelsOf("graph TD\nvalve-b --> v1.2") shouldContainExactly listOf("valve-b", "v1.2")
        }
    }

    context("links") {
        test("have a line and ends") {
            strokeOf("---").end shouldBe LinkEnd.None
            strokeOf("-->").end shouldBe LinkEnd.Arrow
            strokeOf("--x").end shouldBe LinkEnd.Cross
            strokeOf("--o").end shouldBe LinkEnd.Circle
            strokeOf("<-->").start shouldBe LinkEnd.Arrow
            strokeOf("x--x").start shouldBe LinkEnd.Cross
            strokeOf("o--o").start shouldBe LinkEnd.Circle
            strokeOf("-.->").line shouldBe LinkLine.Dotted
            strokeOf("==>").line shouldBe LinkLine.Thick
            strokeOf("~~~").line shouldBe LinkLine.Hidden
        }

        test("are as long as they are written") {
            listOf("-->", "---", "-.->").forEach { link -> strokeOf(link).span shouldBe 1 }
            listOf("--->", "----", "-..->", "===>").forEach { link -> strokeOf(link).span shouldBe 2 }
        }

        test("have a text in the middle or behind") {
            listOf("-- a b -->", "-->|a b|", "== a b ==>", "-. a b .->", "-- \"a b\" ---").forEach { link ->
                strokeOf(link).label shouldBe "a b"
            }
        }

        test("go from every node to every node, and on from there") {
            pairsOf("graph TD\nA & B --> C & D --> E") shouldContainExactly listOf("AC", "AD", "BC", "BD", "CE", "DE")
        }
    }

    context("groups") {
        test("hold nodes and groups, and can be linked") {
            val inner = lines("subgraph Inner part", "C", "end")
            val outer = lines("subgraph plant [The plant]", "direction LR", "B", inner, "end")
            val flow = flowOf(lines(HEAD, "A --> plant", outer))
            flow.groups.map { group -> group.title } shouldContainExactly listOf("The plant", "Inner part")
            flow.groups.map { group -> group.parent } shouldContainExactly listOf(null, 0)
            flow.groups.first().direction shouldBe FlowDirection.Right
            flow.nodes.map { node -> node.group } shouldContainExactly listOf(null, 0, 1)
            flow.links.single().to shouldBe FlowPoint(index = 0, isGroup = true)
        }

        test("cannot be linked with what is in them") {
            val source = lines(HEAD, "subgraph a", "b --> a", "end")
            failureOf(source) shouldBe
                DiagramFailure(reason = DiagramFailureReason.Unexpected, position = source.indexOf(" -->") + 1)
        }
    }

    test("leaves out looks, clicks and comments") {
        val flow = flowOf(
            lines(
                "%% a comment",
                HEAD,
                "A --> B",
                "classDef hot fill:#f00",
                "class A hot",
                "style B fill:#0f0",
                "linkStyle 0 stroke:#00f",
                "click A \"https://example.org\"",
            ),
        )
        flow.nodes.map { node -> node.label } shouldContainExactly listOf("A", "B")
    }

    context("failures") {
        test("say what is missing") {
            listOf("A -->", "A[b", "A -- b", "A -->|b", "A -. b", "subgraph a", "A -->|b| ", "A & ").forEach { line ->
                failureOf("graph TD\n$line").reason shouldBe DiagramFailureReason.Incomplete
            }
        }

        test("say what does not belong there") {
            listOf("A B", "end", "A --> !", "A@{ shape: rect }", "direction XY").forEach { line ->
                failureOf("graph TD\n$line").reason shouldBe DiagramFailureReason.Unexpected
            }
            failureOf("graph TD\nA --> B\nC D").position shouldBe "graph TD\nA --> B\nC ".length
        }

        test("say what is too much") {
            val nodes = List(Limits.NODES + 1) { index -> "n$index" }
            failureOf(lines(HEAD, nodes.joinToString("\n"))).reason shouldBe DiagramFailureReason.TooComplex
            val links = List(Limits.LINKS + 1) { "A --> B" }
            failureOf(lines(HEAD, links.joinToString("\n"))).reason shouldBe DiagramFailureReason.TooComplex
            val groups = List(Limits.DEPTH + 1) { index -> "subgraph g$index" }
            failureOf(lines(HEAD, groups.joinToString("\n"))).reason shouldBe DiagramFailureReason.TooComplex
        }
    }

    test("no text of brackets, dashes and names breaks the reader") {
        val parts = """A [ ] ( ) { } " | - -- > = . & ; : end subgraph""".split(' ')
        val pairs = parts.flatMap { first -> parts.map { second -> first + second } }
        val pieces = pairs.flatMap { first -> parts.map { second -> "graph TD\n$first $second" } }
        val positions = pieces.map { piece ->
            val outcome = DiagramParser.parse(piece)
            outcome.fold(onSuccess = { 0 }, onFailure = { failure -> failure.position - piece.length })
        }
        positions.filter { behind -> behind > 0 }.shouldBeEmpty()
    }
})
