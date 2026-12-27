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

package com.davils.kiro.platform.audio.play.internal

import com.davils.kiro.platform.audio.AudioBlock
import com.davils.kiro.platform.audio.AudioFormat
import com.davils.kiro.platform.audio.output.AudioDevice
import com.davils.kiro.platform.audio.output.AudioLine
import com.davils.kiro.platform.audio.output.AudioOutput
import com.davils.kiro.platform.audio.play.PlayerStatus
import com.davils.kiro.platform.audio.play.SoundSettings
import com.davils.kore.core.failure.isolated
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.concurrent.Volatile
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds

internal class Voice(private val output: AudioOutput, private val settings: StateFlow<SoundSettings>) {
    private val marks = ArrayDeque<Mark>()
    private var device: AudioDevice? = null
    private var line: AudioLine? = null

    @Volatile
    private var tape: Tape? = null

    @Volatile
    private var reached = 0L
    private var chain: SoundChain? = null
    private var written = 0L
    private var nextFrame = 0L
    private var isFinished = false
    private var rests = 0
    private var rate = 0

    private val played: Long
        get() {
            reached = minOf(a = line?.played ?: 0L, b = written)
            return reached
        }

    private val mark: Mark?
        get() {
            val now = played
            while (marks.size > 1 && marks[1].start <= now) {
                val _ = marks.removeFirst()
            }
            return marks.firstOrNull()
        }

    var next: Track? = null
        private set

    val isSilent: Boolean get() = line == null || played >= written

    val isOver: Boolean get() = isSilent || rests >= MOST_RESTS

    val isOpen: Boolean get() = line != null

    val isHeld: Boolean get() = line?.isHeld == true

    val status: PlayerStatus get() = PlayerStatus.Loading.takeIf { isSilent || isHeld } ?: PlayerStatus.Playing

    var isProven: Boolean = false
        private set

    val track: Track? get() = mark?.track

    val position: Duration? get() = mark?.let { found -> timeOf(found.track, found.frameAt(played)) }

    val nextPosition: Duration? get() = next?.let { track -> timeOf(track, nextFrame.toDouble()) }

    val buffered: Duration get() = nextPosition?.takeIf { next == track } ?: lengthOf(track)

    fun heard(frames: Int): AudioBlock? {
        val end = reached
        return tape?.read(end = end, count = frames)
    }

    suspend fun begin(piece: Piece.Start) {
        val format = piece.info.format
        val wanted = AudioFormat(sampleRate = format.sampleRate, channels = STEREO)
        if (written == 0L && wanted.sampleRate > rate) close()
        val open = line ?: output.open(format = wanted, device = device)
        if (line == null) {
            line = open
            rate = wanted.sampleRate
            tape = Tape(open.format)
            chain = SoundChain(open.format)
        }
        chain?.start(piece.info)
        next = Track(index = piece.index, info = piece.info)
        nextFrame = piece.frame
        isFinished = false
    }

    suspend fun say(piece: Piece.Sound) {
        val track = next ?: return
        val sound = chain?.process(samples = piece.samples, info = track.info, settings = settings.value)
        nextFrame = piece.frame + piece.samples.size / track.info.format.channels
        write(track = track, sound = sound ?: return)
    }

    suspend fun end() {
        val track = next ?: return
        write(track = track, sound = chain?.endOfTrack(info = track.info, settings = settings.value) ?: return)
    }

    suspend fun finish() {
        if (isFinished) rest()
        val track = next.takeUnless { isFinished }
        isFinished = true
        if (track != null) write(track = track, sound = chain?.endOfQueue(settings.value) ?: return)
    }

    private fun rest() {
        val last = reached
        rests = (rests + 1).takeIf { played == last && !isHeld } ?: 0
    }

    private suspend fun write(track: Track, sound: FloatArray) {
        val open = line ?: return
        if (sound.isEmpty()) return
        val frames = sound.size / open.format.channels
        val speed = settings.value.speed.toDouble()
        val pace = track.info.format.sampleRate * speed / open.format.sampleRate
        val pending = (chain?.pending ?: 0) * pace / speed
        checkNotNull(withTimeoutOrNull(PATIENCE) { open.write(sound) }) { "The device takes no sound" }
        marks += Mark(start = written, track = track, frame = nextFrame - pending - frames * pace, pace = pace)
        tape?.write(sound)
        written += frames
        isProven = true
    }

    fun move(shift: Int) {
        val moved = marks.map { mark -> mark.moved(shift) }
        marks.clear()
        marks += moved
        next = marks.lastOrNull()?.track ?: next?.moved(shift)
    }

    fun clear() {
        isolated { line?.flush() }.onFailure { drop() }
        tape?.clear()
        chain?.reset()
        marks.clear()
        written = 0L
        next = null
        nextFrame = 0L
        reached = 0L
        isFinished = false
        rests = 0
    }

    fun pause() {
        line?.pause()
    }

    fun resume() {
        rests = 0
        line?.resume()
    }

    fun use(device: AudioDevice?) {
        this.device = device
        close()
    }

    fun close() {
        drop()
        clear()
    }

    private fun drop() {
        val open = line
        line = null
        tape = null
        chain = null
        rate = 0
        isProven = false
        val _ = isolated { open?.close() }
    }

    private fun lengthOf(track: Track?): Duration {
        val info = track?.info
        return info?.length ?: Duration.ZERO
    }

    private fun timeOf(track: Track, frame: Double): Duration {
        val time = (frame / track.info.format.sampleRate).seconds
        return minOf(a = time, b = track.info.length ?: time)
    }

    private companion object {
        const val STEREO: Int = 2
        const val MOST_RESTS: Int = 250
        val PATIENCE: Duration = 5.seconds
    }
}
