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

package com.davils.kiro.application.addon.navigation.workspace.area

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.performClick
import com.davils.kiro.application.addon.navigation.bench.ServerRoute
import com.davils.kiro.application.addon.navigation.bench.Themed
import com.davils.kiro.application.addon.navigation.bench.benchUiTest
import com.davils.kiro.application.addon.navigation.bench.waitFor
import com.davils.kiro.application.addon.navigation.workspace.fixture.CLEARED
import com.davils.kiro.application.addon.navigation.workspace.fixture.Messages
import com.davils.kiro.application.addon.navigation.workspace.fixture.StudioWindows
import com.davils.kiro.application.addon.navigation.workspace.fixture.studio
import com.davils.kiro.application.addon.navigation.workspace.fixture.studioKind
import com.davils.kiro.ui.components.docking.layout.DockTarget
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

private const val BAR: String = "bar"
private const val CLEAR: String = "Clear 7"
private const val CONTENT: String = "Messages of 7"
private const val PAGE: String = "Server page 1"

@OptIn(ExperimentalTestApi::class)
private fun popped(view: String, content: String, isRowShown: Boolean, test: ComposeUiTest.() -> Unit) {
    val kind = studioKind { isActionRowShown = isRowShown }
    benchUiTest(navigation = studio(kind), kind = kind) { bench ->
        val workspace = checkNotNull(bench.window.workspace)
        setContent {
            Themed {
                val router = bench.router.windows
                val windows by router.windows.collectAsState()
                Column {
                    Box(Modifier.testTag(BAR)) { windows.forEach { window -> ViewActions(window) } }
                    StudioWindows(bench.router)
                }
            }
        }
        val _ = bench.real { workspace.open(ServerRoute(id = 1)) }
        waitFor(PAGE)
        val target = DockTarget.Window()
        runOnIdle { workspace.change { layout -> layout.move(view = view, target = target) } shouldBe true }
        waitFor(content)
        waitForIdle()
        test()
    }
}

@OptIn(ExperimentalTestApi::class)
class ViewActionsTest : FunSpec({
    context("the actions of a tool window in a window of its own") {
        test("stand where the application puts them, and only there without the row") {
            popped(view = Messages.id, content = CONTENT, isRowShown = false) {
                onAllNodesWithText(CLEAR).assertCountEquals(1)
                onNode(hasText(CLEAR) and hasAnyAncestor(hasTestTag(BAR))).performClick()
                waitFor(CLEARED)
            }
        }

        test("have a row above the tool window as well by default") {
            popped(view = Messages.id, content = CONTENT, isRowShown = true) {
                onAllNodesWithText(CLEAR).assertCountEquals(2)
            }
        }

        test("stay at its head on the stripe") {
            popped(view = "#1", content = PAGE, isRowShown = false) {
                onAllNodesWithText(CLEAR).assertCountEquals(0)
                onNode(hasText(PAGE) and hasAnyAncestor(hasTestTag(BAR))).assertDoesNotExist()
            }
        }
    }
})
