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
import com.davils.kiro.platform.audio.convert.SampleDepth
import com.davils.kiro.platform.audio.convert.internal.SampleBytes
import com.davils.kiro.platform.audio.decode.internal.latin
import com.davils.kiro.platform.audio.output.AudioLine
import kotlinx.coroutines.await
import kotlinx.coroutines.delay
import kotlin.js.Promise
import kotlin.math.ceil
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds

internal class WebLine(override val format: AudioFormat, private val line: JsAny) : AudioLine {
    private var written = 0L

    override val played: Long
        get() = (written - ceil(waitingOf(line) * format.sampleRate).toLong()).coerceAtLeast(0L)

    override val isHeld: Boolean get() = isHeldBack(line)

    suspend fun start(device: String) {
        val _ = started(line = line, device = device).await<JsAny?>()
    }

    override suspend fun write(samples: FloatArray) {
        while (waitingOf(line) > MOST && !isHeld) delay(PAUSE)
        val bytes = SampleBytes.of(samples = samples, depth = SampleDepth.Float32)
        written += samples.size / format.channels
        play(line = line, latin = bytes.latin(index = 0, size = bytes.size))
    }

    override fun pause() {
        hold(line)
    }

    override fun resume() {
        goOn(line)
    }

    override fun flush() {
        stop(line)
        written = 0L
    }

    override fun close() {
        end(line)
    }

    private companion object {
        const val MOST: Double = 0.4
        val PAUSE: Duration = 10.milliseconds
    }
}

@JsFun(
    """async (line, device) => {
        const context = line.context;
        if (device && !context.setSinkId) throw new Error("This browser plays through its own device only");
        if (device) await context.setSinkId(device);
        line.touch = () => { if (line.isWanted) context.resume().catch(() => {}); };
        ["pointerup", "keydown", "touchend"].forEach((name) => addEventListener(name, line.touch, true));
        const patience = new Promise((resolve) => setTimeout(resolve, 500));
        await Promise.race([context.resume().catch(() => {}), patience]);
        return null;
    }""",
)
private external fun started(line: JsAny, device: String): Promise<JsAny?>

@JsFun(
    """(line) => line.isWanted && line.context.state !== "running" && performance.now() - line.asked > 500""",
)
private external fun isHeldBack(line: JsAny): Boolean

@JsFun("(line) => Math.max(0, line.next - line.context.currentTime)")
private external fun waitingOf(line: JsAny): Double

@JsFun(
    """(line, latin) => {
        const bytes = new Uint8Array(latin.length);
        for (let index = 0; index < bytes.length; index++) bytes[index] = latin.charCodeAt(index);
        const samples = new Float32Array(bytes.buffer);
        const context = line.context;
        const frames = samples.length / line.channels;
        const buffer = context.createBuffer(line.channels, frames, context.sampleRate);
        for (let channel = 0; channel < line.channels; channel++) {
            const target = buffer.getChannelData(channel);
            for (let frame = 0; frame < frames; frame++) target[frame] = samples[frame * line.channels + channel];
        }
        const source = context.createBufferSource();
        source.buffer = buffer;
        source.connect(context.destination);
        source.onended = () => line.sources.delete(source);
        line.next = Math.max(line.next, context.currentTime);
        source.start(line.next);
        line.sources.add(source);
        line.next += frames / context.sampleRate;
    }""",
)
private external fun play(line: JsAny, latin: String)

@JsFun("(line) => { line.isWanted = false; line.context.suspend().catch(() => {}); }")
private external fun hold(line: JsAny)

@JsFun(
    """(line) => {
        if (!line.isWanted) line.asked = performance.now();
        line.isWanted = true;
        line.context.resume().catch(() => {});
    }""",
)
private external fun goOn(line: JsAny)

@JsFun(
    """(line) => {
        line.sources.forEach((source) => { source.onended = null; source.stop(); });
        line.sources.clear();
        line.next = 0;
    }""",
)
private external fun stop(line: JsAny)

@JsFun(
    """(line) => {
        line.isWanted = false;
        ["pointerup", "keydown", "touchend"].forEach((name) => removeEventListener(name, line.touch, true));
        if (line.context.state !== "closed") line.context.close().catch(() => {});
    }""",
)
private external fun end(line: JsAny)
