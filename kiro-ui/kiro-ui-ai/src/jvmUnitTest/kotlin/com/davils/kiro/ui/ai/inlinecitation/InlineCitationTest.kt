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

package com.davils.kiro.ui.ai.inlinecitation

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.toMutableStateList
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.performMouseInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.test.withKeyDown
import androidx.compose.ui.unit.LayoutDirection
import com.davils.kiro.ui.ai.fixture.TAG
import com.davils.kiro.ui.ai.fixture.Themed
import com.davils.kiro.ui.ai.fixture.reasoningTheme
import com.davils.kiro.ui.ai.fixture.runRecordingComposeUiTest
import com.davils.kiro.ui.ai.sources.Source
import com.davils.kiro.ui.components.tooltip.TooltipStyles
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.accessibility.Announcer
import com.davils.kiro.ui.core.accessibility.LocalAnnouncer
import com.davils.kiro.ui.core.spacing.invoke
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

private const val FIRST: String = "Coroutines guide"
private const val SECOND: String = "Flow reference"
private const val THIRD: String = "Structured concurrency"
private const val PILL: String = "kotlinlang.org +2"
private const val OTHERS: Int = 2
private const val COUNT: Int = 3
private const val FAR: Float = 4000f
private const val NEXT: String = "Next source"
private const val PREVIOUS: String = "Previous source"
private val sources: List<Source> = listOf(
    Source(title = FIRST, address = "https://www.kotlinlang.org/docs/coroutines", description = "The basics"),
    Source(title = SECOND, address = "https://kotlinlang.org/api/flow", quote = "A cold stream"),
    Source(title = THIRD, address = "https://elizarov.medium.com/structured"),
)

@OptIn(ExperimentalTestApi::class)
class InlineCitationTest : FunSpec({
    val light = Theme.light()

    context("styles") {
        test("take their pill from the fills and the spacing and their card from the tooltip of the theme") {
            val style = InlineCitationStyles.Default.resolve(light)

            style.pillColor shouldBe light.colors.fill.soft
            style.pillHoverColor shouldBe light.colors.fill.hover
            style.pillPressedColor shouldBe light.colors.fill.pressed
            style.pillHorizontalPadding shouldBe light.spacing(steps = 2f)
            style.cardGap shouldBe light.spacing(steps = 1.5f)
            style.pagerIconSize shouldBe light.sizes.sm.icon
            style.tooltip shouldBe TooltipStyles.Default.resolve(light)
        }

        test("count and name in the language of the theme") {
            val style = InlineCitationStyles.Default.resolve(light)
            val german = InlineCitationStyles.Default.resolve(reasoningTheme(tag = "de"))

            style.more(OTHERS) shouldBe "+2"
            style.page(1, COUNT) shouldBe "1 of 3"
            style.label(OTHERS, COUNT, SECOND) shouldBe "Source 2 of 3: $SECOND"
            german.page(1, COUNT) shouldBe "1 von 3"
            german.nextLabel shouldBe "Nächste Quelle"
            style.nextLabel shouldBe NEXT
        }
    }

    context("citation") {
        test("counts the sources that are left when the shown one goes from a list it watches") {
            val live = sources.toMutableStateList()
            val said = runRecordingComposeUiTest(initial = "") { record ->
                setContent {
                    Themed {
                        CompositionLocalProvider(LocalAnnouncer provides Announcer { text, _ -> record(text) }) {
                            InlineCitation(sources = live, onSourceClick = {})
                        }
                    }
                }

                onNodeWithText(PILL).requestFocus()
                onNodeWithText(PILL).performKeyInput { pressKey(Key.DirectionLeft) }
                waitForIdle()
                live.removeAt(live.lastIndex)
                waitForIdle()
            }

            said shouldBe "Source 1 of 2: $FIRST"
        }

        test("names the site of the first source and the number of the others") {
            runComposeUiTest {
                setContent {
                    Themed {
                        InlineCitation(sources = sources)
                        InlineCitation(sources = sources.take(1), modifier = Modifier.testTag(TAG))
                        InlineCitation(sources = emptyList())
                    }
                }

                onNodeWithText(PILL).assertExists()
                onNodeWithTag(TAG, useUnmergedTree = true).assertExists()
                onNodeWithText("kotlinlang.org").assertExists()
            }
        }

        test("pages with the arrow keys, says the shown source and hands it over when pressed") {
            val picked = mutableListOf<Source>()
            val said = runRecordingComposeUiTest(initial = "") { record ->
                setContent {
                    Themed {
                        CompositionLocalProvider(LocalAnnouncer provides Announcer { text, _ -> record(text) }) {
                            InlineCitation(sources = sources, onSourceClick = { source -> picked += source })
                        }
                    }
                }

                val pill = onNodeWithText(PILL)
                pill.requestFocus()
                pill.performKeyInput {
                    pressKey(Key.DirectionLeft)
                    pressKey(Key.DirectionLeft)
                    pressKey(Key.DirectionRight)
                    pressKey(Key.DirectionLeft)
                }
                waitForIdle()
                pill.performClick()
                waitForIdle()
            }

            said shouldBe "Source 2 of 3: $SECOND"
            picked shouldBe listOf(sources[1])
        }

        test("turns the arrow keys round from right to left and shows the card on hover") {
            val picked = mutableListOf<Source>()
            runComposeUiTest {
                setContent {
                    Themed {
                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                            InlineCitation(sources = sources, onSourceClick = { source -> picked += source })
                        }
                    }
                }

                val pill = onNodeWithText(PILL)
                pill.requestFocus()
                pill.performKeyInput { pressKey(Key.DirectionLeft) }
                pill.performMouseInput { moveTo(center) }
                waitForIdle()
                onNodeWithText(SECOND).assertExists()
                onNodeWithText("A cold stream").assertExists()
                onNodeWithText("2 of 3").assertExists()
                pill.performMouseInput { moveTo(Offset(x = -FAR, y = -FAR)) }
                waitForIdle()
                pill.performClick()
            }

            picked shouldBe listOf(sources[1])
        }

        test("leaves arrow keys with a modifier to others") {
            val said = runRecordingComposeUiTest(initial = "") { record ->
                setContent {
                    Themed {
                        CompositionLocalProvider(LocalAnnouncer provides Announcer { text, _ -> record(text) }) {
                            InlineCitation(sources = sources)
                        }
                    }
                }

                val pill = onNodeWithText(PILL)
                pill.requestFocus()
                pill.performKeyInput { withKeyDown(Key.AltLeft) { pressKey(Key.DirectionRight) } }
                waitForIdle()
            }

            said shouldBe "Source 1 of 3: $FIRST"
        }

        test("pages with the buttons of the card") {
            runComposeUiTest {
                setContent {
                    Themed {
                        InlineCitation(sources = sources)
                    }
                }

                onNodeWithText(PILL).performMouseInput { moveTo(center) }
                waitForIdle()
                onNodeWithText(FIRST).assertExists()
                onNodeWithText("The basics").assertExists()
                onNodeWithContentDescription(NEXT).performClick()
                waitForIdle()
                onNodeWithText(SECOND).assertExists()
                onNodeWithContentDescription(PREVIOUS).performClick()
                onNodeWithContentDescription(PREVIOUS).performClick()
                waitForIdle()
                onNodeWithText(THIRD).assertExists()
            }
        }
    }
})
