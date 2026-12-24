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

package com.davils.kiro.platform.audio.output.internal.windows

import com.davils.kiro.platform.audio.AudioFormat
import com.davils.kiro.platform.audio.output.AudioLine
import com.davils.kiro.platform.foreign.builtOn
import com.davils.kore.core.annotation.DavilsInternal
import com.davils.kore.core.annotation.DavilsPlatformBinding
import kotlinx.coroutines.delay
import kotlin.concurrent.Volatile
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.seconds
import kotlin.time.TimeSource

@OptIn(DavilsInternal::class)
@DavilsPlatformBinding
internal class WasapiLine(override val format: AudioFormat, device: String?) : AudioLine {
    private val endpoints = Endpoints()

    private val followed: String? = builtOn(endpoints::close) {
        endpoints.takeIf { device == null }?.defaultId
    }

    private val client: WasapiClient = builtOn(endpoints::close) {
        val endpoint = device?.let(endpoints::named) ?: endpoints.default()
        endpoint.use { found -> WasapiClient.open(endpoint = found, format = format) }
    }

    private var isRunning = true
    private var checked = TimeSource.Monotonic.markNow()

    @Volatile
    private var written = 0L

    override val played: Long get() = (written - client.waiting).coerceAtLeast(0L)

    init {
        builtOn(::close) { client.start() }
    }

    override suspend fun write(samples: FloatArray) {
        follow()
        val channels = format.channels
        val frames = samples.size / channels
        var done = 0
        while (done < frames) {
            val count = minOf(a = client.size - client.waiting, b = frames - done)
            if (count == 0) delay(WAIT)
            if (count > 0) {
                client.put(samples = samples, start = done * channels, count = count * channels, frames = count)
            }
            done += count
            written += count
        }
    }

    private fun follow() {
        if (followed == null || checked.elapsedNow() < INTERVAL) return
        checked = TimeSource.Monotonic.markNow()
        check(endpoints.defaultId == followed) { "Windows plays through another device now" }
    }

    override fun pause() {
        if (isRunning) client.stop()
        isRunning = false
    }

    override fun resume() {
        if (!isRunning) client.start()
        isRunning = true
    }

    override fun flush() {
        if (isRunning) client.stop()
        client.reset()
        if (isRunning) client.start()
        written = 0L
    }

    override fun close() {
        client.close()
        endpoints.close()
    }

    private companion object {
        val WAIT: Duration = 5.milliseconds
        val INTERVAL: Duration = 1.seconds
    }
}
