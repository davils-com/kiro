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

package com.davils.kiro.ui.audio.controls

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.isRoot
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.test.v2.runSkikoComposeUiTest
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.audio.AudioPlayerState
import com.davils.kiro.ui.audio.bar.AudioPlayerBar
import com.davils.kiro.ui.audio.fixture.TAG
import com.davils.kiro.ui.audio.fixture.Themed
import com.davils.kiro.ui.audio.fixture.clipOf
import com.davils.kiro.ui.audio.fixture.peaks
import com.davils.kiro.ui.audio.fixture.reducedMotion
import com.davils.kiro.ui.audio.fixture.tracks
import com.davils.kiro.ui.audio.timeline.AudioClip
import com.davils.kiro.ui.audio.waveform.Waveform
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.testing.AccessibilityRule
import com.davils.kiro.ui.core.testing.accessibilityFindingsOf
import io.kotest.core.spec.style.FunSpec
import io.kotest.datatest.withTests
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

private const val ZOOM: Float = 100f
private const val SECOND: Long = 1_000L
private const val WIDE: Float = 2_240f

private val themes: List<Theme> = listOf(Theme.light(), reducedMotion)
private val tagged: Modifier = Modifier.testTag(TAG)

@OptIn(ExperimentalTestApi::class)
private fun ComposeUiTest.shown(): List<Int> {
    val image = onNodeWithTag(TAG).captureToImage()
    val pixels = IntArray(image.width * image.height)
    image.readPixels(pixels)
    return pixels.toList()
}

private val touched: Map<String, @Composable () -> Unit> = mapOf(
    "scrubber" to { AudioScrubber(state = AudioPlayerState(queue = tracks), onAction = {}) },
    "waveform" to { Waveform(peaks = peaks) },
    "clip" to { AudioClip(clip = clipOf(), zoom = ZOOM, onAction = {}) },
)

@OptIn(ExperimentalTestApi::class)
class RestingLookTest : FunSpec({
    context("a finger that is lifted leaves nothing behind") {
        withTests(nameFn = { name -> name }, touched.keys) { name ->
            runComposeUiTest {
                setContent {
                    Themed {
                        val room = tagged.padding(40.dp).size(width = 420.dp, height = 120.dp)
                        Box(modifier = room, contentAlignment = Alignment.Center) { touched.getValue(name)() }
                    }
                }
                val before = shown()
                onNodeWithTag(TAG).performTouchInput { down(center) }
                waitForIdle()
                shown() shouldNotBe before
                onNodeWithTag(TAG).performTouchInput { up() }
                mainClock.advanceTimeBy(SECOND)
                shown() shouldBe before
            }
        }
    }

    context("a title that is too long scrolls, and stands still with reduced motion") {
        withTests(nameFn = { theme -> "reduced: ${theme.motion.isReduced}" }, themes) { theme ->
            runComposeUiTest {
                val long = tracks.first().copy(title = "A title that needs a lot more room than it is given here")
                val state = AudioPlayerState(queue = listOf(long))
                mainClock.autoAdvance = false
                setContent { Themed(theme = theme) { TrackInfo(state = state, modifier = tagged.width(200.dp)) } }
                mainClock.advanceTimeBy(SECOND)
                val before = shown()
                val later = List(size = 6) {
                    mainClock.advanceTimeBy(SECOND)
                    shown()
                }
                later.all { image -> image == before } shouldBe theme.motion.isReduced
            }
        }
    }

    test("a long title and artist are there to the end in the bar with reduced motion, also with a large font") {
        val long = tracks.first().copy(title = "The title of a song", artist = "The Root Bridges")
        val state = AudioPlayerState(queue = listOf(long))
        val density = Density(density = 2f, fontScale = 2f)
        runSkikoComposeUiTest(size = Size(width = WIDE, height = WIDE), density = density) {
            setContent {
                Themed(theme = reducedMotion) { AudioPlayerBar(state = state, onAction = {}, onQueueClick = {}) }
            }
            val roots = onAllNodes(isRoot()).fetchSemanticsNodes()
            val cut = accessibilityFindingsOf(roots).filter { finding -> finding.rule == AccessibilityRule.UncutText }
            cut.map { finding -> "$finding" }.shouldBeEmpty()
        }
    }
})
