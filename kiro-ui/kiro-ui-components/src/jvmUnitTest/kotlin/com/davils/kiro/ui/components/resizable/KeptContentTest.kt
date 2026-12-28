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

package com.davils.kiro.ui.components.resizable

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.performMouseInput
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.components.Orientation
import com.davils.kiro.ui.components.fixture.Themed
import com.davils.kiro.ui.components.fixture.reducedMotion
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.floats.plusOrMinus
import io.kotest.matchers.shouldBe

private const val HALF: Float = 50f
private const val FAR: Float = 1_000f
private const val STOPPED: Float = 12f
private const val NEAR: Float = 0.5f

@OptIn(ExperimentalTestApi::class)
private fun ComposeUiTest.drag(handle: Int, by: Offset) {
    val handles = onAllNodes(SemanticsMatcher.keyIsDefined(SemanticsProperties.Focused))
    handles[handle].performMouseInput {
        moveTo(center)
        press()
        moveBy(by)
        release()
    }
    waitForIdle()
}

@OptIn(ExperimentalTestApi::class)
class KeptContentTest : FunSpec({
    context("a panel that keeps its content") {
        test("stops a handle before the content with a margin that grows with it, in both directions") {
            val state = ResizableState(listOf(HALF, HALF))

            runComposeUiTest {
                setContent {
                    Themed(theme = reducedMotion) {
                        ResizablePanelGroup(state = state, modifier = Modifier.size(width = 401.dp, height = 100.dp)) {
                            panel(isContentKept = true) { Box(modifier = Modifier.size(40.dp)) }
                            panel(isContentKept = true) { Box(modifier = Modifier.size(80.dp)) }
                        }
                    }
                }

                drag(handle = 0, by = Offset(x = -FAR, y = 0f))
                state.sizes.first() shouldBe (STOPPED plusOrMinus NEAR)
                drag(handle = 0, by = Offset(x = FAR, y = 0f))
                state.sizes.last() shouldBe (STOPPED * 2 plusOrMinus NEAR)
            }
        }

        test("counts what a group inside it keeps") {
            val outer = ResizableState(listOf(HALF, HALF))
            val inner = ResizableState(listOf(HALF, HALF))

            runComposeUiTest {
                setContent {
                    Themed(theme = reducedMotion) {
                        ResizablePanelGroup(state = outer, modifier = Modifier.size(width = 401.dp, height = 201.dp)) {
                            panel(isContentKept = true) {
                                ResizablePanelGroup(state = inner, orientation = Orientation.Vertical) {
                                    panel(isContentKept = true) { Box(modifier = Modifier.size(40.dp)) }
                                    panel(isContentKept = true) { Box(modifier = Modifier.size(20.dp)) }
                                }
                            }
                            panel {}
                        }
                    }
                }

                drag(handle = 1, by = Offset(x = -FAR, y = 0f))
                outer.sizes.first() shouldBe (STOPPED plusOrMinus NEAR)
                drag(handle = 0, by = Offset(x = 0f, y = -FAR))
                inner.sizes.first() shouldBe (STOPPED * 2 plusOrMinus NEAR)
            }
        }

        test("is hidden by collapsing alone and opens at once as far as its content needs") {
            val state = ResizableState(listOf(HALF, HALF))

            runComposeUiTest {
                setContent {
                    Themed(theme = reducedMotion) {
                        ResizablePanelGroup(state = state, modifier = Modifier.size(width = 401.dp, height = 100.dp)) {
                            panel(isCollapsible = true, isContentKept = true) { Box(modifier = Modifier.size(40.dp)) }
                            panel {}
                        }
                    }
                }

                waitForIdle()
                state.collapse(0)
                waitForIdle()
                state.sizes.first() shouldBe 0f
                state.resize(handle = 0, delta = 1f)
                state.sizes.first() shouldBe (STOPPED plusOrMinus NEAR)
            }
        }

        test("lets a handle cover the content by default") {
            val state = ResizableState(listOf(HALF, HALF))

            runComposeUiTest {
                setContent {
                    Themed(theme = reducedMotion) {
                        ResizablePanelGroup(state = state, modifier = Modifier.size(width = 401.dp, height = 100.dp)) {
                            panel { Box(modifier = Modifier.size(40.dp)) }
                            panel {}
                        }
                    }
                }

                drag(handle = 0, by = Offset(x = -FAR, y = 0f))
                state.sizes.first() shouldBe 0f
            }
        }
    }
})
