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

package com.davils.kiro.platform.audio.source

/**
 * An open [MediaSource], read at any position.
 *
 * What it throws is reported as unreadable to whoever asked for the sound.
 *
 * @since 1.0.0
 */
public interface MediaReader : AutoCloseable {
    /**
     * The number of bytes, or `null` while it is not known, such as for a stream that still arrives.
     *
     * @since 1.0.0
     */
    public val size: Long?

    /**
     * Reads at most [length] bytes from the position [at] into [into], starting at [offset].
     *
     * @param at the position to read from.
     * @param into the array to read into.
     * @param offset the first index of [into] to fill.
     * @param length the most bytes to read.
     * @return the number of bytes read, or `-1` when [at] lies at or beyond the end.
     * @since 1.0.0
     */
    public suspend fun read(at: Long, into: ByteArray, offset: Int, length: Int): Int
}
