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

package com.davils.kiro.ui.components.tour

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.SnapSpec
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.components.button.Button
import com.davils.kiro.ui.components.button.ButtonSize
import com.davils.kiro.ui.components.button.ButtonStyles
import com.davils.kiro.ui.components.button.ButtonVariant
import com.davils.kiro.ui.components.fixture.TAG
import com.davils.kiro.ui.components.fixture.Themed
import com.davils.kiro.ui.components.fixture.announcing
import com.davils.kiro.ui.components.fixture.findings
import com.davils.kiro.ui.components.fixture.pressChord
import com.davils.kiro.ui.components.fixture.reducedMotion
import com.davils.kiro.ui.components.fixture.runCountingComposeUiTest
import com.davils.kiro.ui.components.primitive.overlay.Side
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.accessibility.Urgency
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
import io.kotest.matchers.types.shouldBeInstanceOf

private const val START: String = "Start the tour"
private const val SEARCH: String = "search"
private const val INBOX: String = "inbox"
private const val HIDDEN: String = "hidden"
private const val SEARCH_TITLE: String = "Search"
private const val INBOX_TITLE: String = "Inbox"
private const val HIDDEN_TITLE: String = "Shortcuts"
private const val NEXT: String = "Next"
private const val BACK: String = "Back"
private const val DONE: String = "Done"
private const val CLOSE: String = "Close tour"
private const val FIRST: String = "Step 1 of 3"
private const val SECOND: String = "Step 2 of 3"
private const val PAGE: String = "page"
private const val ARCHIVE: String = "Archive"
private const val TOTAL: Int = 5
private const val SEARCH_X: Int = 60
private const val SEARCH_Y: Int = 100
private const val INBOX_X: Int = 420
private const val INBOX_Y: Int = 400
private const val SEARCH_TEXT: String = "Find a message by its sender."
private const val STEPS: Int = 3

private val dialog: SemanticsMatcher = SemanticsMatcher.keyIsDefined(SemanticsProperties.IsDialog)

private fun newState(): TourState = TourState(
    listOf(
        TourStep(key = SEARCH, title = SEARCH_TITLE, description = SEARCH_TEXT),
        TourStep(key = INBOX, title = INBOX_TITLE, description = "Read what is new.", side = Side.Top),
        TourStep(key = HIDDEN, title = HIDDEN_TITLE, description = "Press the question mark for all keys."),
    ),
)

@Composable
private fun Page(state: TourState, style: TourStyle = tourStyle(), onPage: () -> Unit = {}) {
    Tour(state = state, modifier = Modifier.testTag(PAGE), style = style) {
        val page = Modifier.size(width = 640.dp, height = 480.dp)
        Box(modifier = page.background(Color.White)) {
            Button(onClick = state::start) { Text(START) }
            Button(onClick = onPage, modifier = Modifier.align(Alignment.TopEnd)) { Text(ARCHIVE) }
            val search = Modifier.offset(x = 40.dp, y = 80.dp).size(width = 120.dp, height = 40.dp)
            Box(modifier = search.tourTarget(state = state, key = SEARCH).background(Color.Green))
            val inbox = Modifier.offset(x = 400.dp, y = 380.dp).size(width = 120.dp, height = 60.dp)
            Box(modifier = inbox.tourTarget(state = state, key = INBOX).background(Color.Green))
        }
    }
}

