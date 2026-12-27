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

package com.davils.kiro.platform.video.fixture

import com.davils.kiro.platform.audio.decode.AudioDecoders
import com.davils.kiro.platform.video.decode.VideoDecoderFactory
import com.davils.kiro.platform.video.decode.VideoDecoders
import com.davils.kiro.platform.video.frame.VideoFrame
import com.davils.kiro.platform.video.play.VideoPlayer
import com.davils.kiro.platform.video.play.VideoState
import io.kotest.matchers.comparables.shouldBeLessThan
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.testTimeSource
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds

internal val VideoPlayer.now: VideoState get() = state.value

internal val VideoPlayer.picture: VideoFrame get() = checkNotNull(frame.value) { "No picture" }

internal fun Duration.near(other: Duration, slack: Duration = 60.milliseconds) {
    val difference = this - other
    difference.absoluteValue shouldBeLessThan slack
}

@OptIn(ExperimentalCoroutinesApi::class)
internal fun playing(
    film: VideoDecoderFactory?,
    lines: MutableList<FakeLine> = mutableListOf(),
    sounds: AudioDecoders = AudioDecoders(isAskingSystem = false),
    isMissing: () -> Boolean = { false },
    block: suspend TestScope.(VideoPlayer) -> Unit,
) = runTest {
    val decoders = VideoDecoders(factories = listOfNotNull(film), isAskingSystem = false)
    VideoPlayer(
        output = FakeOutput(time = testTimeSource, lines = lines, isMissing = isMissing),
        decoders = decoders,
        sounds = sounds,
        context = StandardTestDispatcher(testScheduler),
        time = testTimeSource,
    ).use { player -> block(player) }
}
