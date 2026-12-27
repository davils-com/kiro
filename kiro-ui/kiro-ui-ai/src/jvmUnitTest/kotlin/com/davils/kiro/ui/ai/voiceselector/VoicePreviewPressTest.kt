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

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.click
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.performMouseInput
import androidx.compose.ui.test.v2.runComposeUiTest
import com.davils.kiro.ui.ai.fixture.Themed
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

private const val IVY: String = "ivy"
private const val PLAY: String = "Play a sample of Ivy"

@OptIn(ExperimentalTestApi::class)
class VoicePreviewPressTest : FunSpec({
    test("a press on stop does not play the voice again when it ended before the release") {
        val previewed = mutableListOf<String?>()
        runComposeUiTest {
            var playing by mutableStateOf<String?>(IVY)
            setContent {
                Themed {
                    VoiceSelector(
                        open = true,
                        onOpenChange = {},
                        voices = listOf(VoiceOption(id = IVY, label = "Ivy", group = "Warm")),
                        selected = null,
                        onSelect = {},
                        preview = VoicePreview(onPreview = { voice -> previewed += voice }, playing = playing),
                    )
                }
            }

            onNodeWithContentDescription("Stop the sample").performMouseInput {
                moveTo(center)
                press()
            }
            waitForIdle()
            playing = null
            waitForIdle()
            onNodeWithContentDescription(PLAY).performMouseInput { release() }
            waitForIdle()
            previewed shouldBe emptyList()
            onNodeWithContentDescription(PLAY).performMouseInput { click() }
            waitForIdle()
        }

        previewed shouldBe listOf(IVY)
    }
})
