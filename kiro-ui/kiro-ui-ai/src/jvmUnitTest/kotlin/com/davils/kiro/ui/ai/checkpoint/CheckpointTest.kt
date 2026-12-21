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

package com.davils.kiro.ui.ai.checkpoint

import androidx.compose.foundation.layout.padding
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performMouseInput
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.ai.fixture.Themed
import com.davils.kiro.ui.ai.fixture.conversationThemeIn
import com.davils.kiro.ui.ai.fixture.runCountingComposeUiTest
import com.davils.kiro.ui.components.button.ButtonSize
import com.davils.kiro.ui.components.button.ButtonStyles
import com.davils.kiro.ui.components.button.ButtonVariant
import com.davils.kiro.ui.components.separator.SeparatorStyles
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.icons.lucide.Bookmark
import com.davils.kiro.ui.icons.lucide.Lucide
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

private const val RESTORE: String = "Restore checkpoint"
private const val HINT: String = "Go back to the conversation as it was at this point"
private const val ROOM: Int = 60

@OptIn(ExperimentalTestApi::class)
class CheckpointTest : FunSpec({
    context("styles") {
        test("take the bookmark, a small ghost button, the separator and the sizes of the theme") {
            val theme = Theme.light()
            val style = CheckpointStyles.Default.resolve(theme)

            style.icon shouldBe Lucide.Bookmark
            style.iconSize shouldBe theme.sizes.xs.icon
            style.iconColor shouldBe theme.colors.content.subtle
            style.button shouldBe ButtonStyles.Default.resolve(theme, ButtonVariant.Ghost, ButtonSize.Xs)
            style.separator shouldBe SeparatorStyles.Default.resolve(theme)
            style.gap shouldBe theme.sizes.xs.gap
            style.textColor shouldBe theme.colors.content.subtle
            style.textStyle.fontSize shouldBe theme.typography.scale.xs.fontSize
        }

        test("speak English without a language and German in German") {
            val english = CheckpointStyles.Default.resolve(Theme.light())
            val german = CheckpointStyles.Default.resolve(conversationThemeIn("de"))

            english.restoreLabel shouldBe RESTORE
            english.hint shouldBe HINT
            german.restoreLabel shouldBe "Checkpoint wiederherstellen"
        }
    }

    context("checkpoint") {
        test("restores when its button is pressed and shows its label") {
            val restores = runCountingComposeUiTest { count ->
                setContent {
                    Themed { Checkpoint(onRestore = count, label = "Saved at 14:32") }
                }

                onNodeWithText("Saved at 14:32").assertExists()
                onNodeWithText(RESTORE).performClick()
            }

            restores shouldBe 1
        }

        test("does not restore while it is disabled") {
            val restores = runCountingComposeUiTest { count ->
                setContent {
                    Themed { Checkpoint(onRestore = count, enabled = false) }
                }

                onNodeWithText(RESTORE).assertIsNotEnabled()
                onNodeWithText(RESTORE).performClick()
            }

            restores shouldBe 0
        }

        test("says what restoring does while its button is hovered") {
            runComposeUiTest {
                setContent {
                    Themed { Checkpoint(onRestore = {}, modifier = Modifier.padding(ROOM.dp)) }
                }

                onNodeWithText(RESTORE).performMouseInput { moveTo(center) }
                waitForIdle()
                onNodeWithText(HINT).assertExists()
            }
        }

        test("shows a changed style and an icon of its own") {
            runComposeUiTest {
                setContent {
                    Themed {
                        val changed = checkpointStyle().copy(restoreLabel = "Go back here")
                        Checkpoint(onRestore = {}, style = changed) { Text("Pin") }
                    }
                }

                onNodeWithText("Go back here").assertExists()
                onNodeWithText("Pin").assertExists()
                onNodeWithText(RESTORE).assertDoesNotExist()
            }
        }
    }
})
