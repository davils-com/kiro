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

internal class Bytes {
    private var content = ByteArray(0)

    fun big(value: Long, size: Int) {
        add(ByteArray(size) { index -> part(value = value, index = size - 1 - index) })
    }

    fun little(value: Long, size: Int) {
        add(ByteArray(size) { index -> part(value = value, index = index) })
    }

    fun of(vararg values: Int) {
        add(ByteArray(values.size) { index -> values[index].toByte() })
    }

    fun latin(text: String) {
        add(ByteArray(text.length) { index -> text[index].code.toByte() })
    }

    fun utf8(text: String) {
        add(text.encodeToByteArray())
    }

    fun add(more: ByteArray) {
        content += more
    }

    fun skip(count: Int) {
        add(ByteArray(count))
    }

    fun toByteArray(): ByteArray = content

    private fun part(value: Long, index: Int): Byte = (value shr index * Byte.SIZE_BITS).toByte()

    companion object {
        const val WORD: Int = 4

        fun bigChunk(name: String, content: ByteArray): ByteArray = bytes {
            latin(name)
            big(value = content.size.toLong(), size = WORD)
            add(content)
            skip(content.size % 2)
        }

        fun littleChunk(name: String, content: ByteArray): ByteArray = bytes {
            latin(name)
            little(value = content.size.toLong(), size = WORD)
            add(content)
            skip(content.size % 2)
        }

        fun box(name: String, content: ByteArray): ByteArray = bytes {
            big(value = content.size.toLong() + 2 * WORD, size = WORD)
            latin(name)
            add(content)
        }
    }
}

internal fun bytes(block: Bytes.() -> Unit): ByteArray {
    val content = Bytes()
    content.block()
    return content.toByteArray()
}
