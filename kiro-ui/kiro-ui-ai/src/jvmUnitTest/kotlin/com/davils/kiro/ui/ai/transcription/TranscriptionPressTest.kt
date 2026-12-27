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

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.v2.runComposeUiTest
import com.davils.kiro.ui.ai.fixture.Themed
import com.davils.kiro.ui.ai.fixture.centerOf
import com.davils.kiro.ui.ai.fixture.pressAt
import com.davils.kiro.ui.ai.fixture.release
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds

private const val LATE: String = "And now the numbers"

@OptIn(ExperimentalTestApi::class)
class TranscriptionPressTest : FunSpec({
    test("a press does not seek to a segment that was put in front before the release") {
        val sought = mutableListOf<Duration>()
        val late = TranscriptSegment(start = 8.seconds, end = 9.seconds, text = LATE)
        val early = TranscriptSegment(start = 2.seconds, end = 3.seconds, text = "Welcome")
        runComposeUiTest {
            var segments by mutableStateOf(listOf(late))
            setContent {
                Themed {
                    Transcription(
                        segments = segments,
                        currentTime = Duration.ZERO,
                        onSeek = { time -> sought += time },
                    )
                }
            }

            pressAt(centerOf(onNodeWithText(LATE)))
            segments = listOf(early, late)
            release()
        }

        sought.contains(2.seconds) shouldBe false
    }
})
