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

package com.davils.kiro.ui.media.videosurface

import androidx.compose.foundation.layout.size
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import com.davils.kiro.platform.video.VideoSize
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.media.fixture.ColorDecoder
import com.davils.kiro.ui.media.fixture.ColorFilm
import com.davils.kiro.ui.media.fixture.Films
import com.davils.kiro.ui.media.fixture.MuteOutput
import com.davils.kiro.ui.media.fixture.TAG
import com.davils.kiro.ui.media.fixture.Themed
import com.davils.kiro.ui.media.playback.rememberVideoPlayback
import com.davils.kiro.ui.media.videoplayer.VideoAction
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import kotlin.time.Duration.Companion.seconds

private const val PATIENCE: Long = 10_000L
private const val LABEL: String = "Harbor"

private fun ImageBitmap.at(x: Float, y: Float): Color {
    val pixels = toPixelMap()
    return pixels[(pixels.width * x).toInt(), (pixels.height * y).toInt()]
}

private val ComposeUiTest.shown: ImageBitmap get() = onNodeWithTag(TAG).captureToImage()

private fun ComposeUiTest.untilShown(x: Float, y: Float, color: Color) {
    waitUntil(timeoutMillis = PATIENCE) { shown.at(x = x, y = y) == color }
}

class VideoSurfaceTest : FunSpec({
    val middle = 0.5f
    val edge = 0.05f

    test("the default style shows the whole video on the media color") {
        val theme = Theme.light()
        val style = VideoSurfaceStyles.Default.resolve(theme)
        style.container shouldBe theme.colors.media
        style.scale shouldBe ContentScale.Fit
    }

    test("the pictures of the player are shown, in the middle and as small as the surface") {
        val film = ColorFilm()
        runComposeUiTest {
            var place by mutableStateOf(0.seconds)
            setContent {
                Themed {
                    val playback = rememberVideoPlayback(
                        source = Films.source,
                        output = MuteOutput,
                        decoders = remember { Films.decoders(film) },
                        sounds = Films.sounds,
                    )
                    LaunchedEffect(place) { playback.onAction(VideoAction.Seek(place)) }
                    VideoSurface(
                        player = playback.player,
                        modifier = Modifier.size(32.dp).testTag(TAG),
                        label = LABEL,
                        style = videoSurfaceStyle().copy(container = Color.Green),
                    )
                }
            }

            untilShown(x = middle, y = middle, color = Color.Red)
            shown.at(x = middle, y = edge) shouldBe Color.Green
            onNodeWithContentDescription(LABEL).assertExists()
            waitUntil(timeoutMillis = PATIENCE) { film.size == VideoSize(width = 32, height = 16) }
            place = ColorDecoder.TURN
            waitForIdle()
            place = ColorDecoder.TURN + 1.seconds
            untilShown(x = middle, y = middle, color = Color.Blue)
        }
    }

    test("the pictures can fill the surface") {
        Films.player(ColorFilm()).use { player ->
            player.load(Films.source)
            runComposeUiTest {
                setContent {
                    Themed {
                        VideoSurface(
                            player = player,
                            modifier = Modifier.size(32.dp).testTag(TAG),
                            style = videoSurfaceStyle().copy(scale = ContentScale.Crop),
                        )
                    }
                }

                untilShown(x = middle, y = edge, color = Color.Red)
                onNodeWithContentDescription(LABEL).assertDoesNotExist()
                player.load(null)
                untilShown(x = middle, y = middle, color = Color.Black)
            }
        }
    }

    test("a still picture is copied, unless it was released") {
        val size = VideoSize(width = 2, height = 2)
        val frame = ColorDecoder.frameOf(size)
        val picture = frame.toImageBitmap().shouldNotBeNull()
        frame.release()
        picture.width shouldBe size.width
        picture.at(x = middle, y = middle) shouldBe Color.Red
        frame.toImageBitmap().shouldBeNull()
    }
})
