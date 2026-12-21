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

package com.davils.kiro.ui.media.videoplayer

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.style.Border
import com.davils.kiro.ui.media.fixture.TAG
import com.davils.kiro.ui.media.fixture.Themed
import com.davils.kiro.ui.media.fixture.runLoggingComposeUiTest
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Duration.Companion.seconds

private const val VIDEO: String = "Video"
private const val CAPTION: String = "caption"
private const val CONTROLS: String = "controls"
private const val HALF: Float = 0.5f
private const val MINUTE: Float = 60f
private const val HALF_VOLUME: Float = 50f
private const val RED_X: Int = 18
private const val RED_Y: Int = 10

private fun spoken(text: String): SemanticsMatcher =
    SemanticsMatcher.expectValue(key = SemanticsProperties.StateDescription, expectedValue = text)

private val caption: @Composable BoxScope.() -> Unit = { Box(Modifier.testTag(CAPTION)) }

@Composable
private fun Player(state: VideoPlayerState, log: (VideoAction) -> Unit, hasCaptions: Boolean = false) {
    Themed {
        VideoPlayer(
            state = state,
            onAction = { action ->
                state.apply(action)
                log(action)
            },
            modifier = Modifier.size(width = 720.dp, height = 400.dp),
            captions = caption.takeIf { hasCaptions },
        ) { Box(Modifier.fillMaxSize()) }
    }
}

@OptIn(ExperimentalTestApi::class)
class VideoPlayerTest : FunSpec({
    val light = Theme.light()

    test("the default style takes its lengths, colors, icons and texts from the theme") {
        val style = VideoPlayerStyles.Default.resolve(light)

        style.controlsPadding shouldBe 8.dp
        style.volumeWidth shouldBe 80.dp
        style.container shouldBe light.colors.surface.sunken
        style.focusRing shouldBe Border(width = light.borders.thick, color = light.colors.stroke.focus)
        style.seekStep shouldBe 5.seconds
        style.timeText("0:30", "2:00") shouldBe "0:30 of 2:00"
        style.rateText(HALF) shouldBe "0.5×"
        style.clockText(1.minutes) shouldBe "1:00"
    }

    test("starts and pauses with the button, a click on the video and the keyboard") {
        val state = VideoPlayerState(duration = 2.minutes)
        val actions = runLoggingComposeUiTest<VideoAction> { log ->
            setContent { Player(state = state, log = log) }

            onNodeWithContentDescription("Play").performClick()
            onNodeWithContentDescription("Pause").performClick()
            val video = onNodeWithContentDescription(VIDEO)
            video.performClick()
            video.requestFocus()
            video.performKeyInput {
                pressKey(Key.Enter)
                pressKey(Key.DirectionRight)
                pressKey(Key.DirectionLeft)
                pressKey(Key.A)
            }
        }

        actions.joinToString(separator = " ") shouldBe "Play Pause Play Pause Seek(position=5s) Seek(position=0s)"
    }

    test("shows the time and moves through the video with the slider") {
        val state = VideoPlayerState(duration = 2.minutes)
        state.apply(VideoAction.Seek(30.seconds))
        val actions = runLoggingComposeUiTest<VideoAction> { log ->
            setContent { Player(state = state, log = log) }

            onNodeWithText("0:30 of 2:00").assertExists()
            val seek = onNodeWithContentDescription("Seek")
            seek.assert(SemanticsMatcher.keyIsDefined(SemanticsProperties.ProgressBarRangeInfo))
            seek.performSemanticsAction(SemanticsActions.SetProgress) { action -> action(MINUTE) shouldBe true }
            onNodeWithText("1:00 of 2:00").assertExists()
        }

        actions shouldBe listOf(VideoAction.Seek(1.minutes))
    }

    test("mutes the sound and changes the volume") {
        val state = VideoPlayerState(duration = 2.minutes)
        val actions = runLoggingComposeUiTest<VideoAction> { log ->
            setContent { Player(state = state, log = log) }

            onNodeWithContentDescription("Mute").performClick()
            onNodeWithContentDescription("Unmute").assertExists()
            onNodeWithContentDescription("Volume").performSemanticsAction(SemanticsActions.SetProgress) { action ->
                action(HALF_VOLUME) shouldBe true
            }
            onNodeWithContentDescription("Mute").assertExists()
        }

        actions shouldBe listOf(VideoAction.Mute, VideoAction.Volume(HALF))
    }

    test("shows the captions only when there are any and they are switched on") {
        val state = VideoPlayerState(duration = 2.minutes)
        runComposeUiTest {
            setContent { Player(state = state, log = {}, hasCaptions = true) }

            onNodeWithTag(CAPTION, useUnmergedTree = true).assertDoesNotExist()
            onNodeWithContentDescription("Captions").performClick()
            onNodeWithTag(CAPTION, useUnmergedTree = true).assertExists()
        }
        runComposeUiTest {
            setContent { Player(state = VideoPlayerState(duration = 1.minutes), log = {}) }

            onNodeWithContentDescription("Captions").assertDoesNotExist()
        }
    }

    test("chooses a speed from the menu and asks for the full screen") {
        val state = VideoPlayerState(duration = 2.minutes)
        val actions = runLoggingComposeUiTest<VideoAction> { log ->
            setContent { Player(state = state, log = log) }

            val speed = onNodeWithContentDescription("Playback speed")
            speed.assert(spoken("1×"))
            speed.performClick()
            onNodeWithText("1.5×").performClick()
            onNodeWithContentDescription("Playback speed").assert(spoken("1.5×"))
            onNodeWithContentDescription("Full screen").performClick()
            onNodeWithContentDescription("Exit full screen").performClick()
        }

        actions.joinToString(separator = " ") shouldBe "Speed(rate=1.5) Fullscreen Fullscreen"
    }

    test("shows a changed style and replaces the controls and the video through their slots") {
        runComposeUiTest {
            setContent {
                Themed {
                    VideoPlayer(
                        state = VideoPlayerState(duration = 1.minutes),
                        onAction = {},
                        modifier = Modifier.size(width = 320.dp, height = 200.dp).testTag(TAG),
                        style = videoPlayerStyle().copy(
                            container = Color.Blue,
                            border = Border(width = 0.dp, color = Color.Blue),
                        ),
                        controls = { Box(Modifier.size(10.dp).testTag(CONTROLS)) },
                    ) { Box(Modifier.size(20.dp).background(Color.Red)) }
                }
            }

            onNodeWithTag(CONTROLS).assertExists()
            val image = onNodeWithTag(TAG).captureToImage()
            val pixels = image.toPixelMap()
            pixels[pixels.width / 2, pixels.height / 2] shouldBe Color.Blue
            pixels[RED_X, RED_Y] shouldBe Color.Red
        }
    }
})
