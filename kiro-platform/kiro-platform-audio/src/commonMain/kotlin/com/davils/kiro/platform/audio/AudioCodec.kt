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

package com.davils.kiro.platform.audio

/**
 * How the samples of a sound are written.
 *
 * @since 1.0.0
 */
public enum class AudioCodec {
    /**
     * Plain samples, as in most WAV and AIFF files.
     *
     * @since 1.0.0
     */
    Pcm,

    /**
     * The Free Lossless Audio Codec.
     *
     * @since 1.0.0
     */
    Flac,

    /**
     * MPEG Audio Layer III.
     *
     * @since 1.0.0
     */
    Mp3,

    /**
     * Vorbis.
     *
     * @since 1.0.0
     */
    Vorbis,

    /**
     * Opus.
     *
     * @since 1.0.0
     */
    Opus,

    /**
     * Advanced Audio Coding.
     *
     * @since 1.0.0
     */
    Aac,

    /**
     * The Apple Lossless Audio Codec.
     *
     * @since 1.0.0
     */
    Alac,

    /**
     * Another codec, which the operating system read.
     *
     * @since 1.0.0
     */
    Other,
}
