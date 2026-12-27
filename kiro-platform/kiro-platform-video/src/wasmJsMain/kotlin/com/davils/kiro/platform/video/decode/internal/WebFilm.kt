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

package com.davils.kiro.platform.video.decode.internal

import com.davils.kiro.platform.audio.play.SoundSettings
import com.davils.kiro.platform.video.Limits
import com.davils.kiro.platform.video.VideoCodec
import com.davils.kiro.platform.video.VideoContainer
import com.davils.kiro.platform.video.VideoFailureReason
import com.davils.kiro.platform.video.VideoInfo
import com.davils.kiro.platform.video.VideoSize
import com.davils.kiro.platform.video.frame.VideoFrame
import com.davils.kiro.platform.video.frame.internal.WebPixels
import kotlinx.coroutines.await
import kotlinx.coroutines.yield
import kotlin.js.Promise
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds
import kotlin.time.DurationUnit

internal class WebFilm private constructor(private val film: JsAny, container: VideoContainer) {
    val info: VideoInfo = VideoInfo(
        container = container,
        codec = VideoCodec.Other,
        size = VideoSize(width = widthOf(film), height = heightOf(film)),
        length = lengthOf(film).takeIf { length -> length.isFinite() }?.seconds,
    )

    var size: VideoSize = info.size.within(CheckedDecoder.LARGEST)
        set(value) {
            field = value
            refresh(film)
        }

    val position: Duration get() = placeOf(film).seconds
    val dropped: Int get() = lostOf(film)
    val isMoving: Boolean get() = isMoving(film)
    val isOver: Boolean get() = isOver(film)
    val isFresh: Boolean get() = isFresh(film)

    fun check() {
        if (isBroken(film)) throw VideoException(VideoFailureReason.Damaged)
    }

    fun picture(): VideoFrame {
        val time = timeOf(film).coerceAtLeast(0.0).seconds
        val data = pictureOf(film = film, width = size.width, height = size.height)
            ?: throw VideoException(VideoFailureReason.Damaged)
        return VideoFrame(size = size, time = time, pixels = WebPixels(data))
    }

    suspend fun seek(position: Duration) {
        val _ = seek(film = film, seconds = position.toDouble(DurationUnit.SECONDS)).await()
        check()
    }

    fun play() {
        play(film)
    }

    fun pause() {
        pause(film)
    }

    fun adjust(settings: SoundSettings) {
        adjust(
            film = film,
            volume = settings.volume.toDouble(),
            isMuted = settings.isMuted,
            speed = settings.speed.toDouble(),
        )
    }

    fun close() {
        close(film)
    }

    companion object {
        private const val PIECE: Int = 1 shl 18
        private const val BYTE: Int = 0xFF
        private val types: Map<VideoContainer, String> = mapOf(
            VideoContainer.Mp4 to "video/mp4",
            VideoContainer.QuickTime to "video/quicktime",
            VideoContainer.Matroska to "video/webm",
            VideoContainer.Ogg to "video/ogg",
        )

        suspend fun open(source: SystemFilm): WebFilm {
            val film = createFilm() ?: throw VideoException(VideoFailureReason.NoCodecs)
            var opened: WebFilm? = null
            try {
                copy(source = source, film = film)
                val isOpen = open(film = film, type = types[source.container].orEmpty()).await()
                if (!isOpen.toBoolean()) throw VideoException(VideoFailureReason.Unsupported)
                opened = WebFilm(film = film, container = source.container)
            } finally {
                if (opened == null) close(film)
            }
            return opened
        }

        private suspend fun copy(source: SystemFilm, film: JsAny) {
            if (source.size > Limits.MEMORY) throw VideoException(VideoFailureReason.TooLarge)
            val bytes = ByteArray(PIECE)
            var place = 0L
            while (place < source.size) {
                val wanted = minOf(a = PIECE.toLong(), b = source.size - place).toInt()
                val count = readable { source.reader.read(at = place, into = bytes, offset = 0, length = wanted) }
                if (count <= 0) throw VideoException(VideoFailureReason.Unreadable)
                val letters = CharArray(count) { index -> (bytes[index].toInt() and BYTE).toChar() }
                add(film = film, latin = letters.concatToString())
                place += count
                yield()
            }
        }
    }
}

@JsFun("""() => (typeof document === "undefined" ? null : { parts: [], isFresh: false, isBroken: false, time: 0 })""")
private external fun createFilm(): JsAny?

@JsFun(
    """(film, latin) => {
        const bytes = new Uint8Array(latin.length);
        for (let index = 0; index < bytes.length; index++) bytes[index] = latin.charCodeAt(index);
        film.parts.push(bytes);
    }""",
)
private external fun add(film: JsAny, latin: String)

