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

package com.davils.kiro.ui.ai.transcription

import androidx.compose.runtime.mutableStateListOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.test.v2.runComposeUiTest
import com.davils.kiro.ui.ai.fixture.TAG
import com.davils.kiro.ui.ai.fixture.Themed
import com.davils.kiro.ui.ai.fixture.meterTheme
import com.davils.kiro.ui.ai.fixture.runRecordingComposeUiTest
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.spacing.invoke
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.shouldBe
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds

private const val WELCOME: String = "Welcome to the quarterly review."
private const val AGENDA: String = "First, the numbers of the third quarter."
private const val COUNT: Int = 30
private const val HOUR_AND_MORE: Int = 3_725

private val segments: List<TranscriptSegment> = listOf(
    TranscriptSegment(start = 0.seconds, end = 4.seconds, text = WELCOME, speaker = "Ada"),
    TranscriptSegment(start = 4.seconds, end = 12.seconds, text = AGENDA, speaker = "Grace"),
)

private val long: List<TranscriptSegment> = (0 until COUNT).map { index ->
    TranscriptSegment(start = (index * 2).seconds, end = (index * 2 + 2).seconds, text = "Line $index")
}

@OptIn(ExperimentalTestApi::class)
class TranscriptionTest : FunSpec({
    val light = Theme.light()

    context("styles") {
        test("take their measures and colors from the theme") {
            val style = TranscriptionStyles.Default.resolve(light)

            style.maxHeight shouldBe light.spacing(steps = 80f)
            style.rowHorizontalPadding shouldBe light.sizes.sm.padding
            style.rowVerticalPadding shouldBe light.spacing(steps = 1.5f)
            style.rowGap shouldBe light.sizes.md.gap
            style.timeWidth shouldBe light.spacing(steps = 10f)
            style.activeContainer shouldBe light.colors.accent.soft
            style.timeColor shouldBe light.colors.content.subtle
            style.activeTextColor shouldBe light.colors.content.strong
        }

        test("write the times and name the seeking in the language of the theme") {
            val english = TranscriptionStyles.Default.resolve(light)
            val german = TranscriptionStyles.Default.resolve(meterTheme(tag = "de"))

            english.time(75.seconds) shouldBe "1:15"
            english.time(HOUR_AND_MORE.seconds) shouldBe "1:02:05"
            english.time((-1).seconds) shouldBe "0:00"
            english.seek("0:12") shouldBe "Play from 0:12"
            english.title shouldBe "Transcript"
            german.seek("0:12") shouldBe "Ab 0:12 abspielen"
        }
    }

    context("transcription") {
        test("takes a segment that joins a list it watches") {
            val live = mutableStateListOf(segments.first())
            runComposeUiTest {
                setContent { Themed { Transcription(segments = live, currentTime = 5.seconds, onSeek = {}) } }

                onNodeWithText(WELCOME).assertExists()
                live += segments.last()
                waitForIdle()
                onNode(hasClickAction() and hasText(AGENDA, substring = true)).assertIsSelected()
                live.clear()
                waitForIdle()
                onNodeWithText(WELCOME).assertDoesNotExist()
            }
        }

        test("shows the segments with their times and speakers and marks the current one") {
            runComposeUiTest {
                setContent {
                    Themed { Transcription(segments = segments, currentTime = 5.seconds, onSeek = {}) }
                }

                onNodeWithContentDescription("Transcript").assertExists()
                onNodeWithText("Grace").assertExists()
                onNodeWithText("0:04").assertExists()
                onNode(hasClickAction() and hasText(AGENDA, substring = true)).assertIsSelected()
                onNode(hasClickAction() and hasText(WELCOME, substring = true)).assertIsNotSelected()
            }
        }

        test("asks to seek to a clicked segment") {
            val sought = runRecordingComposeUiTest(initial = Duration.ZERO) { record ->
                setContent {
                    Themed { Transcription(segments = segments, currentTime = Duration.ZERO, onSeek = record) }
                }

                onNodeWithText(AGENDA).performClick()
            }

            sought shouldBe 4.seconds
        }

        test("asks to seek with the keyboard") {
            val sought = runRecordingComposeUiTest(initial = Duration.INFINITE) { record ->
                setContent {
                    Themed { Transcription(segments = segments, currentTime = Duration.ZERO, onSeek = record) }
                }

                val row = onNode(hasClickAction() and hasText(WELCOME, substring = true))
                row.requestFocus()
                row.performKeyInput { pressKey(Key.Enter) }
            }

            sought shouldBe Duration.ZERO
        }

        test("scrolls the current segment into view") {
            runComposeUiTest {
                setContent {
                    Themed { Transcription(segments = long, currentTime = 57.seconds, onSeek = {}) }
                }

                waitForIdle()
                onNodeWithText("Line 28").assertIsDisplayed()
            }
        }

        test("shows a changed color behind the current segment") {
            runComposeUiTest {
                setContent {
                    Themed {
                        Transcription(
                            segments = segments,
                            currentTime = 1.seconds,
                            onSeek = {},
                            modifier = Modifier.testTag(TAG),
                            style = transcriptionStyle().copy(activeContainer = Color.Red),
                        )
                    }
                }

                val image = onNodeWithTag(TAG).captureToImage()
                val pixels = image.toPixelMap()
                val colors = (0 until pixels.width).flatMap { x -> (0 until pixels.height).map { y -> pixels[x, y] } }
                colors shouldContain Color.Red
            }
        }
    }
})
