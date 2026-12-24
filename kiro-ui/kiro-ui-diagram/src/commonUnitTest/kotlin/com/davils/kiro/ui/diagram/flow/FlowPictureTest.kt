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

package com.davils.kiro.ui.diagram.flow

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import com.davils.kiro.ui.diagram.fixture.flowPicture
import com.davils.kiro.ui.diagram.fixture.lines
import com.davils.kiro.ui.diagram.fixture.shapes
import com.davils.kiro.ui.diagram.fixture.texts
import com.davils.kiro.ui.diagram.model.internal.LinkLine
import com.davils.kiro.ui.diagram.model.internal.NodeShape
import com.davils.kiro.ui.diagram.picture.internal.Mark
import com.davils.kiro.ui.diagram.picture.internal.Picture
import com.davils.kiro.ui.diagram.picture.internal.ShapeLook
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.collections.shouldHaveSize
import io.kotest.matchers.floats.shouldBeGreaterThan
import io.kotest.matchers.floats.shouldBeLessThan
import io.kotest.matchers.shouldBe

private const val NEAR: Float = 0.5f
private const val PLANT_GROUPS: Int = 3
private const val DOWN: String = "graph TD"
private const val ACROSS: String = "graph LR"
private const val DOWNWARD: String = "direction TB"
private const val ALPHA: String = "Alpha"
private const val BETA: String = "Beta"
private const val LINK: String = "Alpha --> Beta"
private const val INLET: String = "Inlet"

private fun Picture.boundsOf(label: String): Rect {
    val text = texts().first { mark -> mark.words.text == label }
    val shapes = shapes().filter { shape -> shape.bounds.contains(text.place.center) }
    return shapes.minBy { shape -> shape.bounds.height * shape.bounds.width }.bounds
}

private fun Picture.links(): List<Mark.Line> = marks.filterIsInstance<Mark.Line>()

private fun Picture.bar(): Rect {
    val bar = shapes().first { shape -> shape.shape == NodeShape.Bar }
    return bar.bounds
}

private fun Offset.isAt(bounds: Rect): Boolean =
    bounds.inflate(NEAR).contains(this) && !bounds.deflate(NEAR).contains(this)

private fun Rect.holds(other: Rect): Boolean = contains(other.topLeft) && inflate(NEAR).contains(other.bottomRight)

class FlowPictureTest : FunSpec({
    context("the direction") {
        test("leads the links down, up, right or left") {
            val [down, up, right, left] = listOf("TB", "BT", "LR", "RL").map { name ->
                val picture = flowPicture(lines("graph $name", LINK))
                picture.boundsOf(BETA).center - picture.boundsOf(ALPHA).center
            }
            down.y shouldBeGreaterThan 0f
            down.x shouldBe 0f
            up.y shouldBeLessThan 0f
            right.x shouldBeGreaterThan 0f
            right.y shouldBe 0f
            left.x shouldBeLessThan 0f
        }
    }

    context("links") {
        test("start and end at the border of a rectangle") {
            val picture = flowPicture(lines(DOWN, "A[Alpha] --> B[Beta]"))
            val points = picture.links().single().points

            points.first().isAt(picture.boundsOf(ALPHA)) shouldBe true
            points.last().isAt(picture.boundsOf(BETA)) shouldBe true
        }

        test("touch slanted and round shapes on their line, not on their bounds") {
            val picture = flowPicture(lines(DOWN, "A{Alpha} --> B((Beta))", "A --> C((Gamma))", "A --> D((Delta))"))
            val bounds = picture.boundsOf(ALPHA)

            val starts = picture.links().map { link -> link.points.first() }
            starts.filter { start -> start.x != bounds.center.x }.forEach { start ->
                start.y shouldBeLessThan bounds.bottom
            }
        }

        test("hidden ones take their place without a line") {
            val picture = flowPicture(lines(DOWN, "A ~~~ B"))
            picture.links().shouldBeEmpty()
            picture.boundsOf("B").top shouldBeGreaterThan picture.boundsOf("A").bottom
        }

        test("to the same node go around beside it, with their text") {
            val picture = flowPicture(lines(DOWN, "Alpha -->|again| Alpha"))
            val bounds = picture.boundsOf(ALPHA)
            val text = picture.texts().first { mark -> mark.words.text == "again" }

            val loop = picture.links().single()
            loop.points.maxOf { point -> point.x } shouldBeGreaterThan bounds.right
            text.place.left shouldBeGreaterThan bounds.right
        }

        test("have their text between the nodes") {
            val picture = flowPicture(lines(DOWN, "Alpha -- yes --> Beta"))
            val text = picture.texts().first { mark -> mark.words.text == "yes" }
            text.place.top shouldBeGreaterThan picture.boundsOf(ALPHA).bottom
            text.place.bottom shouldBeLessThan picture.boundsOf(BETA).top
        }

        test("back to an earlier node go the other way") {
            val picture = flowPicture(lines(DOWN, LINK, "Beta -.-> Alpha"))
            val back = picture.links().first { link -> link.line == LinkLine.Dotted }
            back.points.first().isAt(picture.boundsOf(BETA)) shouldBe true
            back.points.last().isAt(picture.boundsOf(ALPHA)) shouldBe true
        }
    }

    context("groups") {
        val plant = lines(
            ACROSS,
            "subgraph plant [Plant]",
            DOWNWARD,
            "Pump --> Valve",
            "subgraph sensors [Sensors]",
            INLET,
            "end",
            "Valve --> Inlet",
            "end",
            "Inlet --> Screen",
            "Screen --> Pump",
            "plant --> Log",
            "subgraph Empty",
            "end",
        )

        test("hold what is in them and nothing else") {
            val picture = flowPicture(plant)
            val groups = picture.shapes().filter { shape -> shape.look == ShapeLook.Group }
            groups shouldHaveSize PLANT_GROUPS
            val [outer, inner] = groups.map { shape -> shape.bounds }

            outer.holds(inner) shouldBe true
            inner.holds(picture.boundsOf(INLET)) shouldBe true
            outer.holds(picture.boundsOf("Pump")) shouldBe true
            outer.overlaps(picture.boundsOf("Screen")) shouldBe false
            outer.overlaps(picture.boundsOf("Log")) shouldBe false
        }

        test("let a link through to the node it belongs to") {
            val picture = flowPicture(plant)
            val inlet = picture.boundsOf(INLET)
            val screen = picture.boundsOf("Screen")
            val passing = picture.links().filter { link -> link.points.first().isAt(inlet) }
            passing.map { link -> link.points.last().isAt(screen) } shouldContain true
        }

        test("take their own direction only when no link leaves them") {
            val group = lines(ACROSS, "subgraph g", DOWNWARD, LINK, "end")
            val own = flowPicture(group)
            own.boundsOf(BETA).center.x shouldBe own.boundsOf(ALPHA).center.x
            val linked = flowPicture(lines(group, "Beta --> C"))
            linked.boundsOf(BETA).center.y shouldBe linked.boundsOf(ALPHA).center.y
        }
    }

    test("a bar lies across the flow, and points have no text") {
        val states = lines("stateDiagram-v2", "state f <<fork>>", "[*] --> f", "f --> A", "f --> [*]")
        val bar = flowPicture(states).bar()
        val turned = flowPicture(lines(states, "direction LR")).bar()

        bar.width shouldBeGreaterThan bar.height
        turned.height shouldBeGreaterThan turned.width
        flowPicture(states).texts() shouldHaveSize 1
    }
})
