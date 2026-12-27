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

package com.davils.kiro.ui.core.layout

import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.Measurable
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.IntSize
import com.davils.kiro.ui.core.layout.fixture.Wanted
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

private const val NARROW: Int = 10
private const val WIDE: Int = 20
private const val LOW: Int = 30
private const val TALL: Int = 40
private const val HUGE: Int = 300_000
private const val LARGEST: Int = 262_142
private const val SPACE: Int = 100
private const val TIGHT: Int = 15

private val content = Wanted(widths = NARROW to WIDE, heights = LOW to TALL)

@OptIn(ExperimentalTestApi::class)
private fun <R : Any> asked(modifier: Modifier, wanted: Wanted, ask: (Measurable) -> R): R {
    val answers = mutableListOf<R>()
    val parent: @Composable () -> Unit = {
        Layout(content = { Layout(modifier = modifier, measurePolicy = wanted) }) { measurables, _ ->
            answers += ask(measurables.first())
            layout(width = 0, height = 0) {}
        }
    }
    runComposeUiTest {
        setContent(parent)
        waitForIdle()
    }
    return answers.last()
}

private fun lengths(modifier: Modifier, wanted: Wanted = content): List<Int> = asked(modifier, wanted) { child ->
    listOf(
        child.minIntrinsicWidth(Constraints.Infinity),
        child.maxIntrinsicWidth(Constraints.Infinity),
        child.minIntrinsicHeight(Constraints.Infinity),
        child.maxIntrinsicHeight(Constraints.Infinity),
    )
}

private fun size(modifier: Modifier, constraints: Constraints): IntSize = asked(modifier, content) { child ->
    val placeable = child.measure(constraints)
    IntSize(width = placeable.width, height = placeable.height)
}

class NaturalIntrinsicsTest : FunSpec({
    context("an element that is asked for the size it wants") {
        test("answers with its natural width and leaves the height to its content") {
            lengths(Modifier.naturalWidth(IntrinsicSize.Min)) shouldBe listOf(NARROW, NARROW, LOW, TALL)
            lengths(Modifier.naturalWidth(IntrinsicSize.Max)) shouldBe listOf(WIDE, WIDE, LOW, TALL)
        }

        test("answers with its natural height and leaves the width to its content") {
            lengths(Modifier.naturalHeight(IntrinsicSize.Min)) shouldBe listOf(NARROW, WIDE, LOW, LOW)
            lengths(Modifier.naturalHeight(IntrinsicSize.Max)) shouldBe listOf(NARROW, WIDE, TALL, TALL)
        }

        test("answers with the largest length there is for a content that wants more") {
            val huge = Wanted(widths = HUGE to HUGE, heights = HUGE to HUGE)

            lengths(modifier = Modifier.naturalWidth(), wanted = huge).take(2) shouldBe listOf(LARGEST, LARGEST)
            lengths(modifier = Modifier.naturalHeight(), wanted = huge).drop(2) shouldBe listOf(LARGEST, LARGEST)
        }
    }

    context("an element that is measured") {
        val loose = Constraints(maxWidth = SPACE, maxHeight = SPACE)

        test("takes its natural size within the space it gets") {
            size(modifier = Modifier.naturalWidth(IntrinsicSize.Min), constraints = loose).width shouldBe NARROW
            size(modifier = Modifier.naturalWidth(), constraints = loose).width shouldBe WIDE
            size(modifier = Modifier.naturalHeight(IntrinsicSize.Min), constraints = loose).height shouldBe LOW
            size(modifier = Modifier.naturalHeight(), constraints = loose).height shouldBe TALL
            val small = Constraints(maxWidth = TIGHT, maxHeight = TIGHT)
            size(modifier = Modifier.naturalWidth(), constraints = small).width shouldBe TIGHT
            size(modifier = Modifier.naturalHeight(), constraints = small).height shouldBe TIGHT
        }

        test("keeps a side that is fixed") {
            val fixed = Constraints.fixed(width = SPACE, height = SPACE)

            size(modifier = Modifier.naturalWidth(), constraints = fixed) shouldBe IntSize(SPACE, SPACE)
            size(modifier = Modifier.naturalHeight(), constraints = fixed) shouldBe IntSize(SPACE, SPACE)
        }
    }
})
