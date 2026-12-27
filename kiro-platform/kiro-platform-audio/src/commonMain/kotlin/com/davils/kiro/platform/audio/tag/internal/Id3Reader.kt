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

package com.davils.kiro.platform.audio.tag.internal

import com.davils.kiro.platform.audio.Limits
import com.davils.kiro.platform.audio.decode.internal.big
import com.davils.kiro.platform.audio.decode.internal.latin
import com.davils.kiro.platform.audio.decode.internal.unsigned
import com.davils.kiro.platform.audio.tag.AudioTags

internal class Id3Reader private constructor(private val bytes: ByteArray, private val version: Int) {
    private val texts = TagTexts()
    private val isShort = version == SHORT_VERSION
    private val nameSize = SHORT_NAME.takeIf { isShort } ?: LONG_NAME
    private val headSize = SHORT_HEAD.takeIf { isShort } ?: LONG_HEAD

    private fun read(start: Int): AudioTags {
        var at = start
        var count = 0
        while (at + headSize <= bytes.size && bytes.unsigned(at) != 0 && count < Limits.TEXTS) {
            val name = bytes.latin(index = at, size = nameSize)
            val size = sizeAt(at + nameSize)
            val body = at + headSize
            if (size !in 0..bytes.size - body) break
            val end = body + size
            frame(name = name, flags = flagsAt(at), body = bytes.copyOfRange(fromIndex = body, toIndex = end))
            at = end
            count++
        }
        return texts.build()
    }

    private fun sizeAt(index: Int): Int {
        if (version == LAST_VERSION) return synchsafe(bytes = bytes, index = index)
        return bytes.big(index = index, size = SHORT_NAME.takeIf { isShort } ?: LONG_NAME).toInt()
    }

    private fun flagsAt(at: Int): Int = bytes.unsigned(at + headSize - 1).takeIf { version == LAST_VERSION } ?: 0

    private fun frame(name: String, flags: Int, body: ByteArray) {
        if (flags and UNREADABLE != 0) return
        val start = LONG_NAME.takeIf { flags and HAS_LENGTH != 0 } ?: 0
        val rest = body.copyOfRange(fromIndex = start.coerceAtMost(body.size), toIndex = body.size)
        val clean = rest.takeIf { flags and IS_MASKED == 0 } ?: unmasked(rest)
        Id3Frames.read(name = name, body = clean, texts = texts)
    }

    companion object {
        const val HEAD: Int = 10
        private const val SHORT_VERSION: Int = 2
        private const val LAST_VERSION: Int = 4
        private const val SHORT_NAME: Int = 3
        private const val LONG_NAME: Int = 4
        private const val SHORT_HEAD: Int = 6
        private const val LONG_HEAD: Int = 10
        private const val VERSION: Int = 3
        private const val FLAGS: Int = 5
        private const val SIZE: Int = 6
        private const val SEVEN: Int = 7
        private const val SEVEN_BITS: Int = 0x7F
        private const val MASKED: Int = 0x80
        private const val EXTENDED: Int = 0x40
        private const val FOOTER: Int = 0x10
        private const val UNREADABLE: Int = 0x0C
        private const val IS_MASKED: Int = 0x02
        private const val HAS_LENGTH: Int = 0x01
        private const val FULL: Int = 0xFF

        fun sizeOf(head: ByteArray): Int? {
            if (head.size < HEAD || head.latin(index = 0, size = SHORT_NAME) != "ID3") return null
            val footer = HEAD.takeIf { head.unsigned(FLAGS) and FOOTER != 0 } ?: 0
            return HEAD + synchsafe(bytes = head, index = SIZE) + footer
        }

        fun of(tag: ByteArray): AudioTags? {
            val size = sizeOf(tag) ?: return null
            val version = tag.unsigned(VERSION)
            val flags = tag.unsigned(FLAGS)
            val end = minOf(a = HEAD + synchsafe(bytes = tag, index = SIZE), b = tag.size, c = size)
            val body = tag.copyOfRange(fromIndex = HEAD, toIndex = end)
            val isMasked = flags and MASKED != 0 && version < LAST_VERSION
            val clean = body.takeUnless { isMasked } ?: unmasked(body)
            val start = extensionOf(bytes = clean, version = version).takeIf { flags and EXTENDED != 0 } ?: 0
            val reader = Id3Reader(bytes = clean, version = version)
            return reader.takeIf { version in SHORT_VERSION..LAST_VERSION }?.read(start)
        }

        private fun extensionOf(bytes: ByteArray, version: Int): Int {
            if (bytes.size < LONG_NAME) return bytes.size
            val plain = bytes.big(index = 0, size = LONG_NAME) + LONG_NAME
            val own = synchsafe(bytes = bytes, index = 0).toLong()
            val size = own.takeIf { version == LAST_VERSION } ?: plain
            return minOf(a = size, b = bytes.size.toLong()).toInt()
        }

        private fun synchsafe(bytes: ByteArray, index: Int): Int = (index..<index + LONG_NAME)
            .fold(0) { value, at -> value shl SEVEN or (bytes.unsigned(at) and SEVEN_BITS) }

        private fun unmasked(bytes: ByteArray): ByteArray {
            val kept = ByteArray(bytes.size)
            var count = 0
            for (index in bytes.indices) {
                val isMask = index > 0 && bytes.unsigned(index) == 0 && bytes.unsigned(index - 1) == FULL
                if (!isMask) kept[count++] = bytes[index]
            }
            return kept.copyOf(count)
        }
    }
}
