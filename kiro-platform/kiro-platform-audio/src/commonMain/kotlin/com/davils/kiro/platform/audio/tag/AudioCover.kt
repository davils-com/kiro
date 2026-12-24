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

package com.davils.kiro.platform.audio.tag

import kotlinx.io.bytestring.ByteString

/**
 * The picture of a sound file, as the file holds it. Kiro does not decode it, so it is as trustworthy as the file.
 *
 * @property type the media type the file names, such as `image/jpeg`.
 * @property bytes the bytes of the picture.
 * @since 1.0.0
 */
public class AudioCover(public val type: String, public val bytes: ByteString) {
    override fun equals(other: Any?): Boolean = other is AudioCover && values() == other.values()

    override fun hashCode(): Int = values().hashCode()

    override fun toString(): String = "AudioCover(type=$type, size=${bytes.size})"

    private fun values(): List<Any?> = listOf(type, bytes)
}
