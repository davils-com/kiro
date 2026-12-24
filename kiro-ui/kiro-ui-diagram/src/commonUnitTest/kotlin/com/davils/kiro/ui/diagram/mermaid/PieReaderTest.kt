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
import com.davils.kiro.ui.diagram.model.internal.PieModel
import com.davils.kiro.ui.diagram.view.DiagramFailure
import com.davils.kiro.ui.diagram.view.DiagramFailureReason
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.shouldBe

private const val HALVES: Double = 1.5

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
        val unexpected = DiagramFailure(reason = DiagramFailureReason.Unexpected, position = "pie\n".length)
        listOf("\"a\"", "\"a\" : b", "\"a\" : -1", "\"a\" : 0", "\"\" : 1", "\"a\" : NaN").forEach { line ->
            failureOf(lines("pie", line)) shouldBe unexpected
        }
        val many = List(Limits.NODES + 1) { "\"a\" : 1" }
        failureOf("pie\n" + many.joinToString("\n")).reason shouldBe DiagramFailureReason.TooComplex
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
