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
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.audio.AudioPlayerState
import com.davils.kiro.ui.audio.Track
import com.davils.kiro.ui.audio.fixture.Themed
import com.davils.kiro.ui.audio.fixture.clipOf
import com.davils.kiro.ui.audio.fixture.lanesOf
import com.davils.kiro.ui.audio.fixture.tracks
import com.davils.kiro.ui.audio.full.AudioPlayerFull
import com.davils.kiro.ui.audio.timeline.AudioClip
import com.davils.kiro.ui.audio.timeline.ClipTrack
import com.davils.kiro.ui.audio.timeline.TimelineState
import com.davils.kiro.ui.audio.timeline.TrackLane
import io.kotest.core.spec.style.FunSpec
import io.kotest.datatest.withTests
import io.kotest.matchers.shouldBe

private const val ZOOM: Float = 100f
private val long: String = "a".repeat(10_000)
private val beginning: String = "a".repeat(2_000)
private val track: Track = tracks.first().copy(title = long, artist = long)
private val lane: TrackLane = lanesOf().first()
private val state: AudioPlayerState get() = AudioPlayerState(queue = listOf(track))

private val named: Map<String, @Composable () -> Unit> = mapOf(
    "track information" to { TrackInfo(state = state) },
    "cover" to { AudioCover(track = track, isPlaying = true) },
    "queue" to { AudioPlayerFull(state = state, onAction = {}, isQueueInitiallyShown = true) },
    "clip" to { AudioClip(clip = clipOf().copy(name = long), zoom = ZOOM, onAction = {}) },
    "lane" to { ClipTrack(lane = lane.copy(name = long), state = TimelineState(listOf(lane)), onAction = {}) },
)

private fun textsOf(node: SemanticsNode): List<String> {
    val texts = node.config.getOrNull(SemanticsProperties.Text).orEmpty()
    val descriptions = node.config.getOrNull(SemanticsProperties.ContentDescription).orEmpty()
    return texts.map { text -> text.text } + descriptions
}

@OptIn(ExperimentalTestApi::class)
class LongNameTest : FunSpec({
    context("a long name shows its beginning") {
        withTests(nameFn = { name -> name }, named.keys) { name ->
            runComposeUiTest {
                setContent {
                    Themed { Box(modifier = Modifier.size(width = 900.dp, height = 600.dp)) { named.getValue(name)() } }
                }
                val every = SemanticsMatcher("every node") { true }
                val nodes = onAllNodes(matcher = every, useUnmergedTree = true).fetchSemanticsNodes()
                val names = nodes.flatMap(::textsOf).filter { text -> text.startsWith("aa") }
                names.toSet() shouldBe setOf(beginning)
            }
        }
    }
})
