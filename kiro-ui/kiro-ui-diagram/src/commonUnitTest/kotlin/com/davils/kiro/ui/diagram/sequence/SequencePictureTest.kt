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

package com.davils.kiro.ui.diagram.sequence

import com.davils.kiro.ui.diagram.fixture.lines
import com.davils.kiro.ui.diagram.fixture.sequencePicture
import com.davils.kiro.ui.diagram.fixture.shapes
import com.davils.kiro.ui.diagram.fixture.texts
import com.davils.kiro.ui.diagram.model.internal.NodeShape
import com.davils.kiro.ui.diagram.picture.internal.Mark
import com.davils.kiro.ui.diagram.picture.internal.Picture
import com.davils.kiro.ui.diagram.picture.internal.ShapeLook
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.collections.shouldHaveSize
import io.kotest.matchers.floats.shouldBeGreaterThan
import io.kotest.matchers.floats.shouldBeGreaterThanOrEqual
import io.kotest.matchers.floats.shouldBeLessThan
import io.kotest.matchers.shouldBe

private const val OPENING: String = "A->>B: a"
private const val LOOP_POINTS: Int = 4
private const val BARS: Int = 3

private fun drawn(vararg rows: String): Picture = sequencePicture(lines("sequenceDiagram", *rows))

private fun Picture.textOf(text: String): Mark.Text = texts().first { mark -> mark.words.text == text }

private fun Picture.centerOf(text: String): Float {
    val place = textOf(text).place
    return place.center.x
}

private fun Picture.written(sign: String): List<String> {
    val words = texts().map { mark -> mark.words.text }
    return words.filter { text -> sign in text }
}

private fun Picture.shapesOf(look: ShapeLook): List<Mark.Shape> = shapes().filter { shape -> shape.look == look }

class SequencePictureTest : FunSpec({
    test("messages follow each other, and their text fits between the participants") {
        val picture = drawn("A->>B: A text that is much longer than the names", "B-->>A: Back")
        val first = picture.textOf("A text that is much longer than the names")
        val second = picture.textOf("Back")
        val [left, right] = listOf("A", "B").map { name -> picture.centerOf(name) }

        second.place.top shouldBeGreaterThan first.place.bottom
        first.place.left shouldBeGreaterThan left
        first.place.right shouldBeLessThan right
    }

    test("numbers count the messages") {
        val picture = drawn("autonumber", OPENING, "B->>A: b")
        picture.written(".") shouldContainExactly listOf("1. a", "2. b")
    }

    test("a message to oneself goes around on the right") {
        val picture = drawn("A->>A: again", OPENING)
        val line = picture.lines().maxBy { mark -> mark.points.size }
        line.points shouldHaveSize LOOP_POINTS
        val text = picture.textOf("again")
        text.place.left shouldBeGreaterThan line.points.maxOf { point -> point.x }
        text.place.right shouldBeLessThan picture.textOf("B").place.left
    }

    test("activations lie on their participant and in each other") {
        val picture = drawn("A->>+B: a", "B->>+B: b", "B->>-B: c", "B-->>-A: d", "activate A")
        val bars = picture.shapesOf(ShapeLook.Node).filter { shape -> shape.shape == NodeShape.Rectangle }
        val [outer, inner] = bars.filter { bar -> bar.bounds.left > picture.textOf("A").place.right }
        bars shouldHaveSize BARS
        inner.bounds.left shouldBeGreaterThan outer.bounds.left
        inner.bounds.top shouldBeGreaterThan outer.bounds.top
        inner.bounds.bottom shouldBeLessThan outer.bounds.bottom
    }

    test("notes stand left, right or over") {
        val sides = lines("Note left of A: left", "Note right of A: right", "Note over A: over")
        val picture = drawn(sides, "Note over A,B: both")
        val center = picture.centerOf("A")
        val [left, right, over, both] = picture.shapesOf(ShapeLook.Note).map { shape -> shape.bounds }

        left.right shouldBeLessThan center
        right.left shouldBeGreaterThan center
        over.center.x shouldBe center
        both.right shouldBeGreaterThan picture.centerOf("B")
    }

    test("frames hold their messages and frames") {
        val inside = lines("alt yes", "A->>B: b", "else no", "A->>B: c", "end")
        val picture = drawn("loop often", OPENING, inside, "end", "opt", "end")
        val [empty, outer, inner] = picture.shapesOf(ShapeLook.Group).map { shape -> shape.bounds }

        empty.top shouldBeGreaterThan outer.bottom
        inner.top shouldBeGreaterThan outer.top
        inner.bottom shouldBeLessThan outer.bottom
        inner.left shouldBeGreaterThan outer.left
        inner.right shouldBeGreaterThanOrEqual picture.textOf("c").place.right
        picture.written("[") shouldContainExactly listOf("Alternative  [yes]", "[no]", "Loop  [often]")
        drawn("rect red", OPENING, "end").shapesOf(ShapeLook.Group) shouldHaveSize 1
    }

    test("participants without messages stand beside each other") {
        val picture = drawn("actor A", "participant B")
        picture.shapes().map { shape -> shape.shape } shouldContainExactly listOf(NodeShape.Person, NodeShape.Rounded)
        sequencePicture("sequenceDiagram").marks.shouldBeEmpty()
    }
})
