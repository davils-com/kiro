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
import com.davils.kiro.platform.audio.output.AudioOutput
import kotlin.time.TimeSource

internal class FakeOutput(private val time: TimeSource) : AudioOutput {
    val lines: MutableList<FakeLine> = mutableListOf()
    var isMissing: Boolean = false
    var isHolding: Boolean = false
    var lack: Error? = null

    val line: FakeLine get() = lines.last()

    override suspend fun devices(): List<AudioDevice> = listOf(AudioDevice(id = "a", name = "A", isDefault = true))

    override suspend fun open(format: AudioFormat, device: AudioDevice?): AudioLine {
        check(!isMissing) { "No device" }
        lack?.let { error -> throw error }
        val line = FakeLine(format = format, device = device, time = time)
        if (isHolding) line.isHeld = true
        lines += line
        return line
    }
}
