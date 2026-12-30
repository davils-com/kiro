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

package com.davils.kiro.application.addon.navigation.outlet

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import com.davils.kiro.application.addon.navigation.NavigationBuilder
import com.davils.kiro.application.addon.navigation.bench.Bench
import com.davils.kiro.application.addon.navigation.bench.Drawer
import com.davils.kiro.application.addon.navigation.bench.DrawerRoute
import com.davils.kiro.application.addon.navigation.bench.EDITOR_PAGE
import com.davils.kiro.application.addon.navigation.bench.Editor
import com.davils.kiro.application.addon.navigation.bench.EditorRoute
import com.davils.kiro.application.addon.navigation.bench.HOME_PAGE
import com.davils.kiro.application.addon.navigation.bench.HomeRoute
import com.davils.kiro.application.addon.navigation.bench.PICKER_PAGE
import com.davils.kiro.application.addon.navigation.bench.Picker
import com.davils.kiro.application.addon.navigation.bench.PickerRoute
import com.davils.kiro.application.addon.navigation.bench.ServerPage
import com.davils.kiro.application.addon.navigation.bench.ServerRoute
import com.davils.kiro.application.addon.navigation.bench.Themed
import com.davils.kiro.application.addon.navigation.bench.WAIT
import com.davils.kiro.application.addon.navigation.bench.benchUiTest
import com.davils.kiro.application.addon.navigation.bench.benched
import com.davils.kiro.application.addon.navigation.bench.framesUntil
import com.davils.kiro.application.addon.navigation.bench.isShown
import com.davils.kiro.application.addon.navigation.bench.standardNavigation
import com.davils.kiro.application.addon.navigation.bench.waitFor
import com.davils.kiro.application.addon.navigation.bench.waitForGone
import com.davils.kiro.application.addon.navigation.guard.LeaveDecision
import com.davils.kiro.application.addon.navigation.guard.LeaveReason
import com.davils.kiro.application.addon.navigation.guard.LeaveRequest
import com.davils.kiro.application.addon.navigation.guard.internal.PendingConfirmation
import com.davils.kiro.application.addon.navigation.outlet.internal.dismiss
import com.davils.kiro.application.addon.navigation.route.Presentation
import com.davils.kiro.application.addon.navigation.route.destination
import com.davils.kiro.application.addon.navigation.stack.navigate
import com.davils.kiro.application.addon.navigation.window.WindowCloseResult
import com.davils.kiro.application.core.controller.NoController
import com.davils.kiro.ui.components.button.Button
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.core.Theme
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.comparables.shouldBeGreaterThan
import io.kotest.matchers.comparables.shouldBeLessThan
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.seconds

private const val SLOW: Int = 10

private const val DRAWER_PAGE: String = "Drawer page"

private const val DIALOG: String = "dialog"
private const val DETAILS: String = "Own details"
private const val QUIT: String = "Quit the application?"

private const val CLOSE: String = "Close this window?"

private const val STAY: String = "Stay"

private const val LEAVE: String = "Leave"

private const val PANEL: String = "Apply"

private const val FRAMES: Int = 5

private const val EXIT: Long = 2_000

private const val SECOND: Long = 1_000

private val slowTheme: Theme = Theme.light().let { theme ->
    val durations = theme.motion.durations.copy(short = SLOW.seconds, medium = SLOW.seconds)
    theme.copy(motion = theme.motion.copy(durations = durations))
}

@Composable
private fun Leaving(bench: Bench) {
    Themed(theme = slowTheme) {
        Outlet(pages = bench.pages, style = outletStyle().copy(overlayExit = EXIT.milliseconds))
    }
}

@OptIn(ExperimentalTestApi::class)
private suspend fun ComposeUiTest.playExit(bench: Bench, text: String) {
    waitForIdle()
    mainClock.autoAdvance = false
    val _ = bench.real { pages.back() }
    mainClock.advanceTimeBy(EXIT - SECOND)
    isShown(text) shouldBe true
    mainClock.advanceTimeBy(2 * SECOND)
    isShown(text) shouldBe false
    mainClock.autoAdvance = true
}

