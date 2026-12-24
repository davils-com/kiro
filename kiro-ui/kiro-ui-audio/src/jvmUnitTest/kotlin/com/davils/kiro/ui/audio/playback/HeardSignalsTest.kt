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

package com.davils.kiro.ui.audio.playback

import androidx.compose.ui.test.v2.runComposeUiTest
import com.davils.kiro.ui.audio.AudioAction
import com.davils.kiro.ui.audio.fixture.HeardSignals
import com.davils.kiro.ui.audio.fixture.Themed
import com.davils.kiro.ui.audio.fixture.rememberHeardSignals
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldHaveSize
import io.kotest.matchers.shouldBe

class HeardSignalsTest : FunSpec({
    test("the visualizers show what is heard, and silence after it") {
        runComposeUiTest {
            val signals = mutableListOf<HeardSignals>()
            mainClock.autoAdvance = false
            setContent {
                Themed {
                    signals += rememberHeardSignals(BANDS)
                }
            }
            val heard = signals.first()
            heard.levels.channels shouldHaveSize 0
            heard.playback.onAction(AudioAction.Play)
            waitUntil(timeoutMillis = PATIENCE) {
                mainClock.advanceTimeByFrame()
                heard.scope.left.size == WINDOW && heard.levels.channels.size == 2
            }
            heard.spectrum.magnitudes.size shouldBe BANDS
            heard.scope.correlation shouldBe 1f
            heard.playback.onAction(AudioAction.Pause)
            waitUntil(timeoutMillis = PATIENCE) {
                mainClock.advanceTimeByFrame()
                heard.levels.channels.isEmpty()
            }
            heard.scope.left.size shouldBe 0
        }
    }

    test("a spectrum without a band is refused") {
        shouldThrow<IllegalArgumentException> {
            runComposeUiTest {
                setContent { Themed { val _ = rememberHeardSignals(0) } }
            }
        }
    }
}) {
    private companion object {
        const val BANDS: Int = 8
        const val WINDOW: Int = 2_048
        const val PATIENCE: Long = 10_000L
    }
}
