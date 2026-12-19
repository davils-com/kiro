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

package com.davils.kiro.ui.window.notification.linux.internal

import java.io.ByteArrayOutputStream

private const val BYTE_BITS: Int = 8

private const val INT: Int = 4

private const val STRUCT: Int = 8

internal class DbusWriter {
    private val bytes: ByteArrayOutputStream = ByteArrayOutputStream()

    fun align(boundary: Int) {
        while (bytes.size() % boundary != 0) byte(0)
    }

    fun byte(value: Int) {
        bytes.write(value)
    }

    fun int(value: Int) {
        align(INT)
        repeat(INT) { index -> byte(value ushr index * BYTE_BITS) }
    }

    fun boolean(value: Boolean) {
        int(1.takeIf { value } ?: 0)
    }

    fun string(value: String) {
        val text = value.encodeToByteArray()
        int(text.size)
        raw(text)
        byte(0)
    }

    fun signature(value: String) {
        byte(value.length)
        raw(value.encodeToByteArray())
        byte(0)
    }

    fun strings(values: List<String>) {
        array(INT) { values.forEach(::string) }
    }

    fun variant(signature: String, write: DbusWriter.() -> Unit) {
        signature(signature)
        write()
    }

    fun dictionary(entries: Map<String, Pair<String, DbusWriter.() -> Unit>>) {
        array(STRUCT) {
            entries.forEach { [key, value] ->
                align(STRUCT)
                string(key)
                variant(signature = value.first, write = value.second)
            }
        }
    }

    fun array(boundary: Int, write: DbusWriter.() -> Unit) {
        align(INT)
        val start = bytes.size() + INT
        val padding = (boundary - start % boundary) % boundary
        val content = DbusWriter()
        repeat((start + padding) % STRUCT) { content.byte(0) }
        val offset = content.bytes.size()
        content.write()
        val written = content.toByteArray()
        int(written.size - offset)
        align(boundary)
        bytes.write(written, offset, written.size - offset)
    }

    fun raw(value: ByteArray) {
        bytes.write(value, 0, value.size)
    }

    fun toByteArray(): ByteArray = bytes.toByteArray()
}
