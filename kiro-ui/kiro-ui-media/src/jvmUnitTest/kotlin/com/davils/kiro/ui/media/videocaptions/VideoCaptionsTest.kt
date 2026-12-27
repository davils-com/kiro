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

package com.davils.kiro.ui.media.videocaptions

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.davils.kiro.platform.video.caption.Caption
import com.davils.kiro.platform.video.caption.CaptionAlign
import com.davils.kiro.platform.video.caption.CaptionPlace
import com.davils.kiro.platform.video.caption.CaptionSpan
import com.davils.kiro.platform.video.caption.Captions
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.media.fixture.TAG
import com.davils.kiro.ui.media.fixture.Themed
import com.davils.kiro.ui.media.videoplayer.VideoAction
import com.davils.kiro.ui.media.videoplayer.VideoPlayerState
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.comparables.shouldBeGreaterThan
import io.kotest.matchers.comparables.shouldBeGreaterThanOrEqualTo
import io.kotest.matchers.comparables.shouldBeLessThan
import io.kotest.matchers.comparables.shouldBeLessThanOrEqualTo
import io.kotest.matchers.floats.plusOrMinus
import io.kotest.matchers.shouldBe
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Duration.Companion.seconds

private const val FIRST: String = "First"
private const val SECOND: String = "Second"
private const val CORNER: String = "Corner"

private fun captionOf(text: String, place: CaptionPlace = CaptionPlace(), isStyled: Boolean = false): Caption {
    val span = CaptionSpan(text = text, isBold = isStyled, isItalic = isStyled, isUnderlined = isStyled)
    return Caption(start = 1.seconds, end = 5.seconds, spans = listOf(span), place = place)
}

private fun stateAt(seconds: Int): VideoPlayerState {
    val state = VideoPlayerState(duration = 1.minutes)
    state.apply(VideoAction.Seek(seconds.seconds))
    return state
}

private fun ComposeUiTest.placeOf(text: String): Rect = onNodeWithText(text).fetchSemanticsNode().boundsInRoot

private fun ComposeUiTest.imageOf(text: String): ImageBitmap = onNodeWithText(text).captureToImage()

