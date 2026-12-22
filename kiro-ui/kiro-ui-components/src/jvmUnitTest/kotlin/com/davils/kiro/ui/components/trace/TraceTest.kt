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

package com.davils.kiro.ui.components.trace

import androidx.compose.foundation.layout.width
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performMouseInput
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.components.fixture.RightToLeft
import com.davils.kiro.ui.components.fixture.TAG
import com.davils.kiro.ui.components.fixture.Themed
import com.davils.kiro.ui.components.fixture.runRecordingComposeUiTest
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.core.Theme
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.ints.shouldBeGreaterThan
import io.kotest.matchers.shouldBe

private const val FAILED: String = "Failed"
private const val SEARCH: String = "Searching the web"
private const val PENDING: Float = 0.9f

@OptIn(ExperimentalTestApi::class)
class TraceTest : FunSpec({
    context("styles") {
        test("are muted text-sm lines that dim pending steps") {
            val light = Theme.light()
            val style = TraceStyles.Default.resolve(light)

            style.color shouldBe light.colors.content.subtle
            style.errorColor shouldBe light.colors.status.critical.content
            style.textStyle.fontSize shouldBe light.typography.scale.sm.fontSize
            style.pendingAlpha shouldBe PENDING
        }
    }

    context("trace") {
        test("shows lines in every state and expands details") {
            var isExpanded by mutableStateOf(false)
            val opened = runRecordingComposeUiTest(initial = "") { record ->
                setContent {
                    Themed {
                        Trace {
                            TraceLine(status = TraceStatus.Running) {
                                TraceTitle(text = SEARCH)
                                TraceDescription(text = "2s")
                            }
                            TraceLine(
                                status = TraceStatus.Error,
                                onClick = { record("error") },
                            ) { TraceTitle(text = FAILED) }
                            TraceLine(status = TraceStatus.Pending) { TraceIcon { Text("•") } }
                            TraceCollapsible(expanded = isExpanded, onExpandedChange = { isExpanded = it }) {
                                TraceCollapsibleTrigger { TraceTitle(text = "Thought for 3s") }
                                TraceCollapsibleContent { Text("Details") }
                            }
                        }
                    }
                }

                onNodeWithText(SEARCH).assertExists()
                onNodeWithText(FAILED).performMouseInput { moveTo(center) }
                onNodeWithText(FAILED).performClick()
                onNodeWithText("Thought for 3s").performClick()
                waitForIdle()
                onNodeWithText("Details").assertExists()
            }

            opened shouldBe "error"
            isExpanded shouldBe true
        }
    }

    context("right to left") {
        test("draws the line of the details at their start") {
            runComposeUiTest {
                setContent {
                    RightToLeft {
                        val style = traceStyle().copy(contentBorder = Color.Red)
                        Trace(modifier = Modifier.width(200.dp).testTag(TAG)) {
                            TraceCollapsible(expanded = true, onExpandedChange = {}) {
                                TraceCollapsibleContent(style = style) { Text(SEARCH) }
                            }
                        }
                    }
                }

                val image = onNodeWithTag(TAG).captureToImage()
                val pixels = image.toPixelMap()
                val middle = pixels.height / 2
                val line = (0 until pixels.width).filter { x -> pixels[x, middle] == Color.Red }
                line.min() shouldBeGreaterThan pixels.width / 2
            }
        }
    }
})
