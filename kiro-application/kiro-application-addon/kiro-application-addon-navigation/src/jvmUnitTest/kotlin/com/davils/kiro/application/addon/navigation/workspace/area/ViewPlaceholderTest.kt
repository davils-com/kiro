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

import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import com.davils.kiro.application.addon.navigation.bench.Themed
import com.davils.kiro.application.addon.navigation.bench.waitFor
import com.davils.kiro.application.addon.navigation.fixture.Gate
import com.davils.kiro.application.addon.navigation.fixture.MemoryWorkspace
import com.davils.kiro.application.addon.navigation.guard.Denial
import com.davils.kiro.application.addon.navigation.guard.GuardDecision
import com.davils.kiro.application.addon.navigation.route.destination
import com.davils.kiro.application.addon.navigation.workspace.fixture.LockedRoute
import com.davils.kiro.application.addon.navigation.workspace.fixture.WaitingView
import com.davils.kiro.application.addon.navigation.workspace.fixture.studioKind
import com.davils.kiro.application.addon.navigation.workspace.fixture.studioTest
import com.davils.kiro.application.core.controller.NoController
import com.davils.kiro.ui.components.text.Text
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

private const val FAILED: String = "This content crashed"
private const val RELOAD: String = "Reload"
private const val FIRST_PAGE: String = "Server page 1"
private const val LOCKED_PAGE: String = "Locked page"
private const val LOADING: String = "Loading"
private const val PLACE: String = "place"
private const val LOADING_TIME: Long = 1_000L

private val LOCKED: String = listOf(
    "kiro-workspace 1",
    "view #1",
    "link /locked",
    "main",
    "group #1 #1",
).joinToString(separator = "\n")

private val MISSING: String = listOf(
    "kiro-workspace 1",
    "view #1 Weekly%20report",
    "link /plugin/report",
    "view #2",
    "link /servers/1",
    "main",
    "group #1 #1 #2",
).joinToString(separator = "\n")

@OptIn(ExperimentalTestApi::class)
class ViewPlaceholderTest : FunSpec({
    context("a view without pages") {
        test("says that its content is missing under the name it had") {
            studioTest(kind = studioKind(MemoryWorkspace(MISSING))) { scene, _ ->
                waitFor("This content is missing right now")
                scene.tab("Weekly report").assertIsSelected()
                onNodeWithText(RELOAD).assertDoesNotExist()
                scene.tab("Server 1").performClick()
                waitFor(FIRST_PAGE)
            }
        }

        test("turns a spinner while it loads, but not at once") {
            runComposeUiTest {
                mainClock.autoAdvance = false
                setContent {
                    Themed {
                        ViewPlaceholder(
                            view = WaitingView,
                            onReload = {},
                            modifier = Modifier.testTag(PLACE),
                            style = viewPlaceholderStyle(),
                        )
                    }
                }
                onNodeWithTag(PLACE).assertExists()
                onNodeWithContentDescription(LOADING).assertDoesNotExist()
                mainClock.advanceTimeBy(LOADING_TIME)
                onNodeWithContentDescription(LOADING).assertExists()
            }
        }

        test("says that it may not be shown and offers to try again") {
            val gate = Gate(GuardDecision.Deny(Denial("reports.locked")))
            val store = MemoryWorkspace(LOCKED)
            val reports = destination<LockedRoute, NoController>(id = "locked", path = "locked") {
                guard(gate)
                content { _ -> Text(LOCKED_PAGE) }
                decode { LockedRoute }
            }
            studioTest(kind = studioKind(store), more = { destinations(reports) }) { scene, _ ->
                waitFor("This content cannot be opened")
                gate.decision.value = GuardDecision.Allow
                onNodeWithText(RELOAD).performClick()
                waitFor(LOCKED_PAGE)
                scene.groups shouldBe listOf(listOf("#1"))
            }
        }

        test("offers to load what failed, and leaves the others alone") {
            studioTest { scene, _ ->
                scene.open(entry = "Open one", page = FIRST_PAGE)
                scene.press(1)
                runOnIdle { scene.workspace.fail("#1") shouldBe true }
                waitFor(FAILED)
                onNodeWithText("Everything else keeps running.").assertExists()
                onNodeWithText(FIRST_PAGE).assertDoesNotExist()
                onNodeWithText(RELOAD).performClick()
                waitFor("Pressed 0 of 1")
                scene.groups shouldBe listOf(listOf("#1"))
            }
        }
    }
})