@JsFun(
    """(film, type) => new Promise((resolve) => {
        const video = document.createElement("video");
        film.video = video;
        film.url = URL.createObjectURL(new Blob(film.parts, { type }));
        film.parts = [];
        film.canvas = document.createElement("canvas");
        film.context = film.canvas.getContext("2d", { alpha: false, willReadFrequently: true });
        const watch = () => {
            if (film.video !== video) return;
            video.requestVideoFrameCallback((now, frame) => {
                film.isFresh = true;
                film.time = frame.mediaTime;
                watch();
            });
        };
        video.playsInline = true;
        video.preload = "auto";
        video.disableRemotePlayback = true;
        video.onerror = () => { film.isBroken = true; resolve(false); };
        video.onloadeddata = () => {
            film.isFresh = true;
            resolve(video.videoWidth > 0);
        };
        film.isWatched = "requestVideoFrameCallback" in video;
        if (film.isWatched) watch();
        video.src = film.url;
        setTimeout(() => resolve(video.readyState >= 2 && video.videoWidth > 0), 30000);
    })""",
)
private external fun open(film: JsAny, type: String): Promise<JsBoolean>

@JsFun("(film) => film.video.videoWidth")
private external fun widthOf(film: JsAny): Int

@JsFun("(film) => film.video.videoHeight")
private external fun heightOf(film: JsAny): Int

@JsFun("(film) => film.video.duration")
private external fun lengthOf(film: JsAny): Double

@JsFun("(film) => film.video.currentTime")
private external fun placeOf(film: JsAny): Double

@JsFun("(film) => (film.isWatched && !film.video.paused ? film.time : film.video.currentTime)")
private external fun timeOf(film: JsAny): Double

@JsFun("(film) => film.video.getVideoPlaybackQuality?.().droppedVideoFrames ?? 0")
private external fun lostOf(film: JsAny): Int

@JsFun("(film) => !film.video.paused && !film.video.ended && !film.video.seeking && film.video.readyState >= 3")
private external fun isMoving(film: JsAny): Boolean

@JsFun("(film) => film.video.ended")
private external fun isOver(film: JsAny): Boolean

@JsFun("(film) => film.isBroken")
private external fun isBroken(film: JsAny): Boolean

@JsFun(
    """(film) => film.isFresh ||
        (!film.isWatched && !film.video.paused && film.video.currentTime !== film.drawn)""",
)
private external fun isFresh(film: JsAny): Boolean

@JsFun("(film) => { film.isFresh = true; }")
private external fun refresh(film: JsAny)

@JsFun(
    """(film, width, height) => {
        film.isFresh = false;
        film.drawn = film.video.currentTime;
        const canvas = film.canvas;
        if (canvas.width !== width) canvas.width = width;
        if (canvas.height !== height) canvas.height = height;
        try {
            film.context.drawImage(film.video, 0, 0, width, height);
            return film.context.getImageData(0, 0, width, height);
        } catch (error) {
            return null;
        }
    }""",
)
private external fun pictureOf(film: JsAny, width: Int, height: Int): JsAny?

@JsFun(
    """(film, seconds) => new Promise((resolve) => {
        const video = film.video;
        const done = () => {
            clearTimeout(timer);
            video.removeEventListener("seeked", done);
            film.isFresh = true;
            resolve(null);
        };
        const timer = setTimeout(done, 10000);
        video.addEventListener("seeked", done);
        video.currentTime = seconds;
    })""",
)
private external fun seek(film: JsAny, seconds: Double): Promise<JsAny?>

@JsFun(
    """(film) => {
        const video = film.video;
        film.isWanted = true;
        video.play().catch((error) => {
            if (error.name !== "NotAllowedError") return;
            const retry = () => {
                removeEventListener("pointerdown", retry, true);
                removeEventListener("keydown", retry, true);
                if (film.isWanted) video.play().catch(() => {});
            };
            addEventListener("pointerdown", retry, true);
            addEventListener("keydown", retry, true);
        });
    }""",
)
private external fun play(film: JsAny)

@JsFun("(film) => { film.isWanted = false; film.video.pause(); }")
private external fun pause(film: JsAny)

@JsFun(
    """(film, volume, isMuted, speed) => {
        film.video.volume = Math.min(1, Math.max(0, volume));
        film.video.muted = isMuted;
        film.video.playbackRate = speed;
    }""",
)
private external fun adjust(film: JsAny, volume: Double, isMuted: Boolean, speed: Double)

@JsFun(
    """(film) => {
        const video = film.video;
        film.isWanted = false;
        film.video = null;
        film.parts = [];
        if (!video) return;
        video.onerror = null;
        video.pause();
        video.removeAttribute("src");
        video.load();
        URL.revokeObjectURL(film.url);
    }""",
)
private external fun close(film: JsAny)
