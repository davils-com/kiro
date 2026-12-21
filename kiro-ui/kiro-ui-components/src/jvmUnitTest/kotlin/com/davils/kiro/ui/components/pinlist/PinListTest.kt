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

package com.davils.kiro.ui.components.pinlist

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.components.button.ButtonSize
import com.davils.kiro.ui.components.button.ButtonStyles
import com.davils.kiro.ui.components.button.ButtonVariant
import com.davils.kiro.ui.components.fixture.Themed
import com.davils.kiro.ui.components.fixture.announcing
import com.davils.kiro.ui.components.fixture.findings
import com.davils.kiro.ui.components.fixture.formatsOf
import com.davils.kiro.ui.components.fixture.reducedMotion
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.testing.AnnouncerMock
import com.davils.kiro.ui.icons.lucide.Lucide
import com.davils.kiro.ui.icons.lucide.Pin
import com.davils.kiro.ui.icons.lucide.PinOff
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

private const val INBOX: String = "Inbox"
private const val DRAFTS: String = "Drafts"
private const val SENT: String = "Sent"
private const val PINNED: String = "Pinned"
private const val OTHERS: String = "Others"
private const val MARK: String = "mark"
private const val PIN_INBOX: String = "Pin Inbox"
private const val PIN_SENT: String = "Pin Sent"
private const val UNPIN_SENT: String = "Unpin Sent"

@Composable
private fun Folders(log: (Set<String>) -> Unit, enabled: Boolean = true) {
    var pinned by remember { mutableStateOf(emptySet<String>()) }
    PinList(
        pinned = pinned,
        onPinnedChange = { next ->
            pinned = next
            log(next)
        },
        enabled = enabled,
    ) {
        listOf(INBOX, DRAFTS, SENT).forEach { folder -> item(value = folder, label = folder) { Text(text = folder) } }
    }
}

@OptIn(ExperimentalTestApi::class)
private fun ComposeUiTest.topOf(text: String): Dp = onNodeWithText(text).getUnclippedBoundsInRoot().top

@OptIn(ExperimentalTestApi::class)
private fun ComposeUiTest.countOf(tag: String): Int =
    onAllNodesWithTag(testTag = tag, useUnmergedTree = true).fetchSemanticsNodes().size

private fun AnnouncerMock.said(): List<String> = announcements.map { announcement -> announcement.first }

