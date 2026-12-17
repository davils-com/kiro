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

package com.davils.kiro.ui.audio.bar

import androidx.compose.foundation.layout.Box
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertHeightIsEqualTo
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.audio.AudioAction
import com.davils.kiro.ui.audio.AudioPlayerState
import com.davils.kiro.ui.audio.fixture.TAG
import com.davils.kiro.ui.audio.fixture.Themed
import com.davils.kiro.ui.audio.fixture.reducedMotion
import com.davils.kiro.ui.audio.fixture.runRecordingComposeUiTest
import com.davils.kiro.ui.audio.fixture.tracks
import com.davils.kiro.ui.core.Theme
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

private const val COVER: String = "cover"

@OptIn(ExperimentalTestApi::class)
class AudioPlayerBarTest : FunSpec({
    test("plays, pauses and opens the queue in both themes") {
        listOf(reducedMotion, Theme.dark()).forEach { theme ->
            val state = AudioPlayerState(queue = tracks)
            state.apply(AudioAction.Play)

            val isQueueOpened = runRecordingComposeUiTest(initial = false) { record ->
                setContent {
                    Themed(theme = theme) {
                        AudioPlayerBar(state = state, onAction = state::apply, onQueueClick = { record(true) })
                    }
                }
                onAllNodesWithContentDescription("Queue")[0].performClick()
                onAllNodesWithContentDescription("Pause")[0].performClick()
                waitForIdle()
            }

            isQueueOpened shouldBe true
            state.isPlaying shouldBe false
        }
    }

    test("shows a changed style") {
        val state = AudioPlayerState(queue = tracks)

        runComposeUiTest {
            setContent {
                Themed {
                    val style = audioPlayerBarStyle().copy(height = 120.dp)
                    AudioPlayerBar(state = state, onAction = {}, modifier = Modifier.testTag(TAG), style = style)
                }
            }
            onNodeWithTag(TAG).assertHeightIsEqualTo(120.dp)
        }
    }

    test("follows an override of the theme") {
        val state = AudioPlayerState(queue = tracks)
        val theme = reducedMotion.copy(
            components = reducedMotion.components.with(AudioPlayerBarStyleKey) { _, styles ->
                AudioPlayerBarStyles { theme -> styles.resolve(theme).copy(height = 96.dp) }
            },
        )

        runComposeUiTest {
            setContent {
                Themed(theme = theme) { AudioPlayerBar(state = state, onAction = {}, modifier = Modifier.testTag(TAG)) }
            }
            onNodeWithTag(TAG).assertHeightIsEqualTo(96.dp)
        }
    }

    test("replaces the cover through its slot") {
        val state = AudioPlayerState(queue = tracks)

        runComposeUiTest {
            setContent {
                Themed {
                    AudioPlayerBar(state = state, onAction = {}, cover = { modifier -> Box(modifier.testTag(COVER)) })
                }
            }
            onNodeWithTag(COVER).assertHeightIsEqualTo(audioPlayerBarStyleOf().coverSize)
        }
    }
})

private fun audioPlayerBarStyleOf(): AudioPlayerBarStyle = AudioPlayerBarStyles.Default.resolve(reducedMotion)
