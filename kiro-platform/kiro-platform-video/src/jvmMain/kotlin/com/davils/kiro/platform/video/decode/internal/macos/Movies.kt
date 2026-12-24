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

@file:OptIn(DavilsInternal::class)

package com.davils.kiro.platform.video.decode.internal.macos

import com.davils.kiro.platform.foreign.Foreign
import com.davils.kiro.platform.foreign.ForeignRecord
import com.davils.kiro.platform.foreign.macos.CoreFoundation
import com.davils.kiro.platform.foreign.macos.ObjectiveC
import com.davils.kore.core.annotation.DavilsInternal
import com.davils.kore.core.annotation.DavilsPlatformBinding
import java.lang.foreign.Arena
import java.lang.foreign.MemorySegment
import java.lang.foreign.SymbolLookup
import java.lang.foreign.ValueLayout
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds

@DavilsPlatformBinding
internal object Movies {
    private const val FRAMEWORKS: String = "/System/Library/Frameworks"
    private const val WORD: Long = 8L
    private const val SCALE: Int = 1_000_000
    private const val VALID: Long = 1L
    private const val ENDLESS: Long = 5L

    private val films: SymbolLookup by lazy {
        Foreign.library("$FRAMEWORKS/AVFoundation.framework/AVFoundation")
    }
    private val media: SymbolLookup by lazy { Foreign.library("$FRAMEWORKS/CoreMedia.framework/CoreMedia") }
    private val pictures: SymbolLookup by lazy { Foreign.library("$FRAMEWORKS/CoreVideo.framework/CoreVideo") }

    fun type(name: String): MemorySegment {
        val _ = films
        return ObjectiveC.type(name)
    }

    fun constant(name: String): MemorySegment = CoreFoundation.constant(films, name)

    fun pictureKey(name: String): MemorySegment = CoreFoundation.constant(pictures, name)

    fun symbol(name: String): MemorySegment {
        val found = media.find(name).or { pictures.find(name) }
        return found.orElseThrow()
    }

    fun number(value: Long): MemorySegment = ObjectiveC.ask(type("NSNumber"), "numberWithLongLong:", value)

    fun property(owner: MemorySegment, name: String): MemorySegment =
        ObjectiveC.ask(owner, "valueForKey:", ObjectiveC.string(name))

    fun structure(owner: MemorySegment, name: String, words: Int): MemorySegment {
        val value = property(owner = owner, name = name)
        val size = words * WORD
        val memory = Arena.ofAuto().allocate(size, WORD)
        ObjectiveC.tell(value, "getValue:size:", memory, size)
        return memory
    }

    fun timeAt(memory: MemorySegment, offset: Long): Duration? {
        val value = memory.get(ValueLayout.JAVA_LONG, offset)
        val scale = memory.get(ValueLayout.JAVA_INT, offset + WORD)
        val flags = memory.get(ValueLayout.JAVA_INT, offset + WORD + Int.SIZE_BYTES).toLong()
        val isKnown = flags and ENDLESS == VALID && scale > 0
        if (!isKnown) return null
        return (value.toDouble() / scale).seconds
    }

    fun from(position: Duration): ForeignRecord {
        val start = listOf(position.inWholeMicroseconds, SCALE or (VALID shl Int.SIZE_BITS), 0L)
        return ForeignRecord.ofWords(start + listOf(0L, ENDLESS shl Int.SIZE_BITS, 0L))
    }

    private infix fun Int.or(other: Long): Long = toLong() or other
}
