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

package com.davils.kiro.platform.video.decode

import com.davils.kiro.platform.audio.source.MediaSource
import kotlinx.io.bytestring.ByteString

/**
 * Knows one kind of video file. An application adds its own to read a format the operating system does not know.
 *
 * What it or its decoders throw is reported as damaged.
 *
 * @since 1.0.0
 */
public fun interface VideoDecoderFactory {
    /**
     * Opens a video when it is of the kind this factory knows.
     *
     * @param source where the bytes come from.
     * @param head the first bytes, at most 64, by which most formats are known.
     * @return the decoder, which the caller closes, or `null` for a video of another kind.
     * @since 1.0.0
     */
    public suspend fun open(source: MediaSource, head: ByteString): VideoDecoder?
}
