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

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.diagram.fixture.diagramOf
import com.davils.kiro.ui.diagram.fixture.valuesOf
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
import io.kotest.matchers.string.shouldStartWith

class DiagramValuesTest : FunSpec({
    val style = DiagramStyles.Default.resolve(Theme.light())
    val samples = listOf(
        valuesOf(name = "DiagramStyle", value = style, copy = style.copy(), changed = style.copy(node = style.note)),
        valuesOf(
            name = "DiagramShapeStyle",
            value = style.node,
            copy = style.node.copy(),
            changed = style.node.copy(fill = Color.Red),
        ),
        valuesOf(
            name = "DiagramLineStyle",
            value = style.line,
            copy = style.line.copy(),
            changed = style.line.copy(color = Color.Red),
        ),
        valuesOf(
            name = "DiagramSpacing",
            value = style.spacing,
            copy = style.spacing.copy(),
            changed = style.spacing.copy(gap = 1.dp),
        ),
        valuesOf(
            name = "DiagramFailure",
            value = DiagramFailure(reason = DiagramFailureReason.TooLong, position = 1),
            copy = DiagramFailure(reason = DiagramFailureReason.TooLong, position = 1),
            changed = DiagramFailure(reason = DiagramFailureReason.TooLong, position = 2),
        ),
        valuesOf(
            name = "ParsedDiagram",
            value = diagramOf("graph TD"),
            copy = diagramOf("graph TD"),
            changed = diagramOf("graph LR"),
        ),
    )
    samples.forEach { sample ->
        test("${sample.name} equals its copy, differs from a changed one and describes itself") {
            sample.copy shouldBe sample.value
            sample.copy.hashCode() shouldBe sample.value.hashCode()
            sample.changed shouldNotBe sample.value
            sample.value shouldNotBe Any()
            sample.value.toString() shouldStartWith sample.name
        }
    }
})
