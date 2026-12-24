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
 * Why a video cannot be read.
 *
 * @since 1.0.0
 */
public enum class VideoFailureReason {
    /**
     * The file is no video.
     *
     * @since 1.0.0
     */
    UnknownFormat,

    /**
     * The system has no codec for this video.
     *
     * @since 1.0.0
     */
    Unsupported,

    /**
     * The system decodes no videos at all, such as a Linux without GStreamer.
     *
     * @since 1.0.0
     */
    NoCodecs,

    /**
     * The file breaks its own rules.
     *
     * @since 1.0.0
     */
    Damaged,

    /**
     * The file asks for more than Kiro allows.
     *
     * @since 1.0.0
     */
    TooLarge,

    /**
     * The source did not give its bytes.
     *
     * @since 1.0.0
     */
    Unreadable,

    /**
     * The decoder was already closed.
     *
     * @since 1.0.0
     */
    Closed,
}
