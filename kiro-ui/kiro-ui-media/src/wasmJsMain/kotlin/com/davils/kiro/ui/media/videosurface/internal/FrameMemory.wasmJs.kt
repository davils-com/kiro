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

@file:OptIn(ExperimentalWasmJsInterop::class, InternalSkikoApi::class)

package com.davils.kiro.ui.media.videosurface.internal

import com.davils.kiro.platform.video.VideoSize
import com.davils.kiro.platform.video.frame.VideoFrame
import com.davils.kiro.platform.video.frame.WebPicture
import kotlinx.coroutines.await
import org.jetbrains.skia.ColorType
import org.jetbrains.skia.Data
import org.jetbrains.skia.impl.use
import org.jetbrains.skiko.InternalSkikoApi
import org.jetbrains.skiko.wasm.awaitSkiko

internal actual suspend fun imageOf(frame: VideoFrame): FrameImage? {
    val engine = awaitSkiko.await()
    return frame.draw { surface ->
        val drawn = (surface as? WebPicture)?.let { picture -> drawn(picture, frame.size, engine) }
        val stored = (surface as? ByteArray)?.let { bytes -> stored(bytes = bytes, size = frame.size) }
        checkNotNull(drawn ?: stored) { "No picture of a browser" }
    }
}

private fun drawn(picture: WebPicture, size: VideoSize, engine: JsAny): FrameImage =
    Data.makeUninitialized(size.width * size.height * ColorType.RGBA_8888.bytesPerPixel).use { memory ->
        copyInto(engine, memory.writableData(), picture.data)
        FrameImage(memory = memory, size = size, type = ColorType.RGBA_8888)
    }

private fun stored(bytes: ByteArray, size: VideoSize): FrameImage = Data.makeFromBytes(bytes).use { memory ->
    FrameImage(memory = memory, size = size, type = ColorType.BGRA_8888)
}

@JsFun("(engine, place, picture) => new Uint8Array(engine.wasmExports.memory.buffer).set(picture.data, place)")
private external fun copyInto(engine: JsAny, place: Int, picture: JsAny)
