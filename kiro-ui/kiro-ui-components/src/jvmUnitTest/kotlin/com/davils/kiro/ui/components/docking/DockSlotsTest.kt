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
@file:OptIn(ExperimentalTestApi::class)

package com.davils.kiro.ui.components.docking

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.isRoot
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performMouseInput
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.components.button.Button
import com.davils.kiro.ui.components.docking.fixture.DockHost
import com.davils.kiro.ui.components.docking.fixture.boundsOf
import com.davils.kiro.ui.components.docking.fixture.icon
import com.davils.kiro.ui.components.docking.fixture.tab
import com.davils.kiro.ui.components.docking.layout.DockEdge
import com.davils.kiro.ui.components.docking.layout.DockLayout
import com.davils.kiro.ui.components.docking.layout.DockSplit
import com.davils.kiro.ui.components.docking.style.DockAreaStyles
import com.davils.kiro.ui.components.fixture.TAG
import com.davils.kiro.ui.components.fixture.Themed
import com.davils.kiro.ui.components.fixture.formatsOf
import com.davils.kiro.ui.components.fixture.pixelsOf
import com.davils.kiro.ui.components.fixture.reducedMotion
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.spacing.invoke
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.floats.shouldBeBetween
import io.kotest.matchers.floats.shouldBeGreaterThan
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

private const val ALPHA: String = "Alpha"
private const val BETA: String = "Beta"
private const val TOOL: String = "Tool"
private const val REFRESH: String = "Refresh"
private const val UNREAD: String = "7"
private const val HALF: Float = 50f
private const val DRAG: Float = 100f
private const val NEAR: Float = 1f
private const val SIDE: Float = 200f
private const val INSET: Float = 4f

private val split: DockLayout = DockLayout.EMPTY.open(ALPHA).open(view = BETA, isBeside = true)
private val tools: DockLayout = DockLayout.EMPTY.open(ALPHA).settle(view = TOOL, edge = DockEdge.Bottom)

class DockSlotsTest : FunSpec({
    context("styles") {
        test("take the sizes, the colors and the language from the theme") {
            val light = Theme.light()
            val style = DockAreaStyles.Default.resolve(light)
            val german = DockAreaStyles.Default.resolve(light.copy(formats = formatsOf("de")))

            style.tabs.height shouldBe light.sizes.lg.height
            style.tabs.indicator.color shouldBe light.colors.accent.solid
            style.stripes.container shouldBe light.colors.surface.sunken
            style.drop.rim shouldBe light.spacing(steps = 2f)
            style.texts.closeNamed(ALPHA) shouldBe "Close Alpha"
            german.texts.closeNamed(ALPHA) shouldBe "Alpha schließen"
        }

        test("color the area when they are changed") {
            val base = DockAreaStyles.Default.resolve(reducedMotion)
            val style = base.copy(
                tabs = base.tabs.copy(container = Color.Red),
                stripes = base.stripes.copy(container = Color.Blue),
            )
            runComposeUiTest {
                setContent {
                    Themed(reducedMotion) {
                        Box(modifier = Modifier.testTag(TAG).size(400.dp)) {
                            DockArea(
                                layout = tools,
                                state = rememberDockState(onChange = {}),
                                style = style,
                            ) { view -> DockItem(title = view) { Text(view) } }
                        }
                    }
                }
                waitForIdle()
                val pixels = pixelsOf(TAG)
                pixels[pixels.width - 2, 2] shouldBe Color.Red
                pixels[pixels.width - 2, pixels.height - 2] shouldBe Color.Blue
            }
        }
    }

    context("sizes") {
        test("follow a divider and stay in the layout") {
            val host = DockHost(split)
            runComposeUiTest {
                setContent { Themed(reducedMotion) { host.Main() } }
                waitForIdle()
                val border = boundsOf(tab(BETA)).left
                onNode(isRoot()).performMouseInput {
                    moveTo(Offset(x = border, y = SIDE))
                    press()
                    moveBy(Offset(x = DRAG, y = 0f))
                    release()
                }
                waitForIdle()
                boundsOf(tab(BETA)).left.shouldBeBetween(a = border + DRAG, b = border + DRAG, tolerance = NEAR)
                val root = host.layout.root.shouldBeInstanceOf<DockSplit>()
                root.sizes.first() shouldBeGreaterThan HALF
                host.layout = split
                waitForIdle()
                boundsOf(tab(BETA)).left.shouldBeBetween(a = border, b = border, tolerance = NEAR)
            }
        }

        test("of a tool window stay when it is hidden and shown again") {
            val host = DockHost(tools.toggle(TOOL).resize(edge = DockEdge.Bottom, size = HALF))
            runComposeUiTest {
                setContent { Themed(reducedMotion) { host.Main() } }
                waitForIdle()
                icon(TOOL).performClick()
                waitForIdle()
                icon(TOOL).performClick()
                waitForIdle()
            }

            host.layout.edgeSizes[DockEdge.Bottom] shouldBe HALF
        }
    }

    context("slots") {
        test("show a badge, a letter for a missing icon and the actions of an open tool window") {
            val host = DockHost(tools)
            val refreshed = mutableListOf<String>()
            host.item = { view ->
                DockItem(
                    title = view,
                    badge = UNREAD.takeIf { view == TOOL },
                    actions = { Button(onClick = { refreshed += view }) { Text(REFRESH) } },
                ) { Text("Body of $view") }
            }
            runComposeUiTest {
                setContent { Themed(reducedMotion) { host.Main() } }
                waitForIdle()
                onNodeWithText(text = UNREAD, useUnmergedTree = true).assertExists()
                onNodeWithText(text = "T", useUnmergedTree = true).assertExists()
                onNodeWithText(REFRESH).assertDoesNotExist()
                icon(TOOL).performClick()
                waitForIdle()
                onNodeWithText(REFRESH).performClick()
                onNode(SemanticsMatcher.expectValue(SemanticsProperties.PaneTitle, TOOL)).assertExists()
            }

            refreshed shouldBe listOf(TOOL)
        }

        test("place the sidebar above the lower stripe, which takes the whole width") {
            runComposeUiTest {
                setContent {
                    Themed(reducedMotion) {
                        DockArea(
                            layout = tools,
                            state = rememberDockState(onChange = {}),
                            sidebar = { Box(modifier = Modifier.testTag(TAG).width(SIDE.dp).fillMaxHeight()) },
                        ) { view -> DockItem(title = view) { Text(view) } }
                    }
                }
                waitForIdle()
                val sidebar = boundsOf(onNodeWithTag(TAG))
                boundsOf(tab(ALPHA)).left shouldBe SIDE
                boundsOf(icon(TOOL)).top shouldBeGreaterThan sidebar.bottom
                boundsOf(icon(TOOL)).left shouldBe INSET
            }
        }
    }
})
