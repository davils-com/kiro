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

package com.davils.kiro.platform.video

/**
 * The kind of file a video comes in.
 *
 * @since 1.0.0
 */
public enum class VideoContainer {
    /**
     * MPEG-4, such as `.mp4` and `.m4v`.
     *
     * @since 1.0.0
     */
    Mp4,

    /**
     * QuickTime, `.mov`.
     *
     * @since 1.0.0
     */
    QuickTime,

    /**
     * Matroska and WebM, `.mkv` and `.webm`.
     *
     * @since 1.0.0
     */
    Matroska,

    /**
     * Ogg, `.ogv`.
     *
     * @since 1.0.0
     */
    Ogg,

    /**
     * Audio Video Interleave, `.avi`.
     *
     * @since 1.0.0
     */
    Avi,

    /**
     * Another kind of file.
     *
     * @since 1.0.0
     */
    Other,
}
