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

internal class Mp4Blank(private val start: Long, private val size: Int) {
    fun clear(bytes: ByteArray, offset: Int, count: Int, at: Long) {
        val from = maxOf(a = start, b = at)
        val to = minOf(a = start + size, b = at + count)
        if (from >= to) return
        val place = (offset + from - at).toInt()
        bytes.fill(element = 0, fromIndex = place, toIndex = place + (to - from).toInt())
    }
}
