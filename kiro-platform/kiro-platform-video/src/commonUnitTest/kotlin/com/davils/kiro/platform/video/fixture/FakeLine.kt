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

import com.davils.kiro.platform.audio.AudioFormat
import com.davils.kiro.platform.audio.output.AudioLine
import kotlinx.coroutines.delay
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.DurationUnit
import kotlin.time.TimeMark
import kotlin.time.TimeSource

internal class FakeLine(override val format: AudioFormat, private val time: TimeSource) : AudioLine {
    private var written = 0L
    private var done = 0L
    private var since: TimeMark? = time.markNow()
    var isClosed: Boolean = false
        private set
    var loud: Long? = null
        private set

    override val played: Long
        get() {
            val passed = since?.elapsedNow() ?: Duration.ZERO
            return minOf(a = done + (passed.toDouble(DurationUnit.SECONDS) * format.sampleRate).toLong(), b = written)
        }

    override suspend fun write(samples: FloatArray) {
        if (played == written) restart()
        while (written - played > format.sampleRate / PARTS) delay(1.milliseconds)
        val first = samples.indexOfFirst { sample -> sample > QUIET }
        loud = loud ?: (written + first / format.channels).takeIf { first >= 0 }
        written += samples.size / format.channels
    }

    private fun restart() {
        done = written
        since = since?.let { time.markNow() }
    }

    override fun pause() {
        done = played
        since = null
    }

    override fun resume() {
        done = played
        since = time.markNow()
    }

    override fun flush() {
        written = 0L
        done = 0L
        loud = null
        since = since?.let { time.markNow() }
    }

    override fun close() {
        isClosed = true
    }

    private companion object {
        const val PARTS: Int = 5
        const val QUIET: Float = 0.1f
    }
}
