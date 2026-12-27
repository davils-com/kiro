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

internal object Limits {
    const val CHANNELS: Int = 8
    const val LOWEST_RATE: Int = 1_000
    const val HIGHEST_RATE: Int = 768_000
    const val WINDOW: Int = 32 * 1024 * 1024
    const val TAG: Int = 16 * 1024 * 1024
    const val BLOCKS: Int = 128 * 1024 * 1024
    const val TEXT: Int = 64 * 1024
    const val TEXTS: Int = 1_000
    const val CHUNKS: Int = 1_000
    const val BOOKS: Int = 1 shl 19
    const val CHAIN: Int = 1 shl 24
    const val PACKETS: Int = 1_024
    const val LOUDEST: Float = (1L shl 31).toFloat()
    const val SINK: Int = 512 * 1024 * 1024
    const val FILE: Long = 4L * 1024 * 1024 * 1024
    const val SEARCH: Int = 1024 * 1024
    const val PIECES: Int = 1 shl 20
    const val UNPACKED: Long = 1024L * 1024 * 1024
}
