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

package com.davils.kiro.platform.audio.fixture

import com.davils.kiro.platform.audio.AudioFormat
import com.davils.kiro.platform.audio.output.AudioDevice
import com.davils.kiro.platform.audio.output.AudioLine
import kotlinx.coroutines.delay
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.DurationUnit
import kotlin.time.TimeMark
import kotlin.time.TimeSource

internal class FakeLine(
    override val format: AudioFormat,
    val device: AudioDevice?,
    private val time: TimeSource,
) : AudioLine {
    private val sound = mutableListOf<FloatArray>()
    private var written = 0L
    private var done = 0L
    private var since: TimeMark? = time.markNow()
    var isLost: Boolean = false
    var isRefusing: Boolean = false
    var lack: Error? = null
    val isRunning: Boolean get() = since != null
    var asked: Int = 0
        private set
    var isClosed: Boolean = false
        private set

    val samples: FloatArray get() = sound.fold(FloatArray(0)) { all, samples -> all + samples }

    override val played: Long
        get() {
            asked++
            confirm()
            val passed = since?.elapsedNow() ?: Duration.ZERO
            val seconds = passed.toDouble(DurationUnit.SECONDS)
            return minOf(a = done + (seconds * format.sampleRate).toLong(), b = written)
        }

    override var isHeld: Boolean = false
        set(value) {
            field = value
            done = played
            since = time.markNow().takeUnless { value }
        }

    override suspend fun write(samples: FloatArray) {
        check(!isRefusing) { "The device takes nothing more" }
        lack?.let { error -> throw error }
        if (played == written) restart()
        while (written - played > format.sampleRate / PARTS) delay(1.milliseconds)
        sound += samples
        written += samples.size / format.channels
    }

    private fun confirm() = check(!isLost) { "The device was taken away" }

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
        since = time.markNow().takeUnless { isHeld }
    }

    override fun flush() {
        confirm()
        sound.clear()
        written = 0L
        done = 0L
        since = since?.let { time.markNow() }
    }

    override fun close() {
        isClosed = true
        lack?.let { error -> throw error }
        since = null
    }

    private companion object {
        const val PARTS: Int = 5
    }
}