@OptIn(ExperimentalTestApi::class)
class TourTest : FunSpec({
    context("styles") {
        test("derive the scrim, the cut-out and the panel from the tokens of the theme") {
            val light = Theme.light()
            val style = TourStyles.Default.resolve(light)

            style.scrim shouldBe light.colors.scrim.copy(alpha = light.colors.scrimAlpha)
            style.cutoutPadding shouldBe 6.dp
            style.cutoutRadius shouldBe light.radii.md
            style.cutoutBorder.color shouldBe light.colors.accent.solid
            style.panel.container shouldBe light.colors.surface.overlay
            style.panel.shadow shouldBe light.shadows.lg
            style.panel.padding shouldBe 16.dp
            style.width shouldBe 320.dp
            style.offset shouldBe 12.dp
            style.descriptionColor shouldBe light.colors.content.subtle
            style.next shouldBe ButtonStyles.Default.resolve(light, ButtonVariant.Default, ButtonSize.Sm)
            style.back shouldBe ButtonStyles.Default.resolve(light, ButtonVariant.Outline, ButtonSize.Sm)
        }

        test("name the buttons and the progress in English without a language") {
            val style = TourStyles.Default.resolve(Theme.light())

            style.backLabel shouldBe BACK
            style.nextLabel shouldBe NEXT
            style.finishLabel shouldBe DONE
            style.closeLabel shouldBe CLOSE
            style.progress(2, TOTAL) shouldBe "Step 2 of 5"
        }

        test("let the cut-out jump when the motion is reduced and are equal for equal themes") {
            val reduced = TourStyles.Default.resolve(reducedMotion)

            reduced.cutoutAnimation.shouldBeInstanceOf<SnapSpec<*>>()
            reduced shouldBe TourStyles.Default.resolve(reducedMotion)
        }
    }

    context("tour") {
        test("shows nothing until it starts, then a titled dialog for the first step that takes the focus") {
            val state = newState()

            runComposeUiTest {
                setContent {
                    Themed(theme = reducedMotion) { Page(state = state) }
                }

                onNodeWithText(SEARCH_TITLE).assertDoesNotExist()
                onNodeWithText(START).performClick()
                waitForIdle()
                onNode(dialog).assertExists()
                onNodeWithText(SEARCH_TITLE).assertExists()
                onNodeWithText(SEARCH_TEXT).assertExists()
                onNodeWithText(FIRST).assertExists()
                onNodeWithText(BACK).assertIsNotEnabled()
                onNodeWithText(NEXT).assertIsFocused()
                findings() shouldBe emptyList()
            }
        }

        test("goes on and back with its buttons and ends on the last step") {
            val state = newState()

            runComposeUiTest {
                setContent {
                    Themed(theme = reducedMotion) { Page(state = state) }
                }

                state.start()
                waitForIdle()
                onNodeWithText(NEXT).performClick()
                waitForIdle()
                onNodeWithText(INBOX_TITLE).assertExists()
                onNodeWithText(SECOND).assertExists()
                onNodeWithText(BACK).performClick()
                waitForIdle()
                onNodeWithText(SEARCH_TITLE).assertExists()
                repeat(2) {
                    onNodeWithText(NEXT).performClick()
                    waitForIdle()
                }
                onNodeWithText(HIDDEN_TITLE).assertExists()
                onNodeWithText(DONE).performClick()
                waitForIdle()
                onNode(dialog).assertDoesNotExist()
            }

            state.isOpen shouldBe false
        }

        test("changes the step with the arrow keys, closes on escape and returns the focus") {
            val state = newState()

            runComposeUiTest {
                setContent {
                    Themed(theme = reducedMotion) { Page(state = state) }
                }

                onNodeWithText(START).performClick()
                waitForIdle()
                onNodeWithText(NEXT).pressChord(Key.DirectionRight)
                waitForIdle()
                state.index shouldBe 0
                onNodeWithText(NEXT).performKeyInput { pressKey(Key.DirectionRight) }
                waitForIdle()
                state.index shouldBe 1
                onNodeWithText(INBOX_TITLE).assertExists()
                onNodeWithText(NEXT).performKeyInput { pressKey(Key.DirectionLeft) }
                waitForIdle()
                state.index shouldBe 0
                onNodeWithText(NEXT).performKeyInput { pressKey(Key.Escape) }
                waitForIdle()
                state.isOpen shouldBe false
                onNodeWithText(START).assertIsFocused()
            }
        }

        test("closes with its close button") {
            val state = newState()

            runComposeUiTest {
                setContent {
                    Themed(theme = reducedMotion) { Page(state = state) }
                }

                state.start(index = 1)
                waitForIdle()
                onNodeWithContentDescription(CLOSE).performClick()
                waitForIdle()
                onNode(dialog).assertDoesNotExist()
            }

            state.isOpen shouldBe false
        }

        test("dims the page except for a cut-out around the target, which moves with the step") {
            val state = newState()

            runComposeUiTest {
                setContent {
                    Themed(theme = reducedMotion) { Page(state = state) }
                }

                state.start()
                waitForIdle()
                val page = onNodeWithTag(PAGE)
                val first = page.captureToImage().toPixelMap()
                val search = first[SEARCH_X, SEARCH_Y]
                val inbox = first[INBOX_X, INBOX_Y]

                search shouldBe Color.Green
                inbox shouldNotBe Color.Green
                first[2, first.height - 2] shouldNotBe Color.White
                state.next()
                waitForIdle()
                val second = page.captureToImage().toPixelMap()

                second[INBOX_X, INBOX_Y] shouldBe Color.Green
                second[SEARCH_X, SEARCH_Y] shouldNotBe Color.Green
            }
        }

        test("moves the cut-out with the motion of the theme") {
            val state = newState()

            runComposeUiTest {
                setContent {
                    Themed { Page(state = state) }
                }

                state.start()
                waitForIdle()
                state.next()
                waitForIdle()
                val page = onNodeWithTag(PAGE)
                val pixels = page.captureToImage().toPixelMap()

                pixels[INBOX_X, INBOX_Y] shouldBe Color.Green
            }
        }

        test("opens the panel beside the target and in the center when the target is not on screen") {
            val state = newState()

            runComposeUiTest {
                setContent {
                    Themed(theme = reducedMotion) { Page(state = state) }
                }

                state.start()
                waitForIdle()
                val below = onNode(dialog).getUnclippedBoundsInRoot()
                below.top shouldBe 138.dp
                state.start(index = 1)
                waitForIdle()
                val above = onNode(dialog).getUnclippedBoundsInRoot()
                above.bottom shouldBe 362.dp
                state.start(index = 2)
                waitForIdle()
                val centered = onNode(dialog).getUnclippedBoundsInRoot()
                centered.left shouldBe 160.dp
                centered.right shouldBe 480.dp
                (centered.top + centered.bottom) / 2 shouldBe 240.dp
                val page = onNodeWithTag(PAGE)
                val pixels = page.captureToImage().toPixelMap()
                pixels[SEARCH_X, SEARCH_Y] shouldNotBe Color.Green
            }
        }

        test("keeps the page from being used while it runs") {
            val state = newState()
            val clicks = runCountingComposeUiTest { count ->
                setContent {
                    Themed(theme = reducedMotion) { Page(state = state, onPage = count) }
                }

                onNodeWithText(ARCHIVE).performClick()
                state.start()
                waitForIdle()
                onNodeWithText(ARCHIVE).performClick()
                waitForIdle()
            }

            clicks shouldBe 1
            state.isOpen shouldBe true
        }

        test("says the step and its progress when it changes") {
            val state = newState()

            announcing(content = { Page(state = state) }) { announcer ->
                state.start()
                waitForIdle()
                announcer.announcements shouldContain ("$SEARCH_TITLE. $SEARCH_TEXT" to Urgency.Polite)
                announcer.announcements shouldContain (FIRST to Urgency.Polite)
                state.next()
                waitForIdle()
                announcer.announcements shouldContain ("$INBOX_TITLE. Read what is new." to Urgency.Polite)
                announcer.announcements shouldContain (SECOND to Urgency.Polite)
            }
        }

        test("shows a changed style: the scrim, the width of the panel and the labels") {
            val state = newState()

            runComposeUiTest {
                setContent {
                    Themed(theme = reducedMotion) {
                        val changed = tourStyle().copy(
                            scrim = Color.Red,
                            width = 400.dp,
                            nextLabel = "Continue",
                            progress = { current, total -> "$current/$total" },
                        )
                        Page(state = state, style = changed)
                    }
                }

                state.start()
                waitForIdle()
                val page = onNodeWithTag(PAGE)
                val pixels = page.captureToImage().toPixelMap()
                val panel = onNode(dialog).getUnclippedBoundsInRoot()

                pixels[2, pixels.height - 2] shouldBe Color.Red
                panel.right - panel.left shouldBe 400.dp
                onNodeWithText("Continue").assertExists()
                onNodeWithText("1/$STEPS").assertExists()
            }
        }

        test("takes another panel in its slot and offers its own content for it") {
            val state = newState()

            runComposeUiTest {
                setContent {
                    Themed(theme = reducedMotion) {
                        Tour(
                            state = state,
                            panel = { step ->
                                Text("About ${step.title}")
                                Button(onClick = state::next, modifier = Modifier.testTag(TAG)) { Text("Got it") }
                            },
                        ) { Box(modifier = Modifier.size(width = 640.dp, height = 480.dp)) }
                    }
                }

                state.start()
                waitForIdle()
                onNodeWithText("About $SEARCH_TITLE").assertExists()
                onNodeWithText(NEXT).assertDoesNotExist()
                onNodeWithTag(TAG).performClick()
                waitForIdle()
                onNodeWithText("About $INBOX_TITLE").assertExists()
            }
        }

        test("remembers a state with its steps") {
            runComposeUiTest {
                setContent {
                    Themed(theme = reducedMotion) {
                        val step = TourStep(key = SEARCH, title = SEARCH_TITLE, description = SEARCH_TEXT)
                        val state = rememberTourState(step)
                        Tour(state = state) {
                            Button(onClick = state::start, modifier = Modifier.size(width = 640.dp, height = 480.dp)) {
                                Text(START)
                            }
                        }
                    }
                }

                onNodeWithText(START).performClick()
                waitForIdle()
                onNodeWithText("Step 1 of 1").assertExists()
                onNodeWithText(DONE).assertExists()
            }
        }
    }

    context("target") {
        test("stays when another element took its place before it went") {
            val state = newState()
            var isMoved by mutableStateOf(false)
            runComposeUiTest {
                setContent {
                    Themed(theme = reducedMotion) {
                        Row {
                            val target = Modifier.tourTarget(state = state, key = SEARCH)
                            val place = Modifier.size(50.dp)
                            Box(modifier = place) { if (isMoved) Box(modifier = target.size(20.dp)) }
                            Crossfade(targetState = isMoved, modifier = place) { hasGone ->
                                if (!hasGone) Box(modifier = target.size(10.dp))
                            }
                        }
                    }
                }

                waitForIdle()
                isMoved = true
                waitForIdle()
                state.targets[SEARCH]?.width shouldBe with(density) { 20.dp.toPx() }
            }
        }
    }
})
