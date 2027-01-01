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

package com.davils.kiro.platform.terminal.picture.internal

private const val FIRST: Int = 4_096

internal class PictureBytes(private val limit: Int) {
    private var bytes: ByteArray = ByteArray(FIRST)

    var size: Int = 0
        private set

    var fault: PictureFault? = null
        private set

    fun add(part: ByteArray?) {
        val isTooLarge = part != null && size + part.size.toLong() > limit
        fault = fault ?: PictureFault.Broken.takeIf { part == null } ?: PictureFault.TooLarge.takeIf { isTooLarge }
        if (part == null || fault != null) return empty()
        val needed = size + part.size
        if (needed > bytes.size) bytes = bytes.copyOf(maxOf(a = needed, b = bytes.size * 2).coerceAtMost(limit))
        part.copyInto(destination = bytes, destinationOffset = size)
        size = needed
    }

    fun take(): ByteArray? = bytes.copyOf(size).takeIf { fault == null }

    private fun empty() {
        size = 0
        bytes = ByteArray(0)
    }
}