class VideoCaptionsTest : FunSpec({
    val corner = CaptionPlace(top = 0f, start = 0f, align = CaptionAlign.Start)
    val captions = Captions(
        listOf(
            captionOf(text = FIRST, isStyled = true),
            captionOf(SECOND),
            captionOf(text = CORNER, place = corner),
        ),
    )

    test("the default style takes its lengths, colors and sizes from the theme") {
        val theme = Theme.light()
        val style = VideoCaptionsStyles.Default.resolve(theme)
        style.container shouldBe theme.colors.surface.overlay
        style.color shouldBe theme.colors.content.default
        style.text.fontSize shouldBe theme.typography.scale.sm.fontSize
        style.largestTextSize shouldBe theme.typography.scale.xl3.fontSize
        style.gap shouldBe 4.dp
    }

    test("the captions of the moment lie at the bottom, one above the other, or where they want to be") {
        val state = stateAt(2)
        runComposeUiTest {
            setContent { Shown(captions = captions, state = state) }

            val first = placeOf(FIRST)
            val second = placeOf(SECOND)
            first.bottom shouldBeLessThan second.top
            second.bottom shouldBe HEIGHT - PADDING
            second.center.x shouldBe (WIDTH / 2 plusOrMinus 1f)
            placeOf(CORNER).topLeft shouldBe Offset(x = PADDING * 3, y = PADDING)
            state.apply(VideoAction.Seek(5.seconds))
            waitForIdle()
            onNodeWithText(FIRST).assertDoesNotExist()
        }
    }

    listOf(0f, MIDDLE, LOW).forEach { share ->
        test("two captions that want to be at $share of the height are both to be read, in their order") {
            val place = CaptionPlace(top = share)
            val both = Captions(listOf(captionOf(text = FIRST, place = place), captionOf(text = SECOND, place = place)))
            runComposeUiTest {
                setContent { Shown(captions = both, state = stateAt(2)) }

                placeOf(FIRST).bottom shouldBeLessThan placeOf(SECOND).top
                placeOf(FIRST).top shouldBeGreaterThanOrEqualTo PADDING
                placeOf(SECOND).bottom shouldBeLessThanOrEqualTo HEIGHT - PADDING
            }
        }
    }

    test("a caption without a place moves above one that wants to be at the bottom") {
        val place = CaptionPlace(top = LOW)
        val alone = Captions(listOf(captionOf(text = FIRST, place = place)))
        val both = Captions(listOf(captionOf(text = FIRST, place = place), captionOf(SECOND)))
        val tops = listOf(alone, both).map { shown ->
            val found = mutableListOf<Float>()
            runComposeUiTest {
                setContent { Shown(captions = shown, state = stateAt(2)) }
                found += placeOf(FIRST).top
                if (shown == both) placeOf(SECOND).bottom shouldBeLessThan placeOf(FIRST).top
            }
            found.single()
        }
        tops.first() shouldBe tops.last()
    }

    test("two captions beside each other stay on their line") {
        val left = CaptionPlace(top = 0f, start = 0f, align = CaptionAlign.Start)
        val right = CaptionPlace(top = 0f, start = 1f, align = CaptionAlign.End)
        val both = Captions(listOf(captionOf(text = FIRST, place = left), captionOf(text = SECOND, place = right)))
        runComposeUiTest {
            setContent { Shown(captions = both, state = stateAt(2)) }

            placeOf(FIRST).top shouldBe PADDING
            placeOf(SECOND).top shouldBe PADDING
        }
    }

    test("lays out only the beginning of an endless caption, and no half of a letter") {
        val endless = Captions(listOf(captionOf("a".repeat(LETTERS - 1) + "\uD83D\uDE00".repeat(LETTERS))))
        runComposeUiTest {
            setContent { Shown(captions = endless, state = stateAt(2)) }

            onNodeWithText("a".repeat(LETTERS - 1)).assertExists()
        }
    }

    test("the text grows with the video up to the size of the style") {
        val heights = listOf(100.dp, 500.dp, 2_000.dp, 4_000.dp).map { height ->
            val found = mutableListOf<Float>()
            runComposeUiTest {
                setContent { Shown(captions = captions, state = stateAt(2), height = height) }
                found += placeOf(FIRST).height
            }
            found.single()
        }
        val [smallest, larger, largest, limit] = heights
        larger shouldBeGreaterThan smallest
        largest shouldBeGreaterThan larger
        limit shouldBe largest
    }

    test("shows a changed style and another caption through its slot") {
        runComposeUiTest {
            setContent {
                Shown(captions = captions, state = stateAt(2), style = { copy(container = Color.Green) })
            }
            val pixels = imageOf(CORNER).toPixelMap()
            pixels[pixels.width / 2, 1] shouldBe Color.Green
        }
        runComposeUiTest {
            setContent {
                Themed {
                    VideoCaptions(captions = Captions(listOf(captionOf(FIRST))), state = stateAt(1)) { caption ->
                        Box(Modifier.size(8.dp).testTag(TAG + caption.text))
                    }
                }
            }
            onNodeWithTag(TAG + FIRST).assertExists()
            onNodeWithText(FIRST).assertDoesNotExist()
        }
    }
}) {
    private companion object {
        const val WIDTH: Float = 400f
        const val HEIGHT: Float = 200f
        const val PADDING: Float = 4f
        const val MIDDLE: Float = 0.5f
        const val LOW: Float = 0.85f
        const val LETTERS: Int = 2_000

        @Composable
        fun Shown(
            captions: Captions,
            state: VideoPlayerState,
            height: Dp = HEIGHT.dp,
            style: VideoCaptionsStyle.() -> VideoCaptionsStyle = { this },
        ) {
            Themed {
                Box(Modifier.size(width = WIDTH.dp, height = height)) {
                    VideoCaptions(captions = captions, state = state, style = videoCaptionsStyle().style())
                }
            }
        }
    }
}
