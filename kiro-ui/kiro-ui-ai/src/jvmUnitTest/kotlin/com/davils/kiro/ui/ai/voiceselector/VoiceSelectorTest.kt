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

package com.davils.kiro.ui.ai.voiceselector

import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.v2.runComposeUiTest
import com.davils.kiro.ui.ai.fixture.Themed
import com.davils.kiro.ui.ai.fixture.conversationThemeIn
import com.davils.kiro.ui.ai.fixture.runRecordingComposeUiTest
import com.davils.kiro.ui.components.badge.BadgeStyles
import com.davils.kiro.ui.components.badge.BadgeVariant
import com.davils.kiro.ui.components.button.ButtonSize
import com.davils.kiro.ui.components.button.ButtonStyles
import com.davils.kiro.ui.components.button.ButtonVariant
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.icons.lucide.Lucide
import com.davils.kiro.ui.icons.lucide.Play
import com.davils.kiro.ui.icons.lucide.Square
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

private val voices: List<VoiceOption> = listOf(
    VoiceOption(id = "ivy", label = "Ivy", group = "English", attributes = listOf("Calm", "British")),
    VoiceOption(id = "otto", label = "Otto", group = "German", description = "Deep and slow"),
)

@OptIn(ExperimentalTestApi::class)
class VoiceSelectorTest : FunSpec({
    context("styles") {
        test("take outlined badges, a ghost preview button and the icons of Lucide") {
            val theme = Theme.light()
            val style = VoiceSelectorStyles.Default.resolve(theme)

            style.attribute shouldBe BadgeStyles.Default.resolve(theme, BadgeVariant.Outline)
            style.preview shouldBe ButtonStyles.Default.resolve(theme, ButtonVariant.Ghost, ButtonSize.IconXs)
            style.playIcon shouldBe Lucide.Play
            style.stopIcon shouldBe Lucide.Square
            style.rowHeight shouldBe theme.sizes.lg.height
        }

        test("speak English without a language and German in German") {
            val english = VoiceSelectorStyles.Default.resolve(Theme.light())
            val german = VoiceSelectorStyles.Default.resolve(conversationThemeIn("de"))

            english.title shouldBe "Choose a voice"
            english.previewLabel("Ivy") shouldBe "Play a sample of Ivy"
            english.results(1) shouldBe "Voices found: 1"
            english.stopLabel shouldBe "Stop the sample"
            german.title shouldBe "Stimme auswählen"
            german.previewLabel("Ivy") shouldBe "Hörprobe von Ivy abspielen"
        }
    }

    context("dialog") {
        test("shows attributes and descriptions, finds a voice by an attribute and picks it with enter") {
            val picked = runRecordingComposeUiTest<VoiceOption?>(initial = null) { record ->
                setContent {
                    Themed {
                        VoiceSelector(
                            open = true,
                            onOpenChange = {},
                            voices = voices,
                            selected = null,
                            onSelect = record,
                        )
                    }
                }

                onNodeWithText("Deep and slow").assertExists()
                onNodeWithText("Calm").assertExists()
                onNodeWithContentDescription("Play a sample of Ivy").assertDoesNotExist()
                val field = onNode(hasSetTextAction())
                field.performTextInput("brit")
                waitForIdle()
                onNodeWithText("Otto").assertDoesNotExist()
                field.performKeyInput { pressKey(Key.Enter) }
                waitForIdle()
            }

            picked shouldBe voices.first()
        }

        test("plays and stops samples and stops the sample when it closes") {
            val played = mutableListOf<String?>()
            runComposeUiTest {
                val playing = mutableStateOf<String?>(null)
                val open = mutableStateOf(true)
                setContent {
                    Themed {
                        VoiceSelector(
                            open = open.value,
                            onOpenChange = { isOpen -> open.value = isOpen },
                            voices = voices,
                            selected = "otto",
                            onSelect = {},
                            preview = VoicePreview(onPreview = { id -> played += id }, playing = playing.value),
                        )
                    }
                }

                onNodeWithContentDescription("Play a sample of Otto").performClick()
                playing.value = "otto"
                waitForIdle()
                onNodeWithContentDescription("Stop the sample").performClick()
                onNode(hasSetTextAction()).performKeyInput { pressKey(Key.Escape) }
                waitForIdle()
            }

            played shouldBe listOf("otto", null, null)
        }
    }
})
