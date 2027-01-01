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

import com.davils.kiro.platform.terminal.picture.PictureFormat

private const val PIXEL: Long = 4

private const val LARGEST: Int = 10_000

internal class PictureData(val format: PictureFormat, val width: Int, val height: Int, val bytes: ByteArray) {
    companion object {
        fun ofFile(bytes: ByteArray, limit: Int): PictureData? {
            val size = PictureHeaders.sizeOf(bytes) ?: return null
            val [width, height] = size
            val isFine = width <= LARGEST && height <= LARGEST && PIXEL * width * height <= limit
            val data = PictureData(format = PictureFormat.Encoded, width = width, height = height, bytes = bytes)
            return data.takeIf { isFine }
        }
    }
}
