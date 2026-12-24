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
 * The kind of file a sound lies in.
 *
 * @since 1.0.0
 */
public enum class AudioContainer {
    /**
     * WAVE, with its successors RF64 and BW64 for more than four gibibytes.
     *
     * @since 1.0.0
     */
    Wav,

    /**
     * The Audio Interchange File Format, with AIFF-C.
     *
     * @since 1.0.0
     */
    Aiff,

    /**
     * The file format of FLAC.
     *
     * @since 1.0.0
     */
    Flac,

    /**
     * A stream of MPEG audio frames, as in MP3 files.
     *
     * @since 1.0.0
     */
    Mpeg,

    /**
     * Ogg.
     *
     * @since 1.0.0
     */
    Ogg,

    /**
     * MPEG-4, as in M4A files.
     *
     * @since 1.0.0
     */
    Mp4,

    /**
     * Another container, which the operating system read.
     *
     * @since 1.0.0
     */
    Other,
}
