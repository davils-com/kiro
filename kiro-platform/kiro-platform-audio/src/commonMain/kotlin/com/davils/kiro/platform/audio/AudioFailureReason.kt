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
 * Why a sound cannot be read.
 *
 * @since 1.0.0
 */
public enum class AudioFailureReason {
    /**
     * The bytes are no sound that anybody here can read.
     *
     * @since 1.0.0
     */
    UnknownFormat,

    /**
     * The bytes are a sound, in a variant that is not supported.
     *
     * @since 1.0.0
     */
    Unsupported,

    /**
     * The file breaks the rules of its own format, or it ends too early.
     *
     * @since 1.0.0
     */
    Damaged,

    /**
     * The file asks for more than Kiro grants a sound, such as a tag of a gibibyte.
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
     * The target did not take the bytes of the converted sound.
     *
     * @since 1.0.0
     */
    Unwritable,

    /**
     * No device makes the sound heard, or it was taken away.
     *
     * @since 1.0.0
     */
    NoDevice,

    /**
     * The decoder was closed before.
     *
     * @since 1.0.0
     */
    Closed,
}
