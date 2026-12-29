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

package com.davils.kiro.ui.components.scrollarea

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.MouseInjectionScope
import androidx.compose.ui.test.ScrollWheel
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performMouseInput
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.width
import com.davils.kiro.ui.components.fixture.TAG
import com.davils.kiro.ui.components.fixture.Themed
import com.davils.kiro.ui.components.fixture.reducedMotion
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.ints.shouldBeGreaterThan
import io.kotest.matchers.shouldBe

private const val NOTCHES: Float = 5f
private const val FAR: Float = 40f
private const val TURNS: Int = 24
private const val PAST: Float = 90f
private const val CONTENT: String = "content"
private val PAGE = 200.dp
private val INNER = 100.dp
private val LONG = 400.dp
private val SHORT = 50.dp

@OptIn(ExperimentalTestApi::class)
private fun pageAfterWheel(content: Dp, isContained: Boolean, notches: Float = NOTCHES): Pair<Int, Int> {
    val page = ScrollState(0)
    val inner = ScrollState(0)
    runComposeUiTest {
        setContent {
            Themed(theme = reducedMotion) {
                ScrollArea(modifier = Modifier.size(PAGE), verticalState = page) {
                    Column {
                        ScrollArea(
                            modifier = Modifier.size(INNER).testTag(TAG),
                            verticalState = inner,
                            style = scrollAreaStyle().copy(isContained = isContained),
                        ) { Box(modifier = Modifier.fillMaxWidth().height(content)) }
                        Box(modifier = Modifier.size(width = SHORT, height = LONG))
                    }
                }
            }
        }
        repeat(TURNS) {
            onNodeWithTag(TAG).performMouseInput {
                moveTo(center)
                scroll(delta = notches, scrollWheel = ScrollWheel.Vertical)
            }
            waitForIdle()
        }
    }
    return page.value to inner.value
}

@OptIn(ExperimentalTestApi::class)
private fun pageAfterTurning(direction: ScrollDirection, at: MouseInjectionScope.() -> Offset): Int {
    val page = ScrollState(0)
    runComposeUiTest {
        setContent {
            Themed(theme = reducedMotion) {
                ScrollArea(modifier = Modifier.size(PAGE), verticalState = page) {
                    Column {
                        ScrollArea(modifier = Modifier.size(INNER).testTag(TAG), direction = direction) {
                            Box(modifier = Modifier.size(LONG))
                        }
                        Box(modifier = Modifier.size(width = SHORT, height = LONG))
                    }
                }
            }
        }
        repeat(TURNS) {
            onNodeWithTag(TAG).performMouseInput {
                moveTo(at())
                scroll(delta = NOTCHES, scrollWheel = ScrollWheel.Vertical)
            }
            waitForIdle()
        }
    }
    return page.value
}

@OptIn(ExperimentalTestApi::class)
private fun contentWidth(content: Dp, isOverlaid: Boolean): Dp {
    var width = 0.dp
    runComposeUiTest {
        setContent {
            Themed(theme = reducedMotion) {
                ScrollArea(
                    modifier = Modifier.size(INNER),
                    style = scrollAreaStyle().copy(isOverlaid = isOverlaid),
                ) { Box(modifier = Modifier.fillMaxWidth().height(content).testTag(CONTENT)) }
            }
        }
        waitForIdle()
        width = onNodeWithTag(CONTENT).getUnclippedBoundsInRoot().width
    }
    return width
}

class ScrollContainmentTest : FunSpec({
    context("the wheel at the end of an area") {
        test("leaves the page behind it alone") {
            val [page, inner] = pageAfterWheel(content = LONG, isContained = true)

            page shouldBe 0
            inner shouldBeGreaterThan 0
        }

        test("keeps what is left of a turn that reaches the end") {
            val [page, _] = pageAfterWheel(content = LONG, isContained = true, notches = FAR)

            page shouldBe 0
        }

        test("leaves the page alone over the scrollbar and in an area that scrolls sideways") {
            pageAfterTurning(ScrollDirection.Vertical) { Offset(x = right - 2f, y = centerY) } shouldBe 0
            pageAfterTurning(ScrollDirection.Horizontal) { center } shouldBe 0
        }

        test("lets the application scroll to something that lies past the end") {
            val inner = ScrollState(0)
            val requester = BringIntoViewRequester()
            val arrivals = mutableListOf<Int>()
            var isAsked by mutableStateOf(false)
            runComposeUiTest {
                setContent {
                    Themed(theme = reducedMotion) {
                        ScrollArea(modifier = Modifier.size(INNER), verticalState = inner) {
                            Column {
                                Box(modifier = Modifier.fillMaxWidth().height(LONG))
                                Box(modifier = Modifier.size(SHORT).bringIntoViewRequester(requester))
                            }
                        }
                        LaunchedEffect(isAsked) {
                            if (isAsked) {
                                requester.bringIntoView(Rect(left = 0f, top = 0f, right = 1f, bottom = PAST))
                                arrivals += inner.value
                            }
                        }
                    }
                }
                waitForIdle()
                isAsked = true
                waitForIdle()
            }

            arrivals shouldBe listOf(inner.maxValue)
        }

        test("moves the page when the area is not contained") {
            val [page, inner] = pageAfterWheel(content = LONG, isContained = false)

            page shouldBeGreaterThan 0
            inner shouldBeGreaterThan 0
        }

        test("moves the page when the area has nothing to scroll") {
            val [page, inner] = pageAfterWheel(content = SHORT, isContained = true)

            page shouldBeGreaterThan 0
            inner shouldBe 0
        }
    }

    context("a scrollbar that lies over the content") {
        test("moves nothing when it appears") {
            contentWidth(content = SHORT, isOverlaid = true) shouldBe INNER
            contentWidth(content = LONG, isOverlaid = true) shouldBe INNER
        }

        test("takes its own space by default") {
            (contentWidth(content = LONG, isOverlaid = false) < INNER) shouldBe true
        }
    }
})
