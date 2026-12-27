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

package com.davils.kiro.platform.audio.fixture

internal object TagBytes {
    private const val WORD: Int = 4
    private const val SHORT_WORD: Int = 3
    private const val UTF_8: Int = 3
    private const val FRONT: Long = 3L
    private const val MEASURES: Int = 16
    private const val DESCRIPTION: String = "text"

    fun frame(name: String, body: ByteArray, flags: Int = 0): ByteArray =
        headOf(name = name, size = body.size.toLong(), flags = flags) + body

    fun headOf(name: String, size: Long, flags: Int = 0): ByteArray = bytes {
        latin(name)
        big(value = size, size = WORD)
        of(0, flags)
    }

    fun shortFrame(name: String, body: ByteArray): ByteArray = bytes {
        latin(name)
        big(value = body.size.toLong(), size = SHORT_WORD)
        add(body)
    }

    fun tag(version: Int, body: ByteArray, flags: Int = 0): ByteArray {
        val size = (3 downTo 0).map { place -> body.size shr place * 7 and 0x7F }
        return bytes {
            latin("ID3")
            of(version, 0, flags)
            size.forEach { part -> of(part) }
            add(body)
        }
    }

    fun text(value: String): ByteArray = bytes {
        of(UTF_8)
        utf8(value)
    }

    fun picture(type: String, data: ByteArray): ByteArray = bytes {
        big(value = FRONT, size = WORD)
        big(value = type.length.toLong(), size = WORD)
        latin(type)
        big(value = DESCRIPTION.length.toLong(), size = WORD)
        latin(DESCRIPTION)
        skip(MEASURES)
        big(value = data.size.toLong(), size = WORD)
        add(data)
    }

    fun comments(vararg lines: String): ByteArray = bytes {
        little(value = DESCRIPTION.length.toLong(), size = WORD)
        latin(DESCRIPTION)
        little(value = lines.size.toLong(), size = WORD)
        lines.map(String::encodeToByteArray).forEach { line ->
            little(value = line.size.toLong(), size = WORD)
            add(line)
        }
    }
}
