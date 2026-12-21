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

package com.davils.kiro.ui.code.commit

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.code.disclosure.DisclosureState
import com.davils.kiro.ui.code.fixture.TAG
import com.davils.kiro.ui.code.fixture.Themed
import com.davils.kiro.ui.code.fixture.cornerOf
import com.davils.kiro.ui.code.fixture.themeOf
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.style.Border
import com.davils.kiro.ui.transfer.clipboard.LocalTransferClipboard
import com.davils.kiro.ui.transfer.testing.TransferClipboardMock
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

private const val HASH: String = "9f2c41e7b3a05d6c8e1f4a7b2c9d0e3f5a6b7c8d"
private const val MESSAGE: String = "fix(terminal): keep the scroll position while reading"
private const val FILES_ROW: String = "Files changed: 3"
private const val FIRST_FILE: String = "terminal/Terminal.kt"

private val files: List<CommitFile> = listOf(
    CommitFile(path = FIRST_FILE, status = CommitFileStatus.Modified, additions = 12, deletions = 4),
    CommitFile(path = "terminal/FollowState.kt", status = CommitFileStatus.Added, additions = 38),
    CommitFile(path = "terminal/Scroll.kt", status = CommitFileStatus.Deleted, deletions = 21),
)

@OptIn(ExperimentalTestApi::class)
class CommitTest : FunSpec({
    val light = Theme.light()
    val styles = CommitStyles.Default

    context("styles") {
        test("derive the card, the type and the colors of the changes from the tokens of the theme") {
            val style = styles.resolve(light)

            style.container shouldBe light.colors.surface.raised
            style.border shouldBe Border(width = light.borders.thin, color = light.colors.stroke.default)
            style.hashStyle.fontFamily shouldBe light.typography.families.mono
            style.addedColor shouldBe light.colors.status.success.content
            style.deletedColor shouldBe light.colors.status.critical.content
            style.timeColor shouldBe light.colors.content.subtle
            style.hashLength.shouldBe(expected = 7)
        }

        test("write their texts in the language of the theme") {
            val english = styles.resolve(light)
            val german = styles.resolve(themeOf("de"))

            english.filesChanged(2) shouldBe "Files changed: 2"
            english.additions(2) shouldBe "+2"
            english.deletions(2) shouldBe "−2"
            english.copyButton.copyLabel shouldBe "Copy commit hash"
            german.filesChanged(2) shouldBe "Geänderte Dateien: 2"
            german.renamedLabel shouldBe "Umbenannt"
        }
    }

    context("commit") {
        test("shows the message, the author, the time and the short hash, and copies the whole hash") {
            val clipboard = TransferClipboardMock()

            runComposeUiTest {
                setContent {
                    Themed {
                        CompositionLocalProvider(LocalTransferClipboard provides clipboard) {
                            Commit(
                                hash = HASH,
                                message = MESSAGE,
                                author = CommitAuthor(name = "Nils Jäkel"),
                                time = "2 hours ago",
                            )
                        }
                    }
                }

                onNodeWithText(MESSAGE).assertExists()
                onNodeWithText("Nils Jäkel").assertExists()
                onNodeWithText("2 hours ago").assertExists()
                onNodeWithText("9f2c41e").assertExists()
                onNodeWithText(FILES_ROW).assertDoesNotExist()
                onNodeWithContentDescription("Copy commit hash").performClick()
                waitForIdle()
            }

            clipboard.content?.text shouldBe HASH
        }

        test("hides the files until their row is pressed and names what happened to each") {
            runComposeUiTest {
                setContent { Themed { Commit(hash = HASH, message = MESSAGE, files = files) } }

                onNodeWithText("+50").assertExists()
                onNodeWithText("−25").assertExists()
                onNodeWithText(FIRST_FILE).assertDoesNotExist()
                onNodeWithText(FILES_ROW).performClick()
                waitForIdle()
                onNodeWithText(FIRST_FILE).assertExists()
                onNodeWithContentDescription("Modified").assertExists()
                onNodeWithContentDescription("Added").assertExists()
                onNodeWithContentDescription("Deleted").assertExists()
                onNodeWithText("+38").assertExists()
                onNodeWithText("−21").assertExists()
                onNodeWithText(FILES_ROW).performClick()
                waitForIdle()
                onNodeWithText(FIRST_FILE).assertDoesNotExist()
            }
        }

        test("follows the state it is given") {
            val state = DisclosureState(isInitiallyExpanded = true)
            val renamed = listOf(CommitFile(path = "Console.kt", status = CommitFileStatus.Renamed))

            runComposeUiTest {
                setContent { Themed { Commit(hash = HASH, message = MESSAGE, files = renamed, filesState = state) } }

                onNodeWithText("Console.kt").assertExists()
                onNodeWithContentDescription("Renamed").assertExists()
                onNodeWithText("Files changed: 1").performClick()
                waitForIdle()
            }

            state.isExpanded shouldBe false
        }

        test("shows a changed style") {
            runComposeUiTest {
                setContent {
                    Themed {
                        val changed = commitStyle().copy(
                            shape = RectangleShape,
                            container = Color.Red,
                            border = Border(width = 0.dp, color = Color.Transparent),
                            hashLength = 4,
                        )
                        Commit(hash = HASH, message = MESSAGE, modifier = Modifier.testTag(TAG), style = changed)
                    }
                }

                cornerOf(TAG) shouldBe Color.Red
                onNodeWithText("9f2c").assertExists()
            }
        }
    }
})