@OptIn(ExperimentalTestApi::class)
class PinListTest : FunSpec({
    val light = Theme.light()
    val style = PinListStyles.Default.resolve(light)

    context("styles") {
        test("take the sizes, the colors, the button and the icons from the theme") {
            style.rowHeight shouldBe light.sizes.lg.height
            style.rowColor shouldBe light.colors.surface.canvas
            style.pinnedColor shouldBe light.colors.fill.soft
            style.rowBorder.color shouldBe light.colors.stroke.default
            style.contentColor shouldBe light.colors.content.strong
            style.labelColor shouldBe light.colors.content.subtle
            style.button shouldBe ButtonStyles.Default.resolve(light, ButtonVariant.Ghost, ButtonSize.IconSm)
            style.pinIcon shouldBe Lucide.Pin
            style.unpinIcon shouldBe Lucide.PinOff
        }

        test("speak the language of the theme") {
            val german = PinListStyles.Default.resolve(light.copy(formats = formatsOf("de")))

            style.pinnedLabel shouldBe PINNED
            style.othersLabel shouldBe OTHERS
            style.pinLabel(SENT) shouldBe PIN_SENT
            style.unpinLabel(SENT) shouldBe UNPIN_SENT
            style.pinnedText(SENT) shouldBe "Sent pinned"
            style.unpinnedText(SENT) shouldBe "Sent unpinned"
            german.pinnedLabel shouldBe "Angeheftet"
            german.pinLabel(SENT) shouldBe "Sent anheften"
        }
    }

    context("pinning") {
        test("moves a pinned row above the others under a label and says so") {
            val changes = mutableListOf<Set<String>>()
            announcing(content = { Folders(log = changes::add) }) { announcer ->
                onNodeWithText(PINNED).assertDoesNotExist()
                onNodeWithText(OTHERS).assertDoesNotExist()
                onNodeWithContentDescription(PIN_SENT).performClick()
                waitForIdle()
                (topOf(PINNED) < topOf(SENT)) shouldBe true
                (topOf(SENT) < topOf(OTHERS)) shouldBe true
                (topOf(OTHERS) < topOf(INBOX)) shouldBe true
                (topOf(INBOX) < topOf(DRAFTS)) shouldBe true
                onNodeWithContentDescription(UNPIN_SENT).performClick()
                waitForIdle()
                onNodeWithText(PINNED).assertDoesNotExist()
                (topOf(DRAFTS) < topOf(SENT)) shouldBe true

                announcer.said() shouldBe listOf("Sent pinned", "Sent unpinned")
                findings() shouldBe emptyList()
            }

            changes shouldBe listOf(setOf(SENT), emptySet())
        }

        test("keeps the keyboard on the button of the row that moved") {
            announcing(content = { Folders(log = {}) }) { _ ->
                onNodeWithContentDescription(PIN_SENT).requestFocus()
                onNodeWithContentDescription(PIN_SENT).performKeyInput { pressKey(Key.Enter) }
                waitForIdle()
                onNodeWithContentDescription(UNPIN_SENT).assertIsFocused()
                (topOf(SENT) < topOf(INBOX)) shouldBe true
                onNodeWithContentDescription(UNPIN_SENT).performKeyInput { pressKey(Key.Spacebar) }
                waitForIdle()
                onNodeWithContentDescription(PIN_SENT).assertIsFocused()
            }
        }

        test("keeps the declared order within the pinned rows and shows no label once every row is pinned") {
            announcing(content = { Folders(log = {}) }) { _ ->
                onNodeWithContentDescription(PIN_SENT).performClick()
                onNodeWithContentDescription(PIN_INBOX).performClick()
                waitForIdle()
                (topOf(INBOX) < topOf(SENT)) shouldBe true
                (topOf(SENT) < topOf(DRAFTS)) shouldBe true
                onNodeWithContentDescription("Pin Drafts").performClick()
                waitForIdle()
                onNodeWithText(PINNED).assertDoesNotExist()
                onNodeWithText(OTHERS).assertDoesNotExist()
            }
        }

        test("leaves a disabled list alone") {
            val changes = mutableListOf<Set<String>>()
            announcing(content = { Folders(log = changes::add, enabled = false) }) { announcer ->
                onNodeWithContentDescription(PIN_INBOX).assertIsNotEnabled()
                onNodeWithContentDescription(PIN_INBOX).performClick()

                announcer.said() shouldBe emptyList()
            }

            changes shouldBe emptyList()
        }
    }

    context("look") {
        test("stacks the rows by the style, names the sections by it and shows the slot of the button") {
            runComposeUiTest {
                setContent {
                    Themed(theme = reducedMotion) {
                        val changed = pinListStyle().copy(
                            rowHeight = 60.dp,
                            gap = 10.dp,
                            pinnedLabel = "Kept",
                            othersLabel = "Rest",
                        )
                        PinList(
                            pinned = setOf(SENT),
                            onPinnedChange = {},
                            style = changed,
                            indicator = { isPinned ->
                                Box(modifier = Modifier.size(8.dp).testTag(MARK + isPinned))
                            },
                        ) {
                            item(value = INBOX, label = INBOX) { Text(text = INBOX) }
                            item(value = DRAFTS, label = DRAFTS) { Text(text = DRAFTS) }
                            item(value = SENT, label = SENT) { Text(text = SENT) }
                        }
                    }
                }

                onNodeWithText("Kept").assertExists()
                onNodeWithText("Rest").assertExists()
                topOf(DRAFTS) - topOf(INBOX) shouldBe 70.dp
                countOf(MARK + true).shouldBe(expected = 1)
                countOf(MARK + false).shouldBe(expected = 2)
            }
        }

        test("glides a pinned row to its place") {
            runComposeUiTest {
                setContent { Themed { Folders(log = {}) } }

                val start = topOf(SENT)
                mainClock.autoAdvance = false
                onNodeWithContentDescription(PIN_SENT).performClick()
                mainClock.advanceTimeByFrame()
                mainClock.advanceTimeByFrame()
                mainClock.advanceTimeByFrame()
                val gliding = topOf(SENT)
                mainClock.autoAdvance = true
                waitForIdle()
                val end = topOf(SENT)

                (gliding < start && gliding > end) shouldBe true
            }
        }
    }
})
