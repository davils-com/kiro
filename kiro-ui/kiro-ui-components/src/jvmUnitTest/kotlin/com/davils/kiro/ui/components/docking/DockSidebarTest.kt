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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.components.docking.fixture.boundsOf
import com.davils.kiro.ui.components.docking.fixture.drag
import com.davils.kiro.ui.components.docking.fixture.icon
import com.davils.kiro.ui.components.docking.fixture.tab
import com.davils.kiro.ui.components.docking.layout.DockEdge
import com.davils.kiro.ui.components.docking.layout.DockLayout
import com.davils.kiro.ui.components.docking.layout.DockRules
import com.davils.kiro.ui.components.docking.style.DockAreaStyles
import com.davils.kiro.ui.components.docking.style.DockSidebarSpan
import com.davils.kiro.ui.components.fixture.TAG
import com.davils.kiro.ui.components.fixture.Themed
import com.davils.kiro.ui.components.fixture.reducedMotion
import com.davils.kiro.ui.components.text.Text
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.floats.shouldBeGreaterThan
import io.kotest.matchers.floats.shouldBeLessThan
import io.kotest.matchers.shouldBe

private const val ALPHA: String = "Alpha"
private const val TOOL: String = "Tool"
private const val LOG: String = "Log"
private const val WIDTH: Float = 200f
private const val HEIGHT: Float = 400f
private const val INSET: Float = 4f

private val tabs: DockLayout = DockLayout.EMPTY.open(ALPHA)
private val tools: DockLayout = tabs
    .settle(view = TOOL, edge = DockEdge.Bottom)
    .settle(view = LOG, edge = DockEdge.Start)

private fun ComposeUiTest.showBeside(initial: DockLayout, span: DockSidebarSpan): () -> DockLayout {
    var layout by mutableStateOf(initial)
    val base = DockAreaStyles.Default.resolve(reducedMotion)
    val style = base.copy(sidebarSpan = span)
    setContent {
        Themed(reducedMotion) {
            Box(modifier = Modifier.size(width = 600.dp, height = HEIGHT.dp)) {
                DockArea(
                    layout = layout,
                    state = rememberDockState(onChange = { change -> layout = change(layout) }),
                    style = remember { style },
                    sidebar = { Box(modifier = Modifier.testTag(TAG).width(WIDTH.dp).fillMaxHeight()) },
                ) { view -> DockItem(title = view) { Text(view) } }
            }
        }
    }
    waitForIdle()
    return { layout }
}

class DockSidebarTest : FunSpec({
    context("the sidebar beside a dock area") {
        test("has the whole height, and every stripe begins beside it") {
            runComposeUiTest {
                val _ = showBeside(initial = tools, span = DockSidebarSpan.Full)
                val sidebar = boundsOf(onNodeWithTag(TAG))
                sidebar.left shouldBe 0f
                sidebar.height shouldBe HEIGHT
                boundsOf(icon(LOG)).left shouldBe WIDTH + INSET
                boundsOf(icon(TOOL)).left shouldBe WIDTH + INSET
                boundsOf(icon(TOOL)).top shouldBeLessThan sidebar.bottom
            }
        }

        test("stands above the lower stripe when the style says so") {
            runComposeUiTest {
                val _ = showBeside(initial = tools, span = DockSidebarSpan.AboveStripe)
                val sidebar = boundsOf(onNodeWithTag(TAG))
                sidebar.left shouldBeGreaterThan boundsOf(icon(LOG)).right
                boundsOf(icon(TOOL)).top shouldBeGreaterThan sidebar.bottom
                boundsOf(icon(TOOL)).left shouldBe INSET
            }
        }

        test("is no place to drop on, but the edge right beside it is") {
            runComposeUiTest {
                val free = tabs.ruled(DockRules(isToolTabbed = true))
                val layout = showBeside(initial = free, span = DockSidebarSpan.Full)
                drag(node = tab(ALPHA), to = Offset(x = INSET, y = HEIGHT / 2))
                layout() shouldBe free
                drag(node = tab(ALPHA), to = Offset(x = WIDTH + INSET, y = HEIGHT / 2))
                val [panel] = layout().panels
                panel.edge shouldBe DockEdge.Start
            }
        }
    }
})
