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

@file:OptIn(ExperimentalWasmJsInterop::class)

package com.davils.kiro.platform.audio.output.internal

import com.davils.kiro.platform.audio.AudioFormat
import com.davils.kiro.platform.audio.output.AudioDevice
import com.davils.kiro.platform.audio.output.AudioLine
import com.davils.kiro.platform.audio.output.AudioOutput
import kotlinx.coroutines.await
import kotlin.js.Promise

internal class WebOutput : AudioOutput {
    override suspend fun devices(): List<AudioDevice> {
        val found = foundDevices().await()
        val lines = "$found".lines().filter(String::isNotEmpty)
        return lines.map { line ->
            val [id, name] = line.split(SEPARATOR, limit = 2)
            AudioDevice(id = id, name = name.ifEmpty { id }, isDefault = id == DEFAULT)
        }
    }

    override suspend fun open(format: AudioFormat, device: AudioDevice?): AudioLine {
        val id = device?.id?.takeIf { id -> id != DEFAULT }.orEmpty()
        val line = WebLine(format = format, line = lineOf(rate = format.sampleRate, channels = format.channels))
        var isReady = false
        try {
            line.start(id)
            isReady = true
        } finally {
            if (!isReady) line.close()
        }
        return line
    }

    private companion object {
        const val SEPARATOR: Char = '\t'
        const val DEFAULT: String = "default"
    }
}

@JsFun(
    """() => {
        const media = globalThis.navigator && globalThis.navigator.mediaDevices;
        if (!media || !media.enumerateDevices) return Promise.resolve("");
        const clean = (text) => text.replace(/[\t\r\n]/g, " ");
        return media.enumerateDevices().then((all) => all
            .filter((device) => device.kind === "audiooutput" && device.deviceId)
            .map((device) => clean(device.deviceId) + "\t" + clean(device.label))
            .join("\n"));
    }""",
)
private external fun foundDevices(): Promise<JsString>

@JsFun(
    """(rate, channels) => ({
        context: new AudioContext({ sampleRate: rate }),
        channels,
        next: 0,
        sources: new Set(),
        isWanted: true,
        asked: performance.now(),
    })""",
)
private external fun lineOf(rate: Int, channels: Int): JsAny