@OptIn(ExperimentalTestApi::class)
class OutletTest : FunSpec({
    context("an outlet") {
        test("follows the stack of its page router") {
            benchUiTest { bench ->
                setContent { Themed { Outlet(pages = bench.pages) } }
                onNodeWithText(HOME_PAGE).assertExists()
                val _ = bench.real { pages.navigate(ServerPage, ServerRoute(id = 7)) {} }
                waitFor("Server page 7")
                val _ = bench.real { pages.back() }
                waitFor(HOME_PAGE)
                bench.routes() shouldBe listOf(HomeRoute)
            }
        }

        test("slides a pushed page in from the end and a popped page in from the start") {
            benchUiTest { bench ->
                val slow = Theme.light()
                setContent {
                    Themed(theme = slow) {
                        val style = outletStyle().copy(duration = SLOW.seconds)
                        Outlet(pages = bench.pages, style = style)
                    }
                }
                waitForIdle()
                mainClock.autoAdvance = false
                val _ = bench.real { pages.navigate(ServerPage, ServerRoute(id = 1)) {} }
                framesUntil { isShown("Server page 1") }
                onNodeWithText("Server page 1").getUnclippedBoundsInRoot().left shouldBeGreaterThan 0.dp
                mainClock.advanceTimeBy(SLOW.seconds.inWholeMilliseconds * 2)
                val _ = bench.real { pages.back() }
                framesUntil { isShown(HOME_PAGE) }
                onNodeWithText(HOME_PAGE).getUnclippedBoundsInRoot().left shouldBeLessThan 0.dp
                mainClock.autoAdvance = true
            }
        }

        test("restores the saved state of a page on back and forgets it once the entry closed") {
            benchUiTest { bench ->
                setContent { Themed { Outlet(pages = bench.pages) } }
                onNodeWithText(HOME_PAGE).performClick()
                onNodeWithText("Count 1").assertExists()
                val _ = bench.real { pages.navigate(ServerPage, ServerRoute(id = 2)) {} }
                waitFor("Server page 2")
                val _ = bench.real { pages.back() }
                waitFor("Count 1")
                val _ = bench.real { pages.setStack(listOf(HomeRoute)) }
                waitFor(HOME_PAGE)
            }
        }

        test("shows a dialog destination in a dialog that closes on Escape") {
            benchUiTest { bench ->
                setContent { Themed { Outlet(pages = bench.pages) } }
                val _ = bench.real { pages.navigate(Picker, PickerRoute) {} }
                waitFor(PICKER_PAGE)
                onNodeWithText(HOME_PAGE).assertExists()
                onNodeWithText(PICKER_PAGE).performKeyInput { pressKey(Key.Escape) }
                waitUntil(timeoutMillis = WAIT) { bench.routes() == listOf(HomeRoute) }
                waitForGone(PICKER_PAGE)
            }
        }

        test("shows a sheet destination in a sheet that closes on Escape") {
            benchUiTest { bench ->
                setContent { Themed { Outlet(pages = bench.pages) } }
                val _ = bench.real { pages.navigate(Drawer, DrawerRoute) {} }
                waitFor(DRAWER_PAGE)
                onNodeWithText(DRAWER_PAGE).performKeyInput { pressKey(Key.Escape) }
                waitUntil(timeoutMillis = WAIT) { bench.routes() == listOf(HomeRoute) }
                waitForGone(DRAWER_PAGE)
            }
        }

        test("lets a dialog that left play its exit, for as long as the style says at most") {
            benchUiTest { bench ->
                setContent { Leaving(bench) }
                val _ = bench.real { pages.navigate(Picker, PickerRoute) {} }
                waitFor(PICKER_PAGE)
                playExit(bench = bench, text = PICKER_PAGE)
            }
        }

        test("lets a sheet that left play its exit, for as long as the style says at most") {
            benchUiTest { bench ->
                setContent { Leaving(bench) }
                val _ = bench.real { pages.navigate(Drawer, DrawerRoute) {} }
                waitFor(DRAWER_PAGE)
                playExit(bench = bench, text = DRAWER_PAGE)
            }
        }

        test("gives a dialog that is leaving no key and no click") {
            val clicks = MutableStateFlow(0)
            val panel = destination<PanelRoute, NoController>(id = "panel", path = "panel") {
                content { _ -> Button(onClick = { clicks.value += 1 }) { Text(PANEL) } }
                decode { PanelRoute }
                presentation = Presentation.Dialog
            }
            val navigation: NavigationBuilder.() -> Unit = {
                standardNavigation()
                destinations(panel)
            }
            benchUiTest(navigation = navigation) { bench ->
                setContent { Leaving(bench) }
                val _ = bench.real { pages.navigate(panel, PanelRoute) {} }
                waitFor(PANEL)
                onNodeWithText(PANEL).performClick()
                waitForIdle()
                clicks.value shouldBe 1
                mainClock.autoAdvance = false
                val _ = bench.real { pages.back() }
                repeat(FRAMES) { mainClock.advanceTimeByFrame() }
                onNodeWithText(PANEL).performClick()
                onNodeWithText(PANEL).performKeyInput { pressKey(Key.Enter) }
                repeat(FRAMES) { mainClock.advanceTimeByFrame() }
                clicks.value shouldBe 1
                mainClock.autoAdvance = true
            }
        }

        test("dismisses an overlay below the top together with everything above it") {
            benched { bench ->
                val _ = bench.real { pages.navigate(Drawer, DrawerRoute) {} }
                val _ = bench.real { pages.navigate(Picker, PickerRoute) {} }
                val entries = bench.pages.stack.value.entries
                bench.real { dismiss(pages, entries.first()) } shouldBe null
                bench.real { dismiss(pages, entries[1]) }?.isSuccess shouldBe true
                bench.routes() shouldBe listOf(HomeRoute)
            }
        }

        test("asks before a guarded page leaves and stays when told to") {
            benchUiTest { bench ->
                setContent { Themed { Outlet(pages = bench.pages) } }
                val _ = bench.real { pages.navigate(Editor, EditorRoute) {} }
                waitFor(EDITOR_PAGE)
                val staying = bench.async { pages.back() }
                waitFor("Leave this page?")
                onNodeWithText("Changes that are not saved will be lost.").assertExists()
                onNodeWithText(STAY).performClick()
                staying.await().isSuccess shouldBe false
                bench.routes() shouldBe listOf(HomeRoute, EditorRoute)
                val leaving = bench.async { pages.back() }
                waitFor(LEAVE)
                onNodeWithText(LEAVE).performClick()
                leaving.await().isSuccess shouldBe true
                waitFor(HOME_PAGE)
            }
        }

        test("asks for a guarded page below another one, until the guard is gone") {
            benchUiTest { bench ->
                setContent { Themed { Outlet(pages = bench.pages) } }
                val _ = bench.real { pages.navigate(Editor, EditorRoute) {} }
                waitFor(EDITOR_PAGE)
                val _ = bench.real { pages.navigate(ServerPage, ServerRoute(id = 7)) {} }
                waitForGone(EDITOR_PAGE)
                val closing = bench.async { router.windows.close(window) }
                waitFor(CLOSE)
                onNodeWithText(STAY).performClick()
                closing.await().shouldBeInstanceOf<WindowCloseResult.Refused>()
                val _ = bench.real { pages.back() }
                waitFor(EDITOR_PAGE)
                val entries = bench.pages.stack.value.entries
                val entry = entries.last()
                entry.state.leaveGuards.value.size shouldBe 1
            }
        }

        test("closes only one page when Escape is pressed twice") {
            benched { bench ->
                val _ = bench.real { pages.navigate(ServerPage, ServerRoute(id = 1)) {} }
                val _ = bench.real { pages.navigate(Picker, PickerRoute) {} }
                val entries = bench.pages.stack.value.entries
                val entry = entries.last()
                bench.real {
                    coroutineScope { repeat(2) { launch { val _ = dismiss(pages, entry) } } }
                }
                bench.routes() shouldBe listOf(HomeRoute, ServerRoute(id = 1))
            }
        }

        test("hands the pending question to its leave dialog slot") {
            benchUiTest { bench ->
                setContent {
                    Themed {
                        Outlet(
                            pages = bench.pages,
                            leaveDialog = { request, confirmation ->
                                request?.let { asked -> Text(text = "Asked ${asked.reason}") }
                                if (request != null) confirmation.confirm()
                            },
                        )
                    }
                }
                val _ = bench.real { pages.navigate(Editor, EditorRoute) {} }
                waitFor(EDITOR_PAGE)
                val leaving = bench.async { pages.back() }
                waitFor(HOME_PAGE)
                leaving.await().isSuccess shouldBe true
            }
        }

        test("shows the content of a destination with the controller of its entry") {
            benchUiTest { bench ->
                setContent { Themed { Outlet(pages = bench.pages) } }
                val _ = bench.real { pages.navigate(ServerPage, ServerRoute(id = 7)) {} }
                waitFor("Server page 7")
            }
        }
    }

    context("a leave dialog") {
        test("blocks while a real question is pending, leaves on confirm and stays on cancel") {
            benchUiTest { bench ->
                val confirmation = PendingConfirmation()
                val entries = bench.pages.stack.value.entries
                val entry = entries.last()
                setContent {
                    Themed {
                        val request by confirmation.pending.collectAsState()
                        LeaveDialog(
                            request = request,
                            onLeave = confirmation::confirm,
                            onStay = confirmation::cancel,
                            modifier = Modifier.testTag(DIALOG),
                            description = { _ -> DETAILS },
                            style = leaveDialogStyle(),
                        )
                    }
                }
                val leaving = bench.async { confirmation.ask(LeaveRequest(entry = entry, reason = LeaveReason.Exit)) }
                waitFor(QUIT)
                onNodeWithTag(DIALOG).assertExists()
                onNodeWithText(DETAILS).assertExists()
                leaving.isActive shouldBe true
                onNodeWithText(LEAVE).performClick()
                leaving.await() shouldBe LeaveDecision.Leave
                waitForGone(QUIT)
                val staying = bench.async {
                    confirmation.ask(LeaveRequest(entry = entry, reason = LeaveReason.CloseWindow))
                }
                waitFor(CLOSE)
                staying.isActive shouldBe true
                onNodeWithText(STAY).performClick()
                staying.await() shouldBe LeaveDecision.Stay
                waitForGone(CLOSE)
                confirmation.pending.value shouldBe null
            }
        }
    }

    context("a leave guard and the current entry") {
        test("throw outside an outlet") {
            val guard = shouldThrow<IllegalStateException> { runComposeUiTest { setContent { LeaveGuard() } } }
            guard.message shouldBe "A leave guard needs the entry of an outlet"
            val entry = shouldThrow<IllegalStateException> {
                runComposeUiTest { setContent { val _ = currentEntry() } }
            }
            entry.message shouldBe "There is no entry outside an outlet"
        }
    }
})
