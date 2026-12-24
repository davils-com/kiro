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
 * How the pictures of a video are written.
 *
 * @since 1.0.0
 */
public enum class VideoCodec {
    /**
     * H.264, also called AVC.
     *
     * @since 1.0.0
     */
    H264,

    /**
     * H.265, also called HEVC.
     *
     * @since 1.0.0
     */
    H265,

    /**
     * AV1.
     *
     * @since 1.0.0
     */
    Av1,

    /**
     * VP8.
     *
     * @since 1.0.0
     */
    Vp8,

    /**
     * VP9.
     *
     * @since 1.0.0
     */
    Vp9,

    /**
     * MPEG-4 Part 2.
     *
     * @since 1.0.0
     */
    Mpeg4,

    /**
     * Apple ProRes.
     *
     * @since 1.0.0
     */
    ProRes,

    /**
     * Theora.
     *
     * @since 1.0.0
     */
    Theora,

    /**
     * Another codec, or one the system does not name.
     *
     * @since 1.0.0
     */
    Other,
}
