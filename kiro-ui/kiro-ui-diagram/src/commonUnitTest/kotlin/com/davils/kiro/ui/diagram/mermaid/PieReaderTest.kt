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
import com.davils.kiro.ui.diagram.fixture.spoken
import com.davils.kiro.ui.diagram.model.internal.PieModel
import com.davils.kiro.ui.diagram.view.DiagramFailure
import com.davils.kiro.ui.diagram.view.DiagramFailureReason
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldEndWith

private const val HALVES: Double = 1.5
private val unexpected: DiagramFailure =
    DiagramFailure(reason = DiagramFailureReason.Unexpected, position = "pie\n".length)

private fun pieOf(value: String, head: String = "pie"): String = lines(head, "\"a\" : $value")

class PieReaderTest : FunSpec({
    test("reads slices, the title and whether the values are shown") {
        val diagram = diagramOf(lines("pie showData title Alarms", "\"a: b\" : 1.5", "\"c\" : 2"))
        val pie = checkNotNull(diagram.model as? PieModel)

        diagram.title shouldBe "Alarms"
        pie.isValueShown shouldBe true
        pie.slices.map { slice -> slice.label } shouldContainExactly listOf("a: b", "c")
        pie.slices.map { slice -> slice.value } shouldContainExactly listOf(HALVES, 2.0)
        diagramOf(lines("pie", "title Later", "\"a\" : 1")).title shouldBe "Later"
    }

    test("says what is wrong") {
        failureOf("pie").reason shouldBe DiagramFailureReason.Incomplete
        listOf("\"a\"", "\"a\" : b", "\"a\" : -1", "\"a\" : 0", "\"\" : 1", "\"a\" : NaN").forEach { line ->
            failureOf(lines("pie", line)) shouldBe unexpected
        }
        val many = List(Limits.NODES + 1) { "\"a\" : 1" }
        failureOf("pie\n" + many.joinToString("\n")).reason shouldBe DiagramFailureReason.TooComplex
    }

    test("a value has at most the digits that a number of the page can have") {
        listOf("1e100", "1.5e99", "1e-101", "1.5e-100", "1.7e308", "4.9e-324").forEach { value ->
            failureOf(pieOf(value)) shouldBe unexpected
        }
        listOf("1e99", "1.5e98", "1e-100", "1.5e-99").forEach { value ->
            spoken(pieOf(value)) shouldBe "Pie chart. a, 100%"
            spoken(pieOf(value = value, head = "pie showData")) shouldEndWith ", 100%"
        }
    }

    test("a text of another kind, an empty and a long one are no diagram") {
        failureOf("gantt\na").reason shouldBe DiagramFailureReason.UnknownKind
        failureOf(" \n%% only a comment").reason shouldBe DiagramFailureReason.Incomplete
        failureOf("a".repeat(Limits.TEXT + 1)) shouldBe
            DiagramFailure(reason = DiagramFailureReason.TooLong, position = Limits.TEXT)
        listOf("---", "title: a").map { line -> failureOf(line).reason } shouldContainExactly
            List(2) { DiagramFailureReason.UnknownKind }
    }
})
